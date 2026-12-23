package com.exam.onlineexamination;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class OnlineExaminationApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnlineExaminationApplication.class, args);
    }
}
