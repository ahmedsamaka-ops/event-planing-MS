package com.gestion.events.event.batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JobCompletionNotificationListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job {} started at {}", jobExecution.getJobInstance().getJobName(), jobExecution.getStartTime());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            log.info("Job {} finished SUCCESSFULLY at {}", jobExecution.getJobInstance().getJobName(), jobExecution.getEndTime());
        } else {
            log.error("Job {} FAILED with status {} at {}", jobExecution.getJobInstance().getJobName(), jobExecution.getStatus(), jobExecution.getEndTime());
            jobExecution.getAllFailureExceptions().forEach(e -> log.error("Job failure exception", e));
        }
    }
}
