package si.bonradar.services;

import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import si.bonradar.services.exceptions.SyncAlreadyRunningException;

@ApplicationScoped
public class SyncScheduler {
    private final SyncService syncService;

    @ConfigProperty(name = "bonradar.sync.scheduled.enabled")
    boolean enabled;

    @Inject
    public SyncScheduler(SyncService syncService) {
        this.syncService=syncService;
    }

    @Scheduled(every = "{bonradar.sync.interval}")
    public void scheduledSync() {
        if (!enabled) {return;}
        try {
            syncService.start();
        } catch (SyncAlreadyRunningException e) {
            Log.info("Uvoz že teče, preskočeno");
        }
    }
}
