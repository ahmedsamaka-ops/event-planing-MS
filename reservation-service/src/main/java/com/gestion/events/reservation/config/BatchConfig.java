package com.gestion.events.reservation.config;

import com.gestion.events.reservation.batch.*;
import com.gestion.events.reservation.entity.Reservation;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configuration Spring Batch pour le traitement des réservations expirées.
 */
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ExpiredReservationsReader expiredReservationsReader;
    private final ExpiredReservationsProcessor expiredReservationsProcessor;
    private final ExpiredReservationsWriter expiredReservationsWriter;
    private final JobCompletionNotificationListener jobCompletionListener;

    /**
     * Définit le job d'expiration des réservations.
     */
    @Bean
    public Job expireReservationsJob() {
        return new JobBuilder("expireReservationsJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(jobCompletionListener)
                .flow(expireReservationsStep())
                .end()
                .build();
    }

    /**
     * Définit le step pour traiter les réservations expirées.
     */
    @Bean
    public Step expireReservationsStep() {
        return new StepBuilder("expireReservationsStep", jobRepository)
                .<Reservation, Reservation>chunk(10, transactionManager)
                .reader(expiredReservationsReader)
                .processor(expiredReservationsProcessor)
                .writer(expiredReservationsWriter)
                .faultTolerant()
                .skipLimit(5)
                .skip(Exception.class)
                .retryLimit(3)
                .retry(Exception.class)
                .build();
    }
}
