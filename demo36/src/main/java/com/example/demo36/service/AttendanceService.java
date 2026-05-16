package com.example.demo36.service;

import com.example.demo36.dto.AttendanceActionDTO;
import com.example.demo36.dto.AttendanceDTO;

import java.util.List;
import java.util.Map;

public interface AttendanceService {

    List<AttendanceDTO> list(String workDate, String status, String workerName);

    AttendanceDTO checkIn(AttendanceActionDTO action);

    AttendanceDTO checkOut(AttendanceActionDTO action);

    AttendanceDTO markAbsent(AttendanceActionDTO action);

    AttendanceDTO updateStatus(AttendanceActionDTO action);

    void cancel(AttendanceActionDTO action);

    Map<String, Object> stats(String workDate);
}
