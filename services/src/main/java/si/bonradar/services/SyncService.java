package si.bonradar.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.bonradar.services.exceptions.SyncAlreadyRunningException;
import si.bonradar.services.model.SyncState;
import io.quarkus.narayana.jta.QuarkusTransaction;
import si.bonradar.persistence.*;
import io.quarkus.logging.Log;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class SyncService {


    private final StudentMealClient client;
    private final RestaurantRepository repo;

    private volatile SyncState state=
            new SyncState(SyncState.State.IDLE,null,null,null,0,null);

    @Inject
    public SyncService(StudentMealClient client,RestaurantRepository repo) {
        this.client=client;
        this.repo=repo;
    }

    public SyncState getStatus() {
        return state;
    }

    public synchronized void start() {
        if (state.state()==SyncState.State.RUNNING) {throw new SyncAlreadyRunningException();}
        state=new SyncState(SyncState.State.RUNNING,Instant.now(),null,
                state.lastSuccessAt(),state.restaurantCount(),null);
        Thread.startVirtualThread(this::runImport); 
    }

    private void runImport() {
        Instant started=state.startedAt();
        try {
            List<RestaurantEntity> data=client.fetchAll();  

            int count=QuarkusTransaction.requiringNew()     
                    .call(() -> repo.upsertAll(data));

            Instant now = Instant.now();               
            state = new SyncState(SyncState.State.IDLE, started, now, now, count, null);
        } catch (Exception e) {                 
            Log.error("Import failed",e);
            state = new SyncState(SyncState.State.FAILED, started, Instant.now(),
                    state.lastSuccessAt(), state.restaurantCount(), e.getMessage());
        }
    }
}