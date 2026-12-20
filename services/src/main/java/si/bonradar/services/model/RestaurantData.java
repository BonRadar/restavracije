package si.bonradar.services.model;

import java.math.BigDecimal;
import java.util.List;

public record RestaurantData(String id, String name, String address, Double lat, Double lon,
        String city, String openingHours, BigDecimal price, String phone,
        List<String> menu, List<String> features, long version) {
}
