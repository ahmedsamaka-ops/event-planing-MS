package com.gestion.events.reservation.batch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.*;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour JobCompletionNotificationListener.
 */
@ExtendWith(MockitoExtension.class)
class JobCompletionNotificationListenerTest {

    @InjectMocks
    private JobCompletionNotificationListener listener;

    private JobExecution jobExecution;
    private JobInstance jobInstance;
    private JobParameters jobParameters;

    @BeforeEach
    void setUp() {
        jobInstance = new JobInstance(1L, "expireReservationsJob");
        jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();
        jobExecution = new JobExecution(jobInstance, jobParameters);
    }

    @Test
    @DisplayName("beforeJob ne lève pas d'exception")
    void beforeJob_DoesNotThrowException() {
        assertDoesNotThrow(() -> listener.beforeJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob avec statut COMPLETED ne lève pas d'exception")
    void afterJob_CompletedStatus_DoesNotThrowException() {
        jobExecution.setStatus(BatchStatus.COMPLETED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob avec statut FAILED ne lève pas d'exception")
    void afterJob_FailedStatus_DoesNotThrowException() {
        jobExecution.setStatus(BatchStatus.FAILED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());
        jobExecution.addFailureException(new RuntimeException("Test error"));

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob avec statut STOPPED ne lève pas d'exception")
    void afterJob_StoppedStatus_DoesNotThrowException() {
        jobExecution.setStatus(BatchStatus.STOPPED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob avec statut STARTED ne lève pas d'exception")
    void afterJob_StartedStatus_DoesNotThrowException() {
        jobExecution.setStatus(BatchStatus.STARTED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob gère les temps null")
    void afterJob_HandlesNullTimes() {
        jobExecution.setStatus(BatchStatus.COMPLETED);
        // Pas de setStartTime ni setEndTime

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob traite les StepExecutions")
    void afterJob_ProcessesStepExecutions() {
        jobExecution.setStatus(BatchStatus.COMPLETED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());

        // Créer un StepExecution
        StepExecution stepExecution = new StepExecution("expireReservationsStep", jobExecution);
        stepExecution.setReadCount(10);
        stepExecution.setFilterCount(2);
        stepExecution.setWriteCount(8);
        stepExecution.setSkipCount(0);
        stepExecution.setRollbackCount(0);
        jobExecution.addStepExecutions(Collections.singletonList(stepExecution));

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }

    @Test
    @DisplayName("afterJob avec plusieurs exceptions")
    void afterJob_HandlesMultipleExceptions() {
        jobExecution.setStatus(BatchStatus.FAILED);
        jobExecution.setStartTime(LocalDateTime.now().minusMinutes(5));
        jobExecution.setEndTime(LocalDateTime.now());
        jobExecution.addFailureException(new RuntimeException("Error 1"));
        jobExecution.addFailureException(new IllegalStateException("Error 2"));

        assertDoesNotThrow(() -> listener.afterJob(jobExecution));
    }
}
