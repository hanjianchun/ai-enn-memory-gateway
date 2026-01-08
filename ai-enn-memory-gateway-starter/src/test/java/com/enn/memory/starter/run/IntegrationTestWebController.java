package com.enn.memory.starter.run;

import com.enn.memory.starter.run.TestApplicationRunner;
import com.enn.memory.web.controller.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit4.SpringRunner;
import top.rdfa.framework.biz.ro.RdfaResult;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RunWith(SpringRunner.class)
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