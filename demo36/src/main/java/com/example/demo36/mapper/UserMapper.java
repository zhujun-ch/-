package com.example.demo36.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo36.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
