package com.ecommerce.ims.select;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class SelectionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SelectionServiceApplication.class, args);
	}

}
