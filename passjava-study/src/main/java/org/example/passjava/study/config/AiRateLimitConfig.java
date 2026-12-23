package org.example.passjava.study.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

// Redis Lua 脚本配置
@Configuration
public class AiRateLimitConfig {

    @Bean("aiRateLimitScript")
    public DefaultRedisScript<Long> aiRateLimitScript() {

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();

        script.setLocation(
                new ClassPathResource(
                        "lua/ai_rate_limit.lua"
                )
        );

        script.setResultType(Long.class);

        return script;
    }
}