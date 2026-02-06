package com.gestion.events.reservation.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Listener pour les notifications de fin de job batch.
 */
@Component
@Slf4j
public class JobCompletionNotificationListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("🚀 Démarrage du job: {} - Paramètres: {}", 
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        String status = jobExecution.getStatus().toString();
        long duration = jobExecution.getEndTime() != null && jobExecution.getStartTime() != null
                ? java.time.Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime()).toMillis()
                : 0;

        switch (jobExecution.getStatus()) {
            case COMPLETED:
                log.info("✅ Job {} terminé avec succès en {}ms", jobName, duration);
                break;
            case FAILED:
                log.error("❌ Job {} échoué après {}ms. Exceptions: {}", 
                        jobName, 
                        duration,
                        jobExecution.getAllFailureExceptions());
                break;
            case STOPPED:
                log.warn("⏹️ Job {} arrêté après {}ms", jobName, duration);
                break;
            default:
                log.info("ℹ️ Job {} terminé avec statut {} en {}ms", jobName, status, duration);
        }
        
        // Log des statistiques d'exécution
        jobExecution.getStepExecutions().forEach(stepExecution -> {
            log.info("📊 Step [{}]: Lus={}, Traités={}, Écrits={}, Ignorés={}, Erreurs={}", 
                    stepExecution.getStepName(),
                    stepExecution.getReadCount(),
                    stepExecution.getFilterCount(),
                    stepExecution.getWriteCount(),
                    stepExecution.getSkipCount(),
                    stepExecution.getRollbackCount());
        });
    }
}
