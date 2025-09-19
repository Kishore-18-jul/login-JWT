package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = "Entity")
@EnableJpaRepositories(basePackages = "loginrepository")
@ComponentScan(basePackages = {"controller","Entity","loginrepository","service","security","util","dto"})
@SpringBootApplication
public class LoginApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoginApiApplication.class, args);
    }
}