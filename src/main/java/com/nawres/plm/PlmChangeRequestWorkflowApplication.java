package com.nawres.plm;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(
        title = "PLM Change Request Workflow",
        version = "0.1.0",
        description = "A small change request service inspired by ENOVIA engineering change requests."))
@SpringBootApplication
public class PlmChangeRequestWorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlmChangeRequestWorkflowApplication.class, args);
    }
}
