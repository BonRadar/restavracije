package si.bonradar.persistence;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import jakarta.inject.Inject;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.quarkus.logging.Log;

@ApplicationScoped
public class StudentMealClient {

    private final StudentMealApi api;

    @Inject
    public StudentMealClient(@RestClient StudentMealApi api) {
        this.api=api;
    }

    public List<RestaurantEntity> fetchAll() {
        List<RestaurantEntity> result=new ArrayList<>();
        for (RestaurantEntity r: StudentMealParser.parseList(api.list())) {
            try {
                Thread.sleep(200);
                StudentMealParser.addDetails(r, api.details(r.getId()));
                result.add(r);
            } catch (InterruptedException e) {
                //ce se thread interrupta med delom
                //interrupt prenese info tudi visjim nivojem 
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Import interrupted", e);
            } catch (RuntimeException e) {
                //samo opozori da ni delovalo in pojdi naprej 
                Log.warnf("Skipping restaurant %s: %s", r.getId(),e.getMessage());
            }
        }
        if (result.isEmpty()) {throw new IllegalStateException("No restaurants read from Studentmeal");}
        return result;
    }
}
