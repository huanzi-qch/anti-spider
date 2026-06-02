package qch.huanzi.antispider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.net.InetAddress;

@SpringBootApplication
public class AntiSpiderApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntiSpiderApplication.class, args);
    }

    @Value("${server.port}")
    private String port;

    /**
     * 启动成功
     */
    @Bean
    public ApplicationRunner applicationRunner() {
        //shutdown监听
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("关闭成功");
        }));

        return applicationArguments -> {
            System.out.println("启动成功，http://" + InetAddress.getLocalHost().getHostAddress()+":"+port);
        };
    }
}
