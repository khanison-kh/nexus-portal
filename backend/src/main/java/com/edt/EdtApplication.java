package com.edt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
@org.springframework.scheduling.annotation.EnableAsync
public class EdtApplication {

	public static void main(String[] args) {
		SpringApplication.run(EdtApplication.class, args);
	}

}
