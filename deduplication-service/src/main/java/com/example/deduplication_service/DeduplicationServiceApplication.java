package com.example.deduplication_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DeduplicationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeduplicationServiceApplication.class, args);
	}

}
