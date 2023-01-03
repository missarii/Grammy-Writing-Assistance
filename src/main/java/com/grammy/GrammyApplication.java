package com.grammy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GrammyApplication {

    public static void main(String[] args) {
        // Required for LanguageTool XML rule parsing on modern JDKs (Java 21+)
        System.setProperty("jdk.xml.totalEntitySizeLimit", "2147483647");
        SpringApplication.run(GrammyApplication.class, args);
    }
}

