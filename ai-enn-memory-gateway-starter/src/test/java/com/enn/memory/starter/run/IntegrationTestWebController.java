package com.enn.memory.starter.run;

import com.enn.memory.starter.run.TestApplicationRunner;
import com.enn.memory.web.controller.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TestApplicationRunner.class)
public class IntegrationTestWebController {


    @Autowired
    ConfigserviceDemoController configserviceDemoController;







    @Test
    public void testConfig(){
        String loggerLevel = configserviceDemoController.getLoggerLevel();
       // Asserts.notEmpty(loggerLevel, "Test Config");
    }





}