
# 중앙 서버용 간단 모니터링 Java 프로젝트 (JSch 기반 SSH)

이 프로젝트는 **중앙 서버에서 JSch 라이브러리를 사용해 원격 리눅스 서버에 SSH로 접속하고, 정각마다 `df -h`, `ls -al` 같은 명령을 실행 프로젝트

- 이전 버전: `sshpass + ssh` 명령 호출 방식
- 현재 버전: **ssh/sshpass 명령 호출 없이, 자바 코드 내부에서 바로 SSH 세션을 열어서 명령 실행 (JSch)**

## 구조

- `src/main/java/com/example/monitoring/CommandScheduler.java`
  - 설정 파일 로딩
  - 다음 정각까지 남은 시간 계산
  - 1시간마다 명령 실행 스케줄링
- `src/main/java/com/example/monitoring/RemoteCommandExecutor.java`
  - JSch 를 사용해 원격 서버에 SSH 접속
  - `exec` 채널로 원격 명령 실행 후 결과를 표준 출력에 찍음
- `src/main/java/com/example/monitoring/ConfigLoader.java`
  - classpath 에서 properties 파일 로딩
- `src/main/resources/monitoring-config.properties`
  - 모니터링 대상 서버(IP, 포트, 계정, 비밀번호), 실행할 명령어 설정

## 설정

`src/main/resources/monitoring-config.properties` 를 열어서 환경에 맞게 수정합니다.

```properties
remote.host=10.0.0.11
remote.port=22
remote.user=ubuntu
remote.password=your_password_here

remote.commands=df -h;ls -al /var/log

# 호스트 키 체크 여부 (테스트/내부망이면 no 로 두고, 실제 운영은 yes 로 권장)
ssh.strictHostKeyChecking=no
```

- `remote.host` : 모니터링 대상 서버 IP 또는 호스트 이름
- `remote.port` : SSH 포트 (기본 22)
- `remote.user` : SSH 접속 계정
- `remote.password` : 해당 계정의 비밀번호
- `remote.path` : 해당 파일 저장 경로
- `remote.commands` : 정각마다 실행할 명령어 목록 (`;` 로 구분)
- `ssh.strictHostKeyChecking` : JSch 의 `StrictHostKeyChecking` 설정 값 (`yes` / `no`)
  - `no` : 호스트 키 확인을 묻지 않고 진행 (테스트용/내부망용)
  - `yes` : known_hosts 기반으로 호스트 키 검증 (운영 환경 권장)

## 빌드 & 실행

프로젝트 루트에서:

```bash
./gradlew run
```

또는 jar 생성 후:

```bash
./gradlew clean build
java -jar build/libs/central-server-monitoring-jsch-0.0.1-SNAPSHOT.jar
```

실행하면 콘솔에 정각마다 원격 서버에서 실행된 `df -h`, `ls -al ...` 결과가 찍힙니다.

> 나중에 비밀번호를 없애고 키 기반 로그인으로 전환하고 싶다면
> JSch 에 private key 를 등록하는 방식으로 `RemoteCommandExecutor` 를 변경하면 됩니다.
