package com.example.admin_page;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@ComponentScan(basePackages = {"com.example.admin_page"})
@SpringBootApplication
public class AdminPageApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdminPageApplication.class, args);
	}

}
