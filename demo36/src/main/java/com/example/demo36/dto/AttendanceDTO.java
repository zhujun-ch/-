package com.example.demo36.dto;

import lombok.Data;

@Data
public class AttendanceDTO {

    private Long id;

    private Long workerId;

    private String workerName;

    private String phone;

    private String toiletName;

    private String workDate;

    private String checkInTime;

    private String checkOutTime;

    private String status;

    private String statusText;

    private String location;

    private String note;
}
