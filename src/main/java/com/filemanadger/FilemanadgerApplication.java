package com.filemanadger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FilemanadgerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FilemanadgerApplication.class, args);
	}

}
