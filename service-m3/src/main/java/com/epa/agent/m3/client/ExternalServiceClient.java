package com.epa.agent.m3.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "external-service", url = "${external.service.url:https://jsonplaceholder.typicode.com}")
public interface ExternalServiceClient {

    @GetMapping("/posts")
    List<Map<String, Object>> getPosts();

    @GetMapping("/posts/{id}")
    Map<String, Object> getPostById(@PathVariable("id") Long id);

    @GetMapping("/users")
    List<Map<String, Object>> getUsers();

    @GetMapping("/users/{id}")
    Map<String, Object> getUserById(@PathVariable("id") Long id);
}
