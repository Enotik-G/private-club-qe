package org.example.privateclubqe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class PrivateClubQeApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrivateClubQeApplication.class, args);
    }

}
