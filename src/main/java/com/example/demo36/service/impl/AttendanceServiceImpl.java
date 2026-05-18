package com.example.demo36.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.demo36.dto.AttendanceActionDTO;
import com.example.demo36.dto.AttendanceDTO;
import com.example.demo36.entity.AttendanceRecord;
import com.example.demo36.entity.Worker;
import com.example.demo36.exception.BizException;
import com.example.demo36.mapper.AttendanceRecordMapper;
import com.example.demo36.mapper.WorkerMapper;
import com.example.demo36.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private static final LocalTime LATE_AFTER = LocalTime.of(8, 30);
    private static final String QUICK_ATTENDANCE_NOTE = "快速考勤";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AttendanceRecordMapper attendanceRecordMapper;
    private final WorkerMapper workerMapper;

    @Override
    public List<AttendanceDTO> list(String workDate, String status, String workerName) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("work_date", parseDateOrToday(workDate));
        wrapper.orderByDesc("check_in_time").orderByAsc("worker_id");
        List<AttendanceRecord> records = attendanceRecordMapper.selectList(wrapper);
        Map<Long, Worker> workerMap = loadWorkers(records);
        return records.stream()
                .map(record -> toDTO(record, workerMap.get(record.getWorkerId())))
                .filter(dto -> !StringUtils.hasText(workerName)
                        || String.valueOf(dto.getWorkerName()).contains(workerName))
                .filter(dto -> !StringUtils.hasText(status)
                        || Objects.equals(status, dto.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public AttendanceDTO checkIn(AttendanceActionDTO action) {
        Worker worker = requireWorker(action.getWorkerId());
        LocalDate workDate = parseDateOrToday(action.getWorkDate());
        AttendanceRecord existing = findByWorkerAndDate(action.getWorkerId(), workDate);
        if (existing != null && existing.getCheckInTime() != null) {
            throw BizException.badRequest("Worker already checked in today");
        }

        AttendanceRecord record = existing != null ? existing : new AttendanceRecord();
        record.setWorkerId(worker.getId());
        record.setWorkDate(workDate);
        record.setCheckInTime(LocalDateTime.now());
        record.setLocation(action.getLocation());
        record.setNote(action.getNote());
        record.setStatus(resolveStatus(record, action.getStatus()));

        saveOrUpdate(record);
        if (LocalDate.now().equals(workDate)) {
            updateWorkerAttendance(worker.getId(), 1);
        }
        return toDTO(record, worker);
    }

    @Override
    public AttendanceDTO checkOut(AttendanceActionDTO action) {
        Worker worker = requireWorker(action.getWorkerId());
        LocalDate workDate = parseDateOrToday(action.getWorkDate());
        AttendanceRecord record = findByWorkerAndDate(worker.getId(), workDate);
        if (record == null || record.getCheckInTime() == null) {
            throw BizException.badRequest("Please check in before checking out");
        }
        if (record.getCheckOutTime() != null) {
            throw BizException.badRequest("Worker already checked out today");
        }

        record.setCheckOutTime(LocalDateTime.now());
        if (StringUtils.hasText(action.getLocation())) {
            record.setLocation(action.getLocation());
        }
        if (StringUtils.hasText(action.getNote())) {
            record.setNote(action.getNote());
        }
        record.setStatus(resolveStatus(record, null));
        saveOrUpdate(record);
        return toDTO(record, worker);
    }

    @Override
    public AttendanceDTO markAbsent(AttendanceActionDTO action) {
        Worker worker = requireWorker(action.getWorkerId());
        LocalDate workDate = parseDateOrToday(action.getWorkDate());
        AttendanceRecord existing = findByWorkerAndDate(worker.getId(), workDate);
        if (existing != null && existing.getCheckInTime() != null) {
            throw BizException.badRequest("Checked-in workers cannot be marked absent");
        }

        AttendanceRecord record = existing != null ? existing : new AttendanceRecord();
        record.setWorkerId(worker.getId());
        record.setWorkDate(workDate);
        record.setStatus("ABSENT");
        record.setLocation(action.getLocation());
        record.setNote(StringUtils.hasText(action.getNote()) ? action.getNote() : "Manual absent mark");
        saveOrUpdate(record);
        if (LocalDate.now().equals(workDate)) {
            updateWorkerAttendance(worker.getId(), 0);
        }
        return toDTO(record, worker);
    }

    @Override
    public AttendanceDTO updateStatus(AttendanceActionDTO action) {
        Worker worker = requireWorker(action.getWorkerId());
        LocalDate workDate = parseDateOrToday(action.getWorkDate());
        AttendanceRecord record = findByWorkerAndDate(worker.getId(), workDate);
        if (record == null) {
            throw BizException.notFound("Attendance record not found");
        }

        String status = normalizeManualStatus(action.getStatus());
        if ("ABSENT".equals(status)) {
            record.setStatus("ABSENT");
            record.setCheckInTime(null);
            record.setCheckOutTime(null);
            if (StringUtils.hasText(action.getNote())) {
                record.setNote(action.getNote());
            } else if (!StringUtils.hasText(record.getNote()) || String.valueOf(record.getNote()).startsWith(QUICK_ATTENDANCE_NOTE)) {
                record.setNote("手动修改为缺勤");
            }
            if (LocalDate.now().equals(workDate)) {
                updateWorkerAttendance(worker.getId(), 0);
            }
        } else {
            if (record.getCheckInTime() == null) {
                record.setCheckInTime(LocalDateTime.now());
            }
            record.setStatus(status);
            if (StringUtils.hasText(action.getNote())) {
                record.setNote(action.getNote());
            }
            if (LocalDate.now().equals(workDate)) {
                updateWorkerAttendance(worker.getId(), 1);
            }
        }

        if (StringUtils.hasText(action.getLocation())) {
            record.setLocation(action.getLocation());
        }

        saveOrUpdate(record);
        return toDTO(record, worker);
    }

    @Override
    public void cancel(AttendanceActionDTO action) {
        Worker worker = workerMapper.selectById(action.getWorkerId());
        if (worker == null) {
            throw BizException.notFound("Worker not found");
        }
        LocalDate workDate = parseDateOrToday(action.getWorkDate());
        AttendanceRecord existing = findByWorkerAndDate(worker.getId(), workDate);
        if (existing != null) {
            attendanceRecordMapper.deleteById(existing.getId());
        }
        if (LocalDate.now().equals(workDate)) {
            updateWorkerAttendance(worker.getId(), 0);
        }
    }

    @Override
    public Map<String, Object> stats(String workDate) {
        LocalDate date = parseDateOrToday(workDate);
        List<AttendanceRecord> records = attendanceRecordMapper.selectList(
                new QueryWrapper<AttendanceRecord>().eq("work_date", date)
        );
        List<Worker> activeWorkers = workerMapper.selectList(new QueryWrapper<Worker>().eq("status", 1));
        Set<Long> activeWorkerIds = activeWorkers.stream().map(Worker::getId).collect(Collectors.toSet());
        List<AttendanceRecord> activeRecords = records.stream()
                .filter(record -> activeWorkerIds.contains(record.getWorkerId()))
                .collect(Collectors.toList());
        long workerTotal = activeWorkers.size();
        long normal = countEffectiveStatus(activeRecords, "NORMAL");
        long late = countEffectiveStatus(activeRecords, "LATE");
        long absent = countEffectiveStatus(activeRecords, "ABSENT");
        long checkedIn = normal + late;
        long attendanceRate = workerTotal == 0 ? 0 : Math.round(checkedIn * 100.0 / workerTotal);

        Map<String, Object> stats = new HashMap<>();
        stats.put("workDate", date.format(DATE_FORMATTER));
        stats.put("workerTotal", workerTotal);
        stats.put("checkedIn", checkedIn);
        stats.put("notCheckedIn", Math.max(0, workerTotal - checkedIn));
        stats.put("late", late);
        stats.put("absent", absent);
        stats.put("normal", normal);
        stats.put("abnormal", late + absent);
        stats.put("attendanceRate", Math.min(100, attendanceRate));
        return stats;
    }

    private long countEffectiveStatus(List<AttendanceRecord> records, String status) {
        return records.stream().filter(record -> Objects.equals(status, effectiveStatus(record))).count();
    }

    private Worker requireWorker(Long workerId) {
        Worker worker = workerMapper.selectById(workerId);
        if (worker == null) {
            throw BizException.notFound("Worker not found");
        }
        if (worker.getStatus() != null && worker.getStatus() == 0) {
            throw BizException.badRequest("Off-duty workers cannot take attendance");
        }
        return worker;
    }

    private AttendanceRecord findByWorkerAndDate(Long workerId, LocalDate workDate) {
        return attendanceRecordMapper.selectOne(new QueryWrapper<AttendanceRecord>()
                .eq("worker_id", workerId)
                .eq("work_date", workDate)
                .last("LIMIT 1"));
    }

    private void saveOrUpdate(AttendanceRecord record) {
        if (record.getId() == null) {
            record.setCreatedTime(LocalDateTime.now());
            attendanceRecordMapper.insert(record);
        } else {
            record.setUpdateTime(LocalDateTime.now());
            attendanceRecordMapper.updateById(record);
        }
    }

    private void updateWorkerAttendance(Long workerId, int attended) {
        Worker worker = new Worker();
        worker.setAttendanceToday(attended);
        workerMapper.update(worker, new UpdateWrapper<Worker>().eq("id", workerId));
    }

    private String normalizeManualStatus(String status) {
        if ("NORMAL".equals(status) || "LATE".equals(status) || "ABSENT".equals(status)) {
            return status;
        }
        throw BizException.badRequest("Unsupported attendance status");
    }

    private String resolveStatus(AttendanceRecord record, String requestedStatus) {
        if ("NORMAL".equals(requestedStatus) || "LATE".equals(requestedStatus)) {
            return requestedStatus;
        }
        if (isQuickAttendance(record)) {
            return "NORMAL";
        }
        boolean late = record.getCheckInTime() != null && record.getCheckInTime().toLocalTime().isAfter(LATE_AFTER);
        if (late) {
            return "LATE";
        }
        return "NORMAL";
    }

    private String effectiveStatus(AttendanceRecord record) {
        if (record.getCheckInTime() != null && isQuickAttendance(record)) {
            return "NORMAL";
        }
        return record.getStatus();
    }

    private boolean isQuickAttendance(AttendanceRecord record) {
        return QUICK_ATTENDANCE_NOTE.equals(record.getNote());
    }

    private LocalDate parseDateOrToday(String workDate) {
        if (!StringUtils.hasText(workDate)) {
            return LocalDate.now();
        }
        return LocalDate.parse(workDate, DATE_FORMATTER);
    }

    private Map<Long, Worker> loadWorkers(List<AttendanceRecord> records) {
        Set<Long> workerIds = records.stream()
                .map(AttendanceRecord::getWorkerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (workerIds.isEmpty()) {
            return new HashMap<>();
        }
        return workerMapper.selectBatchIds(workerIds).stream()
                .collect(Collectors.toMap(Worker::getId, worker -> worker));
    }

    private AttendanceDTO toDTO(AttendanceRecord record) {
        return toDTO(record, workerMapper.selectById(record.getWorkerId()));
    }

    private AttendanceDTO toDTO(AttendanceRecord record, Worker worker) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setId(record.getId());
        dto.setWorkerId(record.getWorkerId());
        if (worker != null) {
            dto.setWorkerName(worker.getName());
            dto.setPhone(worker.getPhone());
            dto.setToiletName(worker.getToiletName());
        }
        dto.setWorkDate(record.getWorkDate() == null ? null : record.getWorkDate().format(DATE_FORMATTER));
        dto.setCheckInTime(formatDateTime(record.getCheckInTime()));
        dto.setCheckOutTime(formatDateTime(record.getCheckOutTime()));
        String status = effectiveStatus(record);
        dto.setStatus(status);
        dto.setStatusText(statusText(status));
        dto.setLocation(record.getLocation());
        dto.setNote(record.getNote());
        return dto;
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME_FORMATTER);
    }

    private String statusText(String status) {
        if ("NORMAL".equals(status)) {
            return "正常";
        }
        if ("LATE".equals(status)) {
            return "迟到";
        }
        if ("ABSENT".equals(status)) {
            return "缺勤";
        }
        return "未考勤";
    }
}
