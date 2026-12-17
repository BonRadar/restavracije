package si.bonradar.api;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Response;

import si.bonradar.restaurants.model.Problem;
import si.bonradar.services.exceptions.SyncAlreadyRunningException;

@Provider
public class SyncAlreadyRunningMapper implements ExceptionMapper<SyncAlreadyRunningException> {
    
    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(SyncAlreadyRunningException e) {
        Problem p= new Problem()
            .type("/problems/sync-already-running")
            .title("Uvoz že teče")
            .status(409)
            .detail(e.getMessage())
            .instance(uriInfo.getRequestUri().getPath());

        return Response.status(p.getStatus())
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}
