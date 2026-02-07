package com.gestion.events.event.batch;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.ZoneOffset;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class JobCompletionNotificationListener implements JobExecutionListener {

    private final Counter batchJobSuccessCounter;
    private final Counter batchJobFailureCounter;
    private final Timer batchJobDurationTimer;

    public JobCompletionNotificationListener(MeterRegistry registry) {
        this.batchJobSuccessCounter = Counter.builder("batch.job.success")
                .description("Number of successful batch job executions")
                .register(registry);

        this.batchJobFailureCounter = Counter.builder("batch.job.failure")
                .description("Number of failed batch job executions")
                .register(registry);

        this.batchJobDurationTimer = Timer.builder("batch.job.duration")
                .description("Duration of batch job execution")
                .register(registry);
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job {} started at {}", jobExecution.getJobInstance().getJobName(), jobExecution.getStartTime());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            log.info("Job {} finished SUCCESSFULLY at {}", jobExecution.getJobInstance().getJobName(),
                    jobExecution.getEndTime());
            batchJobSuccessCounter.increment();
        } else {
            log.error("Job {} FAILED with status {} at {}", jobExecution.getJobInstance().getJobName(),
                    jobExecution.getStatus(), jobExecution.getEndTime());
            jobExecution.getAllFailureExceptions().forEach(e -> log.error("Job failure exception", e));
            batchJobFailureCounter.increment();
        }

        // Record job duration
        if (jobExecution.getStartTime() != null && jobExecution.getEndTime() != null) {
            Duration duration = Duration.between(
                    jobExecution.getStartTime().toInstant(ZoneOffset.UTC),
                    jobExecution.getEndTime().toInstant(ZoneOffset.UTC));
            batchJobDurationTimer.record(duration.toMillis(), TimeUnit.MILLISECONDS);
            log.info("Job {} duration: {} ms", jobExecution.getJobInstance().getJobName(), duration.toMillis());
        }
    }
}
