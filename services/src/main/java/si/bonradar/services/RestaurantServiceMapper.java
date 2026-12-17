package si.bonradar.services;

import jakarta.enterprise.context.ApplicationScoped;
import si.bonradar.services.model.NearbyRestaurant;
import si.bonradar.services.model.RestaurantData;
import si.bonradar.persistence.RestaurantEntity;

@ApplicationScoped
public class RestaurantServiceMapper {

    public RestaurantData toRestaurantData(RestaurantEntity e) {
        return new RestaurantData(e.getId(),e.getName(),e.getAddress(),
            e.getLat(),e.getLon(),e.getCity(),e.getOpeningHours(),
            e.getPrice(),e.getPhone(),e.getMenu(),e.getFeatures(),e.getVersion());
    }

    public NearbyRestaurant toNearbyRestaurant(RestaurantData r,double distanceMeters) {
        return new NearbyRestaurant(r,distanceMeters);
    }
}
