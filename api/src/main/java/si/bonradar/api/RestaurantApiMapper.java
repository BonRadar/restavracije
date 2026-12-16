package si.bonradar.api;

import jakarta.enterprise.context.ApplicationScoped;
import si.bonradar.restaurants.model.Restaurant;
import si.bonradar.restaurants.model.RestaurantDetails;

@ApplicationScoped
public class RestaurantApiMapper {
    //pri recordu ima metoda za get enako ime kot polje 
    //zato r.id()
    public Restaurant toRestaurant(RestaurantData r) {
        return new Restaurant()
                .id(r.id()).name(r.name())
                .address(r.address()).lat(r.lat())
                .lon(r.lon()).openingHours(r.openingHours())
                .price(r.price());
    }

    public RestaurantDetails toDetails(RestaurantData r) {
        return new RestaurantDetails()
                .id(r.id()).name(r.name())
                .address(r.address()).lat(r.lat())
                .lon(r.lon()).city(r.city())
                .openingHours(r.openingHours())
                .price(r.price()).phone(r.phone())
                .menu(r.menu()).features(r.features());
    }

    //ti dve metodi pretvarjata iz domenskega podatkovnega tipa
    //v DTO, enako kot pocne syncapimapper s funkcijo toDto
}
