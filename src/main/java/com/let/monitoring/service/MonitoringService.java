package com.let.monitoring.service;

import com.let.monitoring.dto.MonitoringDTO;

/**
 * packageName    : com.let.monitoring.service
 * fileName       : MonitoringService
 * author         : jun
 * date           : 25. 12. 9.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 25. 12. 9.        jun       최초 생성
 */
public interface MonitoringService {
    MonitoringDTO.MonitoringResponse monitoringCheck(MonitoringDTO.MonitoringRequest req);
}
