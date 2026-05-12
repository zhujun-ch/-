package com.example.demo36.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AttendanceActionDTO {

    @NotNull(message = "workerId is required")
    private Long workerId;

    private String workDate;

    private String location;

    private String note;

    private String status;
}
