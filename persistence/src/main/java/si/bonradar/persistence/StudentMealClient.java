package si.bonradar.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class StudentMealClient {

    public List<RestaurantEntity> fetchAll() {
        return List.of();   
    }
}
