package com.let.monitoring.controller;

import com.let.monitoring.common.RemoteCommandExecutor;
import com.let.monitoring.dto.MonitoringDTO;
import com.let.monitoring.scheduler.CommandScheduler;
import com.let.monitoring.service.MonitoringService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * packageName    : com.let.monitoring.controller
 * fileName       : ServerMonitoringController
 * author         : jun
 * date           : 25. 12. 9.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 25. 12. 9.        jun       최초 생성
 */
@RestController("/test")
public class ServerMonitoringController {

    @Autowired
    private MonitoringService monitoringService;
    @GetMapping("/check")
    public ResponseEntity<MonitoringDTO.MonitoringResponse >check(@ParameterObject MonitoringDTO.MonitoringRequest req){
        MonitoringDTO.MonitoringResponse result = monitoringService.monitoringCheck(req);
        return ResponseEntity.ok(result);
    }
}
