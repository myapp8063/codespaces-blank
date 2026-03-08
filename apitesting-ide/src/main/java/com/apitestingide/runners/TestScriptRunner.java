package com.apitestingide.runners;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestScriptRunner {

    private static final Logger logger = LoggerFactory.getLogger(TestScriptRunner.class);

    public void execute(String script, Response response) {
        if (script == null || script.trim().isEmpty()) {
            return;
        }

        try {
            Binding binding = new Binding();
            binding.setVariable("response", response);
            // You can add more variables to the binding, like `pm` for Postman-like assertions.
            
            GroovyShell shell = new GroovyShell(binding);
            shell.evaluate(script);
            
            logger.info("Test script executed successfully.");

        } catch (Exception e) {
            logger.error("Error executing test script", e);
        }
    }
}