package si.bonradar.api;

import jakarta.enterprise.context.ApplicationScoped;
import si.bonradar.restaurants.model.Restaurant;
import si.bonradar.restaurants.model.RestaurantDetails;
import si.bonradar.services.model.RestaurantData;
import java.math.BigDecimal;

@ApplicationScoped
public class RestaurantApiMapper {

    public Restaurant toRestaurant(RestaurantData r) {
        return new Restaurant()
                .id(r.id()).name(r.name())
                .address(r.address()).lat(r.lat())
                .lon(r.lon()).openingHours(r.openingHours())
                .price(toDouble(r.price()));
    }

    public RestaurantDetails toDetails(RestaurantData r) {
        return new RestaurantDetails()
                .id(r.id()).name(r.name())
                .address(r.address()).lat(r.lat())
                .lon(r.lon()).city(r.city())
                .openingHours(r.openingHours())
                .price(toDouble(r.price())).phone(r.phone())
                .menu(r.menu()).features(r.features());
    }

    private static Double toDouble(BigDecimal value) {
        return value==null?null:value.doubleValue();
    }
}
