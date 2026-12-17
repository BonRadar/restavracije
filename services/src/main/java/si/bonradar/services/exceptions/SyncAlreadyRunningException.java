package si.bonradar.services.exceptions;

public class SyncAlreadyRunningException extends RuntimeException {
    public SyncAlreadyRunningException() {
        super("Uvoz že teče");
    }
}
