package com.example.demo36.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo36.entity.SysUser;
import com.example.demo36.exception.BizException;
import com.example.demo36.mapper.UserMapper;
import com.example.demo36.service.UserService;
import com.example.demo36.util.MD5Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public List<SysUser> getAllUsers() {
        return userMapper.selectList(null);
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        return user;
    }

    @Override
    public List<SysUser> searchUsers(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        return userMapper.selectList(wrapper);
    }

    @Override
    public Long addUser(SysUser user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BizException("用户名已存在");
        }

        // 密码加密
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("123456"); // 默认密码
        }
        user.setPassword(MD5Util.encrypt(user.getPassword()));

        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        user.setCreatedTime(LocalDateTime.now());

        userMapper.insert(user);
        return user.getId();
    }

    @Override
    public void updateUser(SysUser user, Long currentUserId, String currentUserRole) {
        if (user.getId() == null) {
            throw new BizException("用户ID不能为空");
        }

        SysUser existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw BizException.notFound("用户不存在");
        }

        // 权限检查：只有管理员可以修改其他用户，普通用户只能修改自己
        if (!"ADMIN".equals(currentUserRole) && !currentUserId.equals(user.getId())) {
            throw new BizException("无权限：普通用户只能修改自己的信息");
        }

        // 普通用户不能修改自己的角色
        if (!"ADMIN".equals(currentUserRole) && currentUserId.equals(user.getId())) {
            // 保持原有角色，不允许修改
            user.setRole(existUser.getRole());
        }

        // 如果要更新密码，需要加密
        if (StringUtils.hasText(user.getPassword()) && !user.getPassword().equals(existUser.getPassword())) {
            user.setPassword(MD5Util.encrypt(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }

        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        userMapper.deleteById(id);
    }
}
