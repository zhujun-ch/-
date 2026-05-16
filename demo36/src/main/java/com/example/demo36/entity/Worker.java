package com.example.demo36.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@TableName("worker")
public class Worker {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotNull(message = "年龄不能为空")
    private Integer age;

    @NotBlank(message = "性别不能为空")
    private String gender;

    private String phone;

    private String idCard;

    @NotBlank(message = "地址不能为空")
    private String address;

    private String toiletName;

    private String cleaningTime;

    private Integer attendanceToday;

    // 接收前端传来的日期字符串，手动转换
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime entryDate;

    @NotNull(message = "状态不能为空")
    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updateTime;
}
