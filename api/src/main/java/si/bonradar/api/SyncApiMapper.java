package si.bonradar.api;

import jakarta.enterprise.context.ApplicationScoped;
import si.bonradar.restaurants.model.SyncStatus;
import java.util.Date;
import java.time.Instant;
import si.bonradar.services.SyncState;

@ApplicationScoped
public class SyncApiMapper {
    public SyncStatus toDto(SyncState s) {
        return new SyncStatus() 
            .state(SyncStatus.StateEnum.valueOf(s.state().name()))
            .startedAt((toDate(s.startedAt())))
            .finishedAt(toDate(s.finishedAt()))
            .lastSuccessAt(toDate(s.lastSuccessAt()))
            .restaurantCount(s.restaurantCount())
            .errorMessage(s.errorMessage());
    }

    private Date toDate(Instant ins) {
        return ins==null?null:Date.from(ins);
    }
}
