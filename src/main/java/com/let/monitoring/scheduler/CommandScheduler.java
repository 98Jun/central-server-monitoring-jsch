
package com.let.monitoring.scheduler;

import com.let.monitoring.common.ConfigLoader;
import com.let.monitoring.common.RemoteCommandExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 정각마다 원격 서버에서 지정된 명령어들을 실행하는 스케줄러.
 * JSch 기반 SSH 실행.
 */
@Component
@RequiredArgsConstructor
public class CommandScheduler {

    private static final DateTimeFormatter TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    // 매 정각 실행
    @Scheduled(cron = "0 0 * * * *")
    public void runAtTopOfHour() {
        try {
            Properties properties = ConfigLoader.loadProperties("monitoring-config.properties");

            String host = properties.getProperty("remote.host");
            String portStr = properties.getProperty("remote.port", "22"); // 243 말고 22가 맞다면 이거도 수정
            String user = properties.getProperty("remote.user");
            String password = properties.getProperty("remote.password");
            String path = properties.getProperty("remote.path");

            String commandsRaw = properties.getProperty("remote.commands", "df -h");
            String strictHostKeyChecking = properties.getProperty("ssh.strictHostKeyChecking", "no");

            if (host == null || user == null || password == null) {
                throw new IllegalStateException("remote.host, remote.user, remote.password 설정은 필수입니다.");
            }

            int port = Integer.parseInt(portStr);

            //명령어 하나씩 분해
            List<String> commands = Arrays.stream(commandsRaw.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            RemoteCommandExecutor executor = new RemoteCommandExecutor(
                    host,
                    port,
                    user,
                    password,
                    strictHostKeyChecking
            );

            //System.out.printf("대상 서버: %s@%s:%d, 명령어: %s%n", user, host, port, commands);

            System.out.println("===== 정각 작업 시작 =====");
            for (String cmd : commands) {
                try {
                    String commandResult = executor.runRemoteCommand(cmd);

                    //사용자가 원하는 저장 경로
                    Path dir = Paths.get(path);
                    Files.createDirectories(dir);

                    //파일명 생성
                    String fileCreateTime = LocalDateTime.now().format(TS_FORMAT);
                    String safeCmd = cmd.replaceAll("[^a-zA-Z0-9._-]", "_");
                    Path file = dir.resolve(safeCmd+"_"+host+"_"+fileCreateTime+".txt");

                    //파일 생성
                    Files.writeString(
                            file,
                            commandResult,
                            StandardCharsets.UTF_8
                    );

                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException("명령어 호출 중 오류 발생");
                }
            }
            System.out.println("===== 정각 작업 종료 =====");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
