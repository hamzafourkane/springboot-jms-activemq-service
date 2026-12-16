package com.messaging.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@SpringBootApplication
@EnableJms
public class OrderMessagingApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderMessagingApplication.class, args);
    }
}
