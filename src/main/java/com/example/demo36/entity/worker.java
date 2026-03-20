package com.example.demo36.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("worker")
public class worker {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer age;

    private String gender;

    private String phone;

    private String idCard;

    private String address;

    private LocalDateTime entryDate;

    private Integer status;
}
