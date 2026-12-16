package si.bonradar.api;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import si.bonradar.restaurants.model.Problem;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ExceptionMapper;

@Provider
public class WebApplicationMapper implements ExceptionMapper<WebApplicationException> {
    //ta pohandla napake za katere je kriv odjemalec in za njih ne vrne 500
    //kar je dobro ker napaka odjemalca je 4xx
    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException e) {
        Response original=e.getResponse();

        Problem p=new Problem()
            .type("/problems/http-"+original.getStatus())
            .title(original.getStatusInfo().getReasonPhrase())
            .status(original.getStatus())
            .detail(e.getMessage())
            .instance(uriInfo.getRequestUri().getPath());

        //from response ohrani glave izvirnega odgovora
        return Response.fromResponse(original)
            .type("application/problem+json")
            .entity(p)
            .build();
    }   

}
