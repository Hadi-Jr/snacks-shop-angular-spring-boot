package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class YourSnacksApplication {
	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(YourSnacksApplication.class);
        app.addInitializers(new com.example.demo.configuration.LocalDemoSetup());
        app.run(args);
	}
}
