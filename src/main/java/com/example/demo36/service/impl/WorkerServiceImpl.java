package com.example.demo36.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo36.dto.WorkerDTO;
import com.example.demo36.entity.Worker;
import com.example.demo36.exception.BizException;
import com.example.demo36.mapper.WorkerMapper;
import com.example.demo36.service.WorkerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final WorkerMapper workerMapper;

    @Override
    public List<WorkerDTO> getAllWorkers() {
        List<Worker> workers = workerMapper.selectList(null);
        return workers.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public WorkerDTO getWorkerById(Long id) {
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw BizException.notFound("Worker not found");
        }
        return toDTO(worker);
    }

    @Override
    public List<WorkerDTO> searchWorkers(String name) {
        QueryWrapper<Worker> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        List<Worker> workers = workerMapper.selectList(queryWrapper);
        return workers.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public Long addWorker(WorkerDTO workerDTO) {
        Worker worker = toEntity(workerDTO);
        worker.setCreatedTime(LocalDateTime.now());
        worker.setEntryDate(parseEntryDate(workerDTO.getEntryDate()));
        int result = workerMapper.insert(worker);
        if (result > 0) {
            log.info("Worker created: name={}, id={}", worker.getName(), worker.getId());
            return worker.getId();
        }
        throw BizException.badRequest("Create worker failed");
    }

    @Override
    public boolean deleteWorker(Long id) {
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw BizException.notFound("Worker not found");
        }
        int result = workerMapper.deleteById(id);
        if (result > 0) {
            log.info("Worker deleted: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    public boolean updateWorker(WorkerDTO workerDTO) {
        if (workerDTO.getId() == null) {
            throw BizException.badRequest("Worker id is required");
        }
        Worker existWorker = workerMapper.selectById(workerDTO.getId());
        if (existWorker == null) {
            throw BizException.notFound("Worker not found");
        }
        Worker worker = toEntity(workerDTO);
        worker.setCreatedTime(existWorker.getCreatedTime());
        worker.setEntryDate(parseEntryDate(workerDTO.getEntryDate()));
        int result = workerMapper.updateById(worker);
        if (result > 0) {
            log.info("Worker updated: id={}, name={}", worker.getId(), worker.getName());
            return true;
        }
        return false;
    }

    @Override
    public long getWorkerCount() {
        return workerMapper.selectCount(null);
    }

    private LocalDateTime parseEntryDate(String entryDate) {
        if (!StringUtils.hasText(entryDate)) {
            return null;
        }
        try {
            return LocalDateTime.parse(entryDate + " 00:00:00", DATE_TIME_FORMATTER);
        } catch (Exception e) {
            log.warn("Failed to parse worker entryDate: {}", entryDate);
            return null;
        }
    }

    private WorkerDTO toDTO(Worker worker) {
        if (worker == null) {
            return null;
        }
        WorkerDTO dto = new WorkerDTO();
        dto.setId(worker.getId());
        dto.setName(worker.getName());
        dto.setAge(worker.getAge());
        dto.setGender(worker.getGender());
        dto.setPhone(worker.getPhone());
        dto.setIdCard(worker.getIdCard());
        dto.setAddress(worker.getAddress());
        dto.setToiletName(worker.getToiletName());
        dto.setCleaningTime(worker.getCleaningTime());
        dto.setAttendanceToday(worker.getAttendanceToday());
        if (worker.getEntryDate() != null) {
            dto.setEntryDate(worker.getEntryDate().format(DATE_FORMATTER));
        }
        dto.setStatus(worker.getStatus());
        if (worker.getCreatedTime() != null) {
            dto.setCreatedTime(worker.getCreatedTime().format(DATE_TIME_FORMATTER));
        }
        return dto;
    }

    private Worker toEntity(WorkerDTO dto) {
        if (dto == null) {
            return null;
        }
        Worker worker = new Worker();
        worker.setId(dto.getId());
        worker.setName(dto.getName());
        worker.setAge(dto.getAge());
        worker.setGender(dto.getGender());
        worker.setPhone(dto.getPhone());
        worker.setIdCard(dto.getIdCard());
        worker.setAddress(dto.getAddress());
        worker.setToiletName(dto.getToiletName());
        worker.setCleaningTime(dto.getCleaningTime());
        worker.setAttendanceToday(dto.getAttendanceToday());
        worker.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        return worker;
    }
}
