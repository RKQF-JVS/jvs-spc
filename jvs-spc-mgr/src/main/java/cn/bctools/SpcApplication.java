package cn.bctools;

import cn.bctools.feign.annotation.EnableJvsFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@EnableJvsFeignClients
@EnableDiscoveryClient
public class SpcApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpcApplication.class, args);
    }
}
