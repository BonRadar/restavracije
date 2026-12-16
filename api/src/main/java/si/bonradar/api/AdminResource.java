package si.bonradar.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import si.bonradar.restaurants.api.AdminApi;
import si.bonradar.restaurants.model.SyncStatus;
import jakarta.ws.rs.core.HttpHeaders;
import si.bonradar.services.SyncService;

public class AdminResource implements AdminApi {
    
    private final SyncService syncService;
    private final SyncApiMapper mapper;

    @Context
    UriInfo uriInfo;

    @Inject
    public AdminResource(SyncService syncService,SyncApiMapper mapper) {
        this.syncService=syncService;
        this.mapper=mapper;
    }

    @Override
    public Response getSyncStatus() {
        SyncState s=syncService.getStatus();//mora biti syncstate
        //in ne syncstatus ker je ta tip iz services pred pretvorbo 
        return Response.ok(mapper.toDto(s)).build();
    }

    @Override 
    public Response startSync() {
        syncService.start();//ta mora throwat SyncAlreadyRunningExc
        return Response.accepted()
                .location(uriInfo.getBaseUriBuilder().path("admin/sync/status").build())
                .header(HttpHeaders.RETRY_AFTER,5)
                .build();
    }

}
