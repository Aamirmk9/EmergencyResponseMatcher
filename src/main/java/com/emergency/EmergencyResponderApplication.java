package com.emergency;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class EmergencyResponderApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EmergencyResponderApplication.class, args);
    }
}
