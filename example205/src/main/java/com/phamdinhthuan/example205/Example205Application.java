package com.phamdinhthuan.example205;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.phamdinhthuan")
public class Example205Application {

	public static void main(String[] args) {
		SpringApplication.run(Example205Application.class, args);
	}

}
