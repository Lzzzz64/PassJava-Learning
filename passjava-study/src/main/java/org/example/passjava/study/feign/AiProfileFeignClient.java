package org.example.passjava.study.feign;

import org.example.passjava.study.dto.AiProfileRequest;
import org.example.passjava.study.dto.AiProfileResponse;
import org.example.passjava.study.dto.AiScoreRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "passjava-ai-service",
        contextId = "aiProfileClient",
        url = "${ai.service.url}"
)
public interface AiProfileFeignClient {

    @PostMapping(
            value = "/api/v1/profile",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    AiProfileResponse analyze(
            @RequestBody AiProfileRequest request
    );
}