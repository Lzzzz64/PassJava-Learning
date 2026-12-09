package org.example.passjava.study.feign;

import org.example.passjava.study.dto.AiPracticeRequest;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "passjava-ai-service",
        contextId = "aiPracticeClient",
        url = "${ai.service.url}"
)
public interface AiPracticeFeignClient {

    @PostMapping(
            value = "/api/v1/practice",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    AiPracticeResponse generate(
            @RequestBody AiPracticeRequest request
    );
}