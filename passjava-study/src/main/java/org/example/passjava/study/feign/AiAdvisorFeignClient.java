package org.example.passjava.study.feign;

import org.example.passjava.study.dto.AiAdvisorRequest;
import org.example.passjava.study.dto.AiAdvisorResponse;
import org.example.passjava.study.dto.AiPracticeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "passjava-ai-service",
        contextId = "aiAdvisorClient",
        url = "${ai.service.url}"
)
public interface AiAdvisorFeignClient {

    @PostMapping(
            value = "/api/v1/advisor",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    AiAdvisorResponse chat(
            @RequestBody AiAdvisorRequest request
    );
}