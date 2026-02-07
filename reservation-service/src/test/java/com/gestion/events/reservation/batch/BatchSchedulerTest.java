package com.gestion.events.reservation.batch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour BatchScheduler.
 */
@ExtendWith(MockitoExtension.class)
class BatchSchedulerTest {

    @Mock
    private JobLauncher jobLauncher;

    @Mock
    private Job expireReservationsJob;

    @Mock
    private ExpiredReservationsReader reader;

    @InjectMocks
    private BatchScheduler batchScheduler;

    @BeforeEach
    void setUp() {
        // Configuration par défaut
    }

    @Test
    @DisplayName("Lance le job d'expiration avec succès")
    void runExpireReservationsJob_LaunchesJobSuccessfully() throws Exception {
        JobExecution mockExecution = mock(JobExecution.class);
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenReturn(mockExecution);

        batchScheduler.runExpireReservationsJob();

        verify(reader).reset();
        verify(jobLauncher).run(eq(expireReservationsJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("Reset le reader avant chaque exécution")
    void runExpireReservationsJob_ResetsReaderFirst() throws Exception {
        JobExecution mockExecution = mock(JobExecution.class);
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenReturn(mockExecution);

        batchScheduler.runExpireReservationsJob();

        // Vérifier l'ordre: reset avant run
        var inOrder = inOrder(reader, jobLauncher);
        inOrder.verify(reader).reset();
        inOrder.verify(jobLauncher).run(any(), any());
    }

    @Test
    @DisplayName("Utilise un timestamp unique pour chaque exécution")
    void runExpireReservationsJob_UsesUniqueTimestamp() throws Exception {
        JobExecution mockExecution = mock(JobExecution.class);
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenReturn(mockExecution);

        ArgumentCaptor<JobParameters> paramsCaptor = ArgumentCaptor.forClass(JobParameters.class);

        batchScheduler.runExpireReservationsJob();

        verify(jobLauncher).run(any(), paramsCaptor.capture());

        JobParameters params = paramsCaptor.getValue();
        assertNotNull(params.getLong("timestamp"));
        assertTrue(params.getLong("timestamp") > 0);
    }

    @Test
    @DisplayName("Gère les erreurs du JobLauncher sans propager l'exception")
    void runExpireReservationsJob_HandlesJobLauncherErrors() throws Exception {
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenThrow(new RuntimeException("Job launch failed"));

        // Ne devrait pas lever d'exception
        assertDoesNotThrow(() -> batchScheduler.runExpireReservationsJob());
    }

    @Test
    @DisplayName("L'exécution planifiée appelle runExpireReservationsJob")
    void scheduleExpireReservationsJob_CallsRunMethod() throws Exception {
        JobExecution mockExecution = mock(JobExecution.class);
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenReturn(mockExecution);

        batchScheduler.scheduleExpireReservationsJob();

        verify(jobLauncher).run(eq(expireReservationsJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("Plusieurs exécutions utilisent des timestamps différents")
    void runExpireReservationsJob_MultipleExecutionsHaveDifferentTimestamps() throws Exception {
        JobExecution mockExecution = mock(JobExecution.class);
        when(jobLauncher.run(any(Job.class), any(JobParameters.class)))
                .thenReturn(mockExecution);

        ArgumentCaptor<JobParameters> paramsCaptor = ArgumentCaptor.forClass(JobParameters.class);

        // Première exécution
        batchScheduler.runExpireReservationsJob();
        
        // Petite pause pour assurer un timestamp différent
        Thread.sleep(10);
        
        // Deuxième exécution
        batchScheduler.runExpireReservationsJob();

        verify(jobLauncher, times(2)).run(any(), paramsCaptor.capture());

        var allParams = paramsCaptor.getAllValues();
        assertNotEquals(
                allParams.get(0).getLong("timestamp"),
                allParams.get(1).getLong("timestamp"));
    }
}
