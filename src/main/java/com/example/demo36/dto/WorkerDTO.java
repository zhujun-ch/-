package com.example.demo36.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 工人数据传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "工人数据对象", description = "用于工人信息的传输")
public class WorkerDTO {

    @ApiModelProperty(value = "工人ID", example = "1")
    private Long id;

    @NotBlank(message = "姓名不能为空")
    @ApiModelProperty(value = "姓名", required = true, example = "张三")
    private String name;

    @NotNull(message = "年龄不能为空")
    @ApiModelProperty(value = "年龄", example = "35")
    private Integer age;

    @NotBlank(message = "性别不能为空")
    @ApiModelProperty(value = "性别", example = "男")
    private String gender;

    @ApiModelProperty(value = "电话", example = "13800138000")
    private String phone;

    @ApiModelProperty(value = "身份证号", example = "110101199001011234")
    private String idCard;

    @NotBlank(message = "地址不能为空")
    @ApiModelProperty(value = "地址", required = true, example = "北京市朝阳区")
    private String address;

    @ApiModelProperty(value = "Cleaning toilet name", example = "A区1号公厕")
    private String toiletName;

    @ApiModelProperty(value = "Cleaning time", example = "06:30-08:30")
    private String cleaningTime;

    @ApiModelProperty(value = "Today attendance: 1 checked in, 0 not checked in", example = "1")
    private Integer attendanceToday;

    @ApiModelProperty(value = "入职日期", example = "2024-01-15")
    private String entryDate;

    @NotNull(message = "状态不能为空")
    @ApiModelProperty(value = "状态 1:在职 0:离职", example = "1")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private String createdTime;
}
