
package com.let.monitoring.common;

import com.jcraft.jsch.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * JSch 를 사용하여 원격 서버에서 명령어를 실행하는 역할.
 *
 * - 비밀번호 기반 인증 사용
 * - exec 채널로 단일 명령 실행
 */
public class RemoteCommandExecutor {

    private final String host;
    private final int port;
    private final String user;
    private final String password;
    private final String strictHostKeyChecking; // "yes" / "no"

    public RemoteCommandExecutor(String host, int port, String user, String password, String strictHostKeyChecking) {
        this.host = host;
        this.port = port;
        this.user = user;
        this.password = password;
        this.strictHostKeyChecking = strictHostKeyChecking == null ? "no" : strictHostKeyChecking;
    }

    /**
     * 단일 명령어를 원격 서버에서 실행하고 결과를 표준 출력으로 찍는다.
     */

    public String runRemoteCommand(String command) throws JSchException, IOException {
        JSch jsch = new JSch();

        Session session = jsch.getSession(user, host, port);
        session.setPassword(password);

        java.util.Properties config = new java.util.Properties();
        config.put("StrictHostKeyChecking", strictHostKeyChecking);
        session.setConfig(config);

        System.out.printf("[세션 연결 시도] %s@%s:%d (StrictHostKeyChecking=%s)%n",
                user, host, port, strictHostKeyChecking);

        session.connect(10_000); // 10초 타임아웃

        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(command);
        channel.setInputStream(null);
        channel.setErrStream(System.err);


        var in = channel.getInputStream();
        channel.connect();

        //결과 값
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(in))) {

            String line;
            while ((line = reader.readLine()) != null) {
                // 콘솔 출력
//                System.out.println("[" + host + "] " + line);
                // 결과에 누적
                result.append(line).append(System.lineSeparator());
            }

        } finally {
            channel.disconnect();
            session.disconnect();
        }
        return result.toString();
    }
}
