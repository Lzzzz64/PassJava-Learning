package org.example.passjava.study.feign;

import org.example.passjava.study.common.Result;
import org.example.passjava.study.dto.AiScoreRequest;
import org.example.passjava.study.dto.AiScoreResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "passjava-ai-service",
        contextId = "aiScoreClient",
        url = "${ai.service.url}"
)
public interface AiScoreFeignClient {

    @PostMapping(
            value = "/api/v1/score",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    AiScoreResponse evaluate(
            @RequestBody AiScoreRequest request
    );
}