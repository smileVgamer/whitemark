package dev.smilevgamer.shortlink.aggregation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 短链接聚合应用

 */
//@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {
        "dev.smilevgamer.shortlink.admin",
        "dev.smilevgamer.shortlink.project",
        "dev.smilevgamer.shortlink.aggregation"
})
@MapperScan(value = {
        "dev.smilevgamer.shortlink.project.dao.mapper",
        "dev.smilevgamer.shortlink.admin.dao.mapper"
})
public class AggregationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AggregationServiceApplication.class, args);
    }
}