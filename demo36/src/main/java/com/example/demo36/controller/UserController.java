package com.example.demo36.controller;

import com.example.demo36.dto.R;
import com.example.demo36.entity.SysUser;
import com.example.demo36.service.UserService;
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
 * 用户管理控制器（RESTful API）
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@Api(tags = "用户管理", description = "管理系统登录用户")
@Validated
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ApiOperation(value = "获取所有用户列表", notes = "需要携带有效的 Token")
    @GetMapping
    public R<Map<String, Object>> getAllUsers() {
        List<SysUser> users = userService.getAllUsers();
        Map<String, Object> data = new HashMap<>();
        data.put("list", users);
        data.put("total", users.size());
        return R.ok(data);
    }

    @ApiOperation(value = "根据 ID 查询用户", notes = "需要携带有效的 Token")
    @GetMapping("/{id}")
    public R<SysUser> getUserById(
            @ApiParam(value = "用户 ID", required = true) @PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return R.ok(user);
    }

    @ApiOperation(value = "搜索用户", notes = "根据用户名模糊查询，需要携带有效的 Token")
    @GetMapping("/search")
    public R<Map<String, Object>> searchUsers(
            @ApiParam(value = "用户名关键字") @RequestParam(required = false) String username) {
        List<SysUser> users = userService.searchUsers(username);
        Map<String, Object> data = new HashMap<>();
        data.put("list", users);
        data.put("total", users.size());
        return R.ok(data);
    }

    @ApiOperation(value = "新增用户", notes = "需要携带有效的 Token")
    @PostMapping
    public R<Long> addUser(@Valid @RequestBody SysUser user) {
        Long id = userService.addUser(user);
        return R.ok("新增成功", id);
    }

    @ApiOperation(value = "更新用户", notes = "需要携带有效的 Token")
    @PutMapping
    public R<Void> updateUser(@Valid @RequestBody SysUser user,
                              @RequestAttribute("userId") Long currentUserId,
                              @RequestAttribute("role") String currentUserRole) {
        userService.updateUser(user, currentUserId, currentUserRole);
        return R.ok("更新成功", null);
    }

    @ApiOperation(value = "删除用户", notes = "需要携带有效的 Token")
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(
            @ApiParam(value = "用户 ID", required = true) @PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok("删除成功", null);
    }

    @ApiOperation(value = "获取用户统计数据", notes = "需要携带有效的 Token")
    @GetMapping("/stats")
    public R<Map<String, Object>> getUserStats() {
        List<SysUser> allUsers = userService.getAllUsers();
        long total = allUsers.size();
        long active = allUsers.stream().filter(u -> u.getStatus() != null && u.getStatus() == 1).count();
        long disabled = allUsers.stream().filter(u -> u.getStatus() != null && u.getStatus() == 0).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("active", active);
        stats.put("disabled", disabled);

        return R.ok(stats);
    }
}
