package com.library.circulation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CirculationApplication {

  public static void main(String[] args) {
    SpringApplication.run(CirculationApplication.class, args);
  }
}
