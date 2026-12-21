package si.bonradar.persistence;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;


//to je microprofile rest client, quarkus rest client
//pa je quarkusova implementacija tega
@RegisterRestClient(configKey="studentmeal")
@Path("/sl/restaurant")
@Produces(MediaType.TEXT_HTML)
public interface StudentMealApi {

    @GET
    String list();

    @GET
    @Path("/Details/{id}")
    String details(@PathParam("id") String id);
} 