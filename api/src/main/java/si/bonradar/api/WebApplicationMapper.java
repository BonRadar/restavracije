package si.bonradar.api;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import si.bonradar.restaurants.model.Problem;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.NotFoundException;

@Provider
public class WebApplicationMapper implements ExceptionMapper<WebApplicationException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException e) {
        Response original=e.getResponse();
        int status=original.getStatus();
        String detail=e.getMessage();

        if (e instanceof NotFoundException && e.getCause()!=null) {
            status=400;
            detail="Neveljavna vrednost parametra";
        }

        Problem p=new Problem()
            .type("/problems/http-"+original.getStatus())
            .title(original.getStatusInfo().getReasonPhrase())
            .status(status)
            .detail(detail)
            .instance(uriInfo.getRequestUri().getPath());

        return Response.fromResponse(original)
            .status(status)
            .type("application/problem+json")
            .entity(p)
            .build();
    }   

}
