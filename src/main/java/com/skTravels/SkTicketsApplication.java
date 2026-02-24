package com.skTravels;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SkTicketsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SkTicketsApplication.class, args);
	}

}
