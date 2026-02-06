package com.gestion.events.reservation.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler pour l'exécution périodique du job d'expiration des réservations.
 * Configuré pour s'exécuter toutes les heures.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job expireReservationsJob;
    private final ExpiredReservationsReader reader;

    /**
     * Exécute le job d'expiration des réservations toutes les heures.
     * Expression cron: "0 0 * * * *" = au début de chaque heure
     */
    @Scheduled(cron = "0 0 * * * *")
    public void scheduleExpireReservationsJob() {
        log.info("⏰ Démarrage planifié du job d'expiration des réservations");
        runExpireReservationsJob();
    }

    /**
     * Méthode pour lancer manuellement le job (utile pour les tests ou l'admin).
     */
    public void runExpireReservationsJob() {
        try {
            // Reset le reader pour une nouvelle exécution
            reader.reset();
            
            JobParameters params = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();

            log.info("🚀 Lancement du job expireReservationsJob avec timestamp: {}", 
                    System.currentTimeMillis());
            
            jobLauncher.run(expireReservationsJob, params);
            
        } catch (Exception ex) {
            log.error("❌ Erreur lors du lancement du job d'expiration: {}", ex.getMessage(), ex);
        }
    }
}
