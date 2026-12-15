package com.devconnect.DevConnectB;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootApplication
public class DevConnectBApplication {

    @Bean
    ObjectMapper objectMapper() { return new ObjectMapper().findAndRegisterModules(); }

    public static void main(String[] args) {
        SpringApplication.run(DevConnectBApplication.class, args);

    }

}
