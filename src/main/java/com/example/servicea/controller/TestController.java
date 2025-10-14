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

    /**
     * Handle GET /circuit/test and retrieve employee data.
     *
     * @return the employee data as a String
     */
    @GetMapping("/circuit/test")
    public Mono<String> test() {
        return testService.getEmployes();
    }
    /**
     * Return employee data obtained via the service's retry-enabled retrieval method.
     *
     * @return a String containing the employee data returned by the service
     */
    @GetMapping("/retry/test")
    public String testRetry() {
        return testService.getEmployeesRtry();
    }

}