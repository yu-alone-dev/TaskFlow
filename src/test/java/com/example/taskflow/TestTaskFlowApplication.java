package com.example.taskflow;

import org.springframework.boot.SpringApplication;

public class TestTaskFlowApplication {

    static void main(String[] args) {
        SpringApplication.from(TaskFlowApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
