package com.let.monitoring.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * packageName    : com.let.monitoring.config
 * fileName       : OpenApiConfig
 * author         : jun
 * date           : 25. 12. 9.
 * description    :
 * ===========================================================
 * DATE              AUTHOR             NOTE
 * -----------------------------------------------------------
 * 25. 12. 9.        jun       최초 생성
 */

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI serverMonitoringOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Server Monitoring API")
                        .description("원격 서버 df -h / ls -al 결과 모니터링용 API")
                        .version("v1.0.0"));
    }
}
