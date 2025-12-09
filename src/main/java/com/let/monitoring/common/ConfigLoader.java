
package com.let.monitoring.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * classpath 에서 설정 파일을 읽어오는 유틸리티.
 */
public class ConfigLoader {

    public static Properties loadProperties(String resourceName) throws IOException {
        Properties props = new Properties();
        try (InputStream is = ConfigLoader.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new IOException("설정 파일을 찾을 수 없습니다: " + resourceName);
            }
            props.load(is);
        }
        return props;
    }
}
