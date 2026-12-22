package org.example.passjava.study.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AiQuotaConfig {

    @Bean("aiQuotaClock")
    public Clock aiQuotaClock(
            @Value("${passjava.ai-quota.zone:Asia/Shanghai}")
            String zone
    ) {

        return Clock.system(
                ZoneId.of(zone)
        );
    }
}