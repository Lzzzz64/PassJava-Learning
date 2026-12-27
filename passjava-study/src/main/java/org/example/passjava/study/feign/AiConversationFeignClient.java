package org.example.passjava.study.feign;

import org.example.passjava.study.dto.AiAdvisorRequest;
import org.example.passjava.study.dto.AiAdvisorResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "passjava-ai-service",
        contextId = "aiConversationClient"
)
public interface AiConversationFeignClient {

    @DeleteMapping(
            value = "/api/v1/conversation/{userId}/{conversationId}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    AiAdvisorResponse deleteMemory(@PathVariable("userId") Long userId,
                           @PathVariable("conversationId") String conversationId);
}