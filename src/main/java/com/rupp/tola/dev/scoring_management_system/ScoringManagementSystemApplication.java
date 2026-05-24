package com.rupp.tola.dev.scoring_management_system;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@Slf4j
@SpringBootApplication(scanBasePackages = "com.rupp.tola.dev.scoring_management_system")
public class ScoringManagementSystemApplication {
	public static void main(String[] args) {
		SpringApplication.run(ScoringManagementSystemApplication.class, args);
	}
}
