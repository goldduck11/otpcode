package ru.courseproject.otpcode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OtpcodeApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtpcodeApplication.class, args);
    }

}
