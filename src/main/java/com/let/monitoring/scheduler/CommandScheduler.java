
package com.let.monitoring.scheduler;

import com.let.monitoring.common.ConfigLoader;
import com.let.monitoring.common.RemoteCommandExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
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
            Path dir = Paths.get(path);
            try{
                //기존에 있는 파일을 bak 파일로 이동 시킨다
                Path archiveRoot = Paths.get(dir+"/bak");

                Path archivedTo = moveAllFilesToArchive(dir, archiveRoot);
            }catch (Exception e){
                e.printStackTrace();
            }
            for (String cmd : commands) {
                //사용자가 원하는 저장 경로
                try {

                    //파일 저장 시작
                    String commandResult = executor.runRemoteCommand(cmd);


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
                    //파일 저장 끝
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

    private static Path moveAllFilesToArchive(Path outDir, Path archiveRoot) throws IOException {
        Files.createDirectories(outDir);
        Files.createDirectories(archiveRoot);

        // 실행 단위로 묶어서 보관(충돌 방지)
        Path archiveDir = archiveRoot.resolve(LocalDateTime.now().format(TS_FORMAT));
        Files.createDirectories(archiveDir);

        try (DirectoryStream<Path> ds = Files.newDirectoryStream(outDir)) {
            for (Path p : ds) {
                if (!Files.isRegularFile(p)) continue; // 폴더 등은 건드리지 않음
                Files.move(
                        p,
                        archiveDir.resolve(p.getFileName()),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        }

        return archiveDir;
    }

}
