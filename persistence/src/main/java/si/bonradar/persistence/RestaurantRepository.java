package si.bonradar.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;


@ApplicationScoped
public class RestaurantRepository {

    public List<RestaurantEntity> findAll(String city, Integer page, Integer limit) {
        return List.of();
    }

    public List<RestaurantEntity> findAll() {
        return List.of();
    }

    public Optional<RestaurantEntity> findById(String id) {
        return Optional.empty();
    }

    public int upsertAll(List<RestaurantEntity> restaurants) {
        return restaurants.size();
    }
}
