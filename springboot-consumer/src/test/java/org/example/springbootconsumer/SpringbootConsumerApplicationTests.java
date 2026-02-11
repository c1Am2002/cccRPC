package org.example.springbootconsumer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest
class SpringbootConsumerApplicationTests {
    @Resource
    private exampleServiceImpl exampleService;

    @Test
    void contextLoads() {
        exampleService.test();
    }

}
