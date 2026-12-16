package si.bonradar.api;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.bonradar.restaurants.model.Problem;
import si.bonradar.services.RestaurantNotFoundException;


@Provider
public class RestaurantNotFoundMapper implements ExceptionMapper<RestaurantNotFoundException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(RestaurantNotFoundException e) {
        Problem p= new Problem()
            .type("/problems/restaurant-not-found")
            .title("Restavracija ne obstaja")
            .status(404)
            .detail(e.getMessage())// getMessage dedujes od runtimeexceptiona 
            .instance(uriInfo.getRequestUri().getPath());


            //problem je telo odgovora response pa celoten http odgovor
            /*HTTP/1.1 404 Not Found                        ← Response.status(...)
            Content-Type: application/problem+json        ← Response ... .type(...)
                
            {                                             ← .entity(p)
              "type": "/problems/restaurant-not-found",   ← Problem.type(...)
              "title": "Restavracija ne obstaja",
              "status": 404,                              ← Problem.status(...)
              "detail": "Restavracija z id 42 ne obstaja.",
              "instance": "/restaurants/42"
            }*/
        return Response.status(p.getStatus())
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}
