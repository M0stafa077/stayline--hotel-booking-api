package com.stayline;

import com.stayline.booking.HoldProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(HoldProperties.class)
public class StaylineApplication {

    public static void main(String[] args) {
        SpringApplication.run(StaylineApplication.class, args);
    }

}
