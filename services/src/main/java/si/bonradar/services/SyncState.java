package si.bonradar.services;

import java.time.Instant;

public record SyncState(State state, Instant startedAt, Instant finishedAt,
        Instant lastSuccessAt, Integer restaurantCount, String errorMessage) {

    public enum State { IDLE, RUNNING, FAILED }
}