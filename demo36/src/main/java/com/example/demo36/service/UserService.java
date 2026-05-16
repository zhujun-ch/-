package com.example.demo36.service;

import com.example.demo36.entity.SysUser;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 获取所有用户
     */
    List<SysUser> getAllUsers();

    /**
     * 根据ID获取用户
     */
    SysUser getUserById(Long id);

    /**
     * 搜索用户（根据用户名模糊查询）
     */
    List<SysUser> searchUsers(String username);

    /**
     * 新增用户
     */
    Long addUser(SysUser user);

    /**
     * 更新用户
     * @param user 要更新的用户信息
     * @param currentUserId 当前登录用户ID
     * @param currentUserRole 当前登录用户角色
     */
    void updateUser(SysUser user, Long currentUserId, String currentUserRole);

    /**
     * 删除用户
     */
    void deleteUser(Long id);
}
