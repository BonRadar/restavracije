package si.bonradar.api;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.stream.Collectors;

import si.bonradar.restaurants.model.Problem;

@Provider
public class ValidationMapper implements ExceptionMapper<ConstraintViolationException> {
    //hibernate validator bo sprozil napake naprimer ker se @Min ne
    //uposteva, zato jo moras ujeti in napisati obljubljen problem

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException e) {
        
        String detail=e.getConstraintViolations().stream()
            .map(v -> {
                String path=v.getPropertyPath().toString();
                return path.substring(path.lastIndexOf('.')+1)+": "+v.getMessage();
            })
            .sorted()
            .collect(Collectors.joining("; "));
            //sorted da je vrstni red napak vedno enak
            //collect zbere vse elemente toka in jih zlepi
            //substring vzame od podanega stevila do konca,
            //torej od prve pike do konca, to pa zato 
            //da se znebimo java metode
            //napaka je vrnjena tako getNearbyRestaurants.lat

        Problem p = new Problem()
               .type("/problems/validation-error")
               .title("Nepravilen zahtevek")
               .status(400)
               .detail(detail)
               .instance(uriInfo.getRequestUri().getPath());

        //ce uporabis samo getPath na uriInfo
        //odreze v1 ker je relativen path 
        return Response.status(p.getStatus())
                .type("application/problem+json")
                .entity(p)
                .build();
    }
}
    