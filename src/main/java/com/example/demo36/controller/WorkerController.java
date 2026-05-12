package com.example.demo36.controller;

import com.example.demo36.dto.R;
import com.example.demo36.dto.WorkerDTO;
import com.example.demo36.service.WorkerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工人管理控制器（RESTful API）
 */
@Slf4j
@RestController
@RequestMapping("/api/workers")
@Api(tags = "环卫工人管理", description = "提供环卫工人的增删改查功能")
@Validated
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @ApiOperation(value = "获取所有工人列表", notes = "需要携带有效的 Token")
    @GetMapping
    public R<Map<String, Object>> getAllWorkers() {
        List<WorkerDTO> workers = workerService.getAllWorkers();
        Map<String, Object> data = new HashMap<>();
        data.put("list", workers);
        data.put("total", workers.size());
        return R.ok(data);
    }

    @ApiOperation(value = "获取所有工人列表（兼容旧路径）", notes = "需要携带有效的 Token")
    @GetMapping("/list")
    public R<Map<String, Object>> getAllWorkersLegacy() {
        return getAllWorkers();
    }

    @ApiOperation(value = "根据 ID 查询工人", notes = "需要携带有效的 Token")
    @GetMapping("/{id}")
    public R<WorkerDTO> getWorkerById(
            @ApiParam(value = "工人 ID", required = true) @PathVariable Long id) {
        WorkerDTO worker = workerService.getWorkerById(id);
        return R.ok(worker);
    }

    @ApiOperation(value = "搜索工人", notes = "根据姓名模糊查询，需要携带有效的 Token")
    @GetMapping("/search")
    public R<Map<String, Object>> searchWorkers(
            @ApiParam(value = "姓名关键字") @RequestParam(required = false) String name) {
        List<WorkerDTO> workers = workerService.searchWorkers(name);
        Map<String, Object> data = new HashMap<>();
        data.put("list", workers);
        data.put("total", workers.size());
        return R.ok(data);
    }

    @ApiOperation(value = "新增工人", notes = "需要携带有效的 Token")
    @PostMapping
    public R<Long> addWorker(@Valid @RequestBody WorkerDTO workerDTO) {
        Long id = workerService.addWorker(workerDTO);
        return R.ok("新增成功", id);
    }

    @ApiOperation(value = "新增工人（兼容旧路径）", notes = "需要携带有效的 Token")
    @PostMapping("/add")
    public R<Long> addWorkerLegacy(@Valid @RequestBody WorkerDTO workerDTO) {
        return addWorker(workerDTO);
    }

    @ApiOperation(value = "删除工人", notes = "需要携带有效的 Token")
    @DeleteMapping("/{id}")
    public R<Void> deleteWorker(
            @ApiParam(value = "工人 ID", required = true) @PathVariable Long id) {
        workerService.deleteWorker(id);
        return R.ok("删除成功", null);
    }

    @ApiOperation(value = "删除工人（兼容旧路径）", notes = "需要携带有效的 Token")
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteWorkerLegacy(
            @ApiParam(value = "工人 ID", required = true) @PathVariable Long id) {
        return deleteWorker(id);
    }

    @ApiOperation(value = "更新工人", notes = "需要携带有效的 Token")
    @PutMapping
    public R<Void> updateWorker(@Valid @RequestBody WorkerDTO workerDTO) {
        workerService.updateWorker(workerDTO);
        return R.ok("更新成功", null);
    }

    @ApiOperation(value = "更新工人（兼容旧路径）", notes = "需要携带有效的 Token")
    @PutMapping("/update")
    public R<Void> updateWorkerLegacy(@Valid @RequestBody WorkerDTO workerDTO) {
        return updateWorker(workerDTO);
    }

    @ApiOperation(value = "获取工人统计数据", notes = "需要携带有效的 Token")
    @GetMapping("/stats")
    public R<Map<String, Object>> getWorkerStats() {
        long total = workerService.getWorkerCount();
        List<WorkerDTO> allWorkers = workerService.getAllWorkers();
        long working = allWorkers.stream().filter(w -> w.getStatus() != null && w.getStatus() == 1).count();
        long onLeave = allWorkers.stream().filter(w -> w.getStatus() != null && w.getStatus() == 2).count();
        long offDuty = allWorkers.stream().filter(w -> w.getStatus() != null && w.getStatus() == 0).count();
        long attendedToday = allWorkers.stream().filter(w -> w.getAttendanceToday() != null && w.getAttendanceToday() == 1).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("working", working);
        stats.put("onLeave", onLeave);
        stats.put("offDuty", offDuty);
        stats.put("attendedToday", attendedToday);
        stats.put("notAttendedToday", Math.max(0, total - attendedToday));
        stats.put("newThisMonth", 0L); // 可根据需要实现

        return R.ok(stats);
    }
}
