package com.example.demo36.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

/**
 * 工人服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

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
            throw BizException.notFound("工人不存在");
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
        // 处理日期转换
        if (workerDTO.getEntryDate() != null && !workerDTO.getEntryDate().isEmpty()) {
            try {
                worker.setEntryDate(LocalDateTime.parse(workerDTO.getEntryDate() + " 00:00:00",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                log.warn("日期解析失败: {}", workerDTO.getEntryDate());
            }
        }
        int result = workerMapper.insert(worker);
        if (result > 0) {
            log.info("新增工人成功: name={}, id={}", worker.getName(), worker.getId());
            return worker.getId();
        }
        throw BizException.badRequest("新增工人失败");
    }

    @Override
    public boolean deleteWorker(Long id) {
        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            throw BizException.notFound("工人不存在");
        }
        int result = workerMapper.deleteById(id);
        if (result > 0) {
            log.info("删除工人成功: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    public boolean updateWorker(WorkerDTO workerDTO) {
        if (workerDTO.getId() == null) {
            throw BizException.badRequest("工人ID不能为空");
        }
        Worker existWorker = workerMapper.selectById(workerDTO.getId());
        if (existWorker == null) {
            throw BizException.notFound("工人不存在");
        }
        Worker worker = toEntity(workerDTO);
        worker.setCreatedTime(existWorker.getCreatedTime());
        // 处理日期转换
        if (workerDTO.getEntryDate() != null && !workerDTO.getEntryDate().isEmpty()) {
            try {
                worker.setEntryDate(LocalDateTime.parse(workerDTO.getEntryDate() + " 00:00:00",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                log.warn("日期解析失败: {}", workerDTO.getEntryDate());
            }
        }
        int result = workerMapper.updateById(worker);
        if (result > 0) {
            log.info("更新工人成功: id={}, name={}", worker.getId(), worker.getName());
            return true;
        }
        return false;
    }

    @Override
    public long getWorkerCount() {
        return workerMapper.selectCount(null);
    }

    /**
     * Entity转DTO
     */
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
        if (worker.getEntryDate() != null) {
            dto.setEntryDate(worker.getEntryDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        dto.setStatus(worker.getStatus());
        if (worker.getCreatedTime() != null) {
            dto.setCreatedTime(worker.getCreatedTime().format
                    (DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        return dto;
    }

    /**
     * DTO转Entity
     */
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
        // entryDate是String，在addWorker中处理转换
        worker.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        return worker;
    }
}
