package si.bonradar.services;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class RestaurantService {

    public List<RestaurantData> findAll(String city, Integer page, Integer limit) {
        return List.of();
    }

    public List<NearbyRestaurant> findNearby(Double lat, Double lon, Integer radius, Integer limit) {
        return List.of();
    }

    public Optional<RestaurantData> findById(String id) {
        return Optional.empty();
    }
}
