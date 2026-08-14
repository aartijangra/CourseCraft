package com.eAssess.payment_service.FeignClent;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "AUTH-SERVICE")
public interface AuthServiceClient {
    @GetMapping("/auth/user/{userId}")
    String getUserById(@PathVariable("userId") String userId);
}
