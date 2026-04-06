package com.example.demo36.contorller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo36.entity.Worker;
import com.example.demo36.mapper.WorkerMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/worker")
@Api(tags = "环卫工人管理", description = "提供环卫工人的增删改查功能")
@Validated
public class WorkerController {

    @Autowired
    private WorkerMapper workerMapper;

    @ApiOperation(value = "获取所有工人列表", notes = "需要携带有效的 Token")
    @GetMapping("/list")
    public Map<String, Object> getAllWorkers(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        List<Worker> workers = workerMapper.selectList(null);
        result.put("code", 200);
        result.put("data", workers);
        result.put("total", workers.size());
        return result;
    }

    @ApiOperation(value = "根据 ID 查询工人", notes = "需要携带有效的 Token")
    @GetMapping("/{id}")
    public Map<String, Object> getWorkerById(
            @ApiParam(value = "工人 ID", required = true) @PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Worker worker = workerMapper.selectById(id);
        if (worker != null) {
            result.put("code", 200);
            result.put("data", worker);
        } else {
            result.put("code", 404);
            result.put("message", "工人不存在");
        }
        return result;
    }

    @ApiOperation(value = "搜索工人", notes = "根据姓名模糊查询，需要携带有效的 Token")
    @GetMapping("/search")
    public Map<String, Object> searchWorkers(
            @ApiParam(value = "姓名关键字") @RequestParam(required = false) String name) {
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<Worker> queryWrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        List<Worker> workers = workerMapper.selectList(queryWrapper);
        result.put("code", 200);
        result.put("data", workers);
        result.put("total", workers.size());
        return result;
    }

    @ApiOperation(value = "新增工人", notes = "需要携带有效的 Token")
    @PostMapping("/add")
    public Map<String, Object> addWorker(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        // 验证必填字段
        if (params.get("name") == null || String.valueOf(params.get("name")).trim().isEmpty()) {
            result.put("code", 400);
            result.put("message", "姓名不能为空");
            return result;
        }
        if (params.get("gender") == null || String.valueOf(params.get("gender")).trim().isEmpty()) {
            result.put("code", 400);
            result.put("message", "性别不能为空");
            return result;
        }
        if (params.get("address") == null || String.valueOf(params.get("address")).trim().isEmpty()) {
            result.put("code", 400);
            result.put("message", "地址不能为空");
            return result;
        }

        // 构建 Worker 对象
        Worker worker = new Worker();
        worker.setName(String.valueOf(params.get("name")));
        worker.setAge(params.get("age") != null ? Integer.parseInt(String.valueOf(params.get("age"))) : null);
        worker.setGender(String.valueOf(params.get("gender")));
        worker.setPhone(params.get("phone") != null ? String.valueOf(params.get("phone")) : null);
        worker.setIdCard(params.get("idCard") != null ? String.valueOf(params.get("idCard")) : null);
        worker.setAddress(String.valueOf(params.get("address")));
        worker.setStatus(params.get("status") != null ? Integer.parseInt(String.valueOf(params.get("status"))) : 1);

        // 处理日期
        if (params.get("entryDate") != null && !String.valueOf(params.get("entryDate")).isEmpty()) {
            String entryDateStr = String.valueOf(params.get("entryDate"));
            // 前端格式是 yyyy-MM-dd，转换为 LocalDateTime
            worker.setEntryDate(LocalDateTime.parse(entryDateStr + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        workerMapper.insert(worker);
        result.put("code", 200);
        result.put("message", "新增成功");
        return result;
    }

    @ApiOperation(value = "删除工人", notes = "需要携带有效的 Token")
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteWorker(
            @ApiParam(value = "工人 ID", required = true) @PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Worker worker = workerMapper.selectById(id);
        if (worker == null) {
            result.put("code", 404);
            result.put("message", "工人不存在");
            return result;
        }

        workerMapper.deleteById(id);
        result.put("code", 200);
        result.put("message", "删除成功");
        return result;
    }
}