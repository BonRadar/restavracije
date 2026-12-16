package si.bonradar.services;

public class SyncAlreadyRunningException extends RuntimeException {
    public SyncAlreadyRunningException() {
        super("Uvoz že teče");
    }
}
