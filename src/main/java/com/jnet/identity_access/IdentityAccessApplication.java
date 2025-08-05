package com.jnet.identity_access;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class IdentityAccessApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityAccessApplication.class, args);
	}

}
