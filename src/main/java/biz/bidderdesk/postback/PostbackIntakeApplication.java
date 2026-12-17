package biz.bidderdesk.postback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class PostbackIntakeApplication {

    public static void main(String[] arguments) {
        SpringApplication.run(PostbackIntakeApplication.class, arguments);
    }
}
