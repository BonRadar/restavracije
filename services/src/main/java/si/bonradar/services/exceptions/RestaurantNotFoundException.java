package si.bonradar.services.exceptions;

public class RestaurantNotFoundException extends RuntimeException {
    public RestaurantNotFoundException(String id) {
        super("Restavracija z id "+id+" ne obstaja.");
    }
}
