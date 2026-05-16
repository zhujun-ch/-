package com.example.demo36.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class PageData {
    // 当前页码
    @TableField(exist = false)
    private int page;
    // 每页显示的记录数
    @TableField(exist = false)
    private int size;
}
