package com.simplebank.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.simplebank.demo.Service.UserService;

@Configuration
@SpringBootTest
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

	@Bean
    public CommandLineRunner test(UserService service) {
        return args -> {
            service.createUser("test@mail.com", "1234");
        };
    }

}
