package com.gestion.events.event.config;

import com.gestion.events.event.batch.ExpiredOffersProcessor;
import com.gestion.events.event.batch.ExpiredOffersReader;
import com.gestion.events.event.batch.ExpiredOffersWriter;
import com.gestion.events.event.model.Offer;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ExpiredOffersReader reader;
    private final ExpiredOffersProcessor processor;
    private final ExpiredOffersWriter writer;
    private final com.gestion.events.event.batch.JobCompletionNotificationListener listener;

    @Bean
    public Job expiredOffersJob() {
        return new JobBuilder("expiredOffersJob", jobRepository)
                .listener(listener)
                .start(deleteExpiredOffersStep())
                .build();
    }

    @Bean
    public Step deleteExpiredOffersStep() {
        return new StepBuilder("deleteExpiredOffersStep", jobRepository)
                .<Offer, Offer>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }
}
