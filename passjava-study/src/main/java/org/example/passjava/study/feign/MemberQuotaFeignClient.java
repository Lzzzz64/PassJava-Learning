package org.example.passjava.study.feign;

import org.example.passjava.study.common.Result;
import org.example.passjava.study.vo.UmsUserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "passjava-member")
public interface MemberQuotaFeignClient {

    @GetMapping("/auth/internal/{id}")
    Result<UmsUserVO> check(
            @PathVariable("id") Long userId,
            @RequestHeader("Authorization") String authorization
            );
}