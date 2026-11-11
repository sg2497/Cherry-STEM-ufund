package com.ufund.api.ufundapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
// Scheduling is used to run tasks at specified times, will assist in deleting sessions.
@EnableScheduling
public class UfundApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(UfundApiApplication.class, args);
	}

}
