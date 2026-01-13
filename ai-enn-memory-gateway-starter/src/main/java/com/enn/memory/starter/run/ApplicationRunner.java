package com.enn.memory.starter.run;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 *  starter
 *
 * @author anyone
 * @since Thu Jan 08 15:18:29 CST 2026
 */
@SpringBootApplication(
    scanBasePackages = { "com.enn.memory" }
)
@EnableAspectJAutoProxy(proxyTargetClass = true)
@MapperScan("com.enn.memory.dal.mapper")
public class ApplicationRunner implements CommandLineRunner{
    private static final Logger logger=LoggerFactory.getLogger(ApplicationRunner.class);

    public static void main(String[] args) {
        SpringApplication.run(ApplicationRunner.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("app start");
    }
}
