package com.example.demo36.contorller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo36.entity.Worker;
import com.example.demo36.mapper.WorkerMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/worker")
@Api(tags = "环卫工人管理", description = "提供环卫工人的增删改查功能")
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
}