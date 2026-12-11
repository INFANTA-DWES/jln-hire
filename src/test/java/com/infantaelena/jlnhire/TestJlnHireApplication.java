package com.infantaelena.jlnhire;

import org.springframework.boot.SpringApplication;

public class TestJlnHireApplication {

    public static void main(String[] args) {
        SpringApplication.from(JlnHireApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
