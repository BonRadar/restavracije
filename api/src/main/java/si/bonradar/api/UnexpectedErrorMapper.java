package si.bonradar.api;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import io.quarkus.logging.Log;

import si.bonradar.restaurants.model.Problem;

@Provider
public class UnexpectedErrorMapper implements ExceptionMapper<Exception> {
    
    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Exception e) {
        Problem p= new Problem()
            .type("/problems/unexpected-error")
            .title("Nepričakovana napaka")
            .status(500)
            .detail("Prišlo je do nepričakovane napake")
            .instance(uriInfo.getRequestUri().getPath());

        Log.error("Unexpected error",e);
        return Response.status(p.getStatus())
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}
