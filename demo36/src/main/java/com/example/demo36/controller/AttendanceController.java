package com.example.demo36.controller;

import com.example.demo36.dto.AttendanceActionDTO;
import com.example.demo36.dto.AttendanceDTO;
import com.example.demo36.dto.R;
import com.example.demo36.exception.BizException;
import com.example.demo36.service.AttendanceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@Api(tags = "Attendance")
@Validated
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping
    @ApiOperation("List attendance records")
    public R<Map<String, Object>> list(@RequestParam(required = false) String workDate,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String workerName) {
        List<AttendanceDTO> records = attendanceService.list(workDate, status, workerName);
        Map<String, Object> data = new HashMap<>();
        data.put("list", records);
        data.put("total", records.size());
        return R.ok(data);
    }

    @GetMapping("/stats")
    @ApiOperation("Get attendance statistics")
    public R<Map<String, Object>> stats(@RequestParam(required = false) String workDate) {
        return R.ok(attendanceService.stats(workDate));
    }

    @PostMapping("/check-in")
    @ApiOperation("Check in")
    public R<AttendanceDTO> checkIn(@Valid @RequestBody AttendanceActionDTO action,
                                    @RequestAttribute("role") String role) {
        requireAdmin(role);
        return R.ok("Check in success", attendanceService.checkIn(action));
    }

    @PostMapping("/check-out")
    @ApiOperation("Check out")
    public R<AttendanceDTO> checkOut(@Valid @RequestBody AttendanceActionDTO action,
                                     @RequestAttribute("role") String role) {
        requireAdmin(role);
        return R.ok("Check out success", attendanceService.checkOut(action));
    }

    @PostMapping("/absent")
    @ApiOperation("Mark absent")
    public R<AttendanceDTO> markAbsent(@Valid @RequestBody AttendanceActionDTO action,
                                       @RequestAttribute("role") String role) {
        requireAdmin(role);
        return R.ok("Marked absent", attendanceService.markAbsent(action));
    }

    @PostMapping("/status")
    @ApiOperation("Update attendance status")
    public R<AttendanceDTO> updateStatus(@Valid @RequestBody AttendanceActionDTO action,
                                         @RequestAttribute("role") String role) {
        requireAdmin(role);
        return R.ok("Attendance updated", attendanceService.updateStatus(action));
    }

    @PostMapping("/cancel")
    @ApiOperation("Cancel attendance")
    public R<Void> cancel(@Valid @RequestBody AttendanceActionDTO action,
                          @RequestAttribute("role") String role) {
        requireAdmin(role);
        attendanceService.cancel(action);
        return R.ok("Attendance canceled", null);
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw BizException.forbidden("仅管理员可操作考勤");
        }
    }
}
