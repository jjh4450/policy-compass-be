package com.jeje.policycompass.global.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 공공데이터 프로퍼티를 매핑한다.
 */
@Configuration
@ConfigurationProperties(prefix = "pubdata")
@Data
public class PubDataProperties {

    private final Geo geo = new Geo();
    private final Kstartup kstartup = new Kstartup();
    private final MsitBusinessNotice msitBusinessNotice = new MsitBusinessNotice();
    private String key;

    @Data
    public static class Geo {
        private String baseUrl;
    }

    @Data
    public static class Kstartup {
        private String baseUrl;
    }

    @Data
    public static class MsitBusinessNotice {
        private String baseUrl;
    }
}