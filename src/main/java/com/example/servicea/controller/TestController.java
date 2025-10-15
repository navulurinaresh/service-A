package com.example.servicea.controller;

import com.example.servicea.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class TestController {

    @Autowired
    private TestService testService;

    @GetMapping("/circuit/test")
    public Mono<String> test() {
        return testService.getEmployees();
    }
    @GetMapping("/retry/test")
    public Mono<String> testRetry() {
        return Mono.fromCallable(testService::getEmployeesRtry);
    }

}
