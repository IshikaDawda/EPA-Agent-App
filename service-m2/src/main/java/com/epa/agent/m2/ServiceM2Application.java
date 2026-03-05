package com.epa.agent.m2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ServiceM2Application {

    public static void main(String[] args) {
        SpringApplication.run(ServiceM2Application.class, args);
    }
}
