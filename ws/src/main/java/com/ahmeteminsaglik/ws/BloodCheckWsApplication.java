package com.ahmeteminsaglik.ws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class BloodCheckWsApplication {
    public static void main(String[] args) {
        SpringApplication.run(BloodCheckWsApplication.class, args);
    }
}
