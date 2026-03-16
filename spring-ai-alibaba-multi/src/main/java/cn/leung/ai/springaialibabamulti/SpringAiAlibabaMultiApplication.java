package cn.leung.ai.springaialibabamulti;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;

@SpringBootApplication
@EnableWebSocketMessageBroker
public class SpringAiAlibabaMultiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiAlibabaMultiApplication.class, args);
    }

}
