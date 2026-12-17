package si.bonradar.api;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.bonradar.restaurants.model.Problem;
import si.bonradar.services.exceptions.RestaurantNotFoundException;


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
            .detail(e.getMessage())
            .instance(uriInfo.getRequestUri().getPath());


        return Response.status(p.getStatus())
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}
