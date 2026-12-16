package si.bonradar.services;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SyncService {

    public SyncState getStatus() {
        return new SyncState(SyncState.State.IDLE, null, null, null, 0, null);
    }

    public void start() {
    }
}