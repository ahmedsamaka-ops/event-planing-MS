package com.gestion.events.event.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Date;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class BatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job expiredOffersJob;

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void runBatchJob() {
        try {
            log.info("Starting Expired Offers Batch Job at {}", new Date());
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("startedAt", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(expiredOffersJob, jobParameters);
            
        } catch (Exception e) {
            log.error("Error starting batch job", e);
        }
    }
}
