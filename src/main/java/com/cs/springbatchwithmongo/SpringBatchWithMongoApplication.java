package com.cs.springbatchwithmongo;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.core.mapping.RangeEncrypted;

@SpringBootApplication
@RequiredArgsConstructor
public class SpringBatchWithMongoApplication implements CommandLineRunner {
    private final JobLauncher jobLauncher;
    private final Job exportJob;
    private final Job importJob;
	public static void main(String[] args) {
		SpringApplication.run(SpringBatchWithMongoApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        // Run export first
        jobLauncher.run(exportJob, new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .toJobParameters());
        // Then run import
//        jobLauncher.run(importJob, new JobParametersBuilder()
//                .addLong("startAt", System.currentTimeMillis())
//                .toJobParameters());
    }
}


