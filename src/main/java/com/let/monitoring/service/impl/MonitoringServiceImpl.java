package com.let.monitoring.service.impl;

import com.let.monitoring.common.RemoteCommandExecutor;
import com.let.monitoring.dto.MonitoringDTO;
import com.let.monitoring.service.MonitoringService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * packageName    : com.let.monitoring.service.impl
 * fileName       : MonitoringServiceImpl
 * author         : jun
 * date           : 25. 12. 9.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 25. 12. 9.        jun       최초 생성
 */
@Service
public class MonitoringServiceImpl implements MonitoringService {
    private static final DateTimeFormatter TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    @Override
    public MonitoringDTO.MonitoringResponse monitoringCheck(MonitoringDTO.MonitoringRequest req) {
        //호스트 및 계정 세팅
        RemoteCommandExecutor executor = new RemoteCommandExecutor(
                req.getIp(),
                req.getPort(),
                req.getUser(),
                req.getPassword(),
                "no"
        );

        //명령어 하나씩 분해
        List<String> commands = Arrays.stream(req.getCommands().split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();


        List<String> commandsResult = new ArrayList<>();
        for (String cmd : commands) {
            try {
                String commandResult = executor.runRemoteCommand(cmd);

                //사용자가 원하는 저장 경로
                Path dir = Paths.get(req.getFilePath());
                Files.createDirectories(dir);

                //파일명 생성
                String fileCreateTime = LocalDateTime.now().format(TS_FORMAT);
                String safeCmd = cmd.replaceAll("[^a-zA-Z0-9._-]", "_");
                Path file = dir.resolve(safeCmd+"_"+req.getIp()+"_"+fileCreateTime+".txt");

                //파일 생성
                Files.writeString(
                        file,
                        commandResult,
                        StandardCharsets.UTF_8
                );

                //Api 에서 확인 할 결과값 저장
                commandsResult.add(commandResult);

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("명령어 호출 중 오류 발생");
            }
        }
        MonitoringDTO.MonitoringResponse result = new MonitoringDTO.MonitoringResponse(true,commandsResult);

        return result;
    }
}
