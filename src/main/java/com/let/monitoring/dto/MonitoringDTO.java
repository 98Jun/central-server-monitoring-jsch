package com.let.monitoring.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * packageName    : com.let.monitoring.dto
 * fileName       : MonitoringDTO
 * author         : jun
 * date           : 25. 12. 9.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 25. 12. 9.        jun       최초 생성
 */
public class MonitoringDTO {

    @Getter@Setter
    public static class MonitoringRequest{
        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "아이피")
        private String ip;

        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "접속 포트")
        private int port;

        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "계정")
        private String user;

        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "계정 비밀번호")
        private String password;

        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "사용할 명령어")
        private String commands;

        @NotNull(message = "필수 값 누락") @NotBlank(message = "필수 값 누락") @NotEmpty(message = "필수 값 누락")
        @Schema(description = "결과값 저장될 파일 경로")
        private String filePath;

    }

    @Getter@Setter
    public static class MonitoringResponse{
        private boolean success;
        private List<String> msg;
        public MonitoringResponse(boolean success, List<String> msg){
            this.success = success;
            this.msg = msg;
        }

    }
}
