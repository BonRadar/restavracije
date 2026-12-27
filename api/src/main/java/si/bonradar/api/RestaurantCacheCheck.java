package si.bonradar.api;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.bonradar.services.RestaurantService;

@Readiness
@ApplicationScoped
public class RestaurantCacheCheck implements HealthCheck {
    
    private RestaurantService restaurantService;

    @Inject
    public RestaurantCacheCheck(RestaurantService restaurantService) {
        this.restaurantService=restaurantService;
    }

    @Override
    public HealthCheckResponse call() {
        long count=restaurantService.count();
        return HealthCheckResponse.named("restaurant-cache")
            .status(count>0)
            .withData("stevilo", count)
            .build();
    }
}
