package si.bonradar.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import si.bonradar.services.RestaurantService;

@QuarkusTest
public class HealthResourceTest {

    @InjectMock
    RestaurantService restaurantService;

    @Test
    public void readinessIsUp() {
        when(restaurantService.count()).thenReturn(1L);
        given().when().get("/q/health/ready")
                .then().statusCode(200)
                .body("status",equalTo("UP"));
    }

    @Test
    public void readinessIsDownWhenCacheEmpty() {
        when(restaurantService.count()).thenReturn(0L);
        given().when().get("/q/health/ready")
            .then().statusCode(503)
            .body("status",equalTo("DOWN"));
    }

    @Test
    public void livenessIsUp() {
        given().when().get("/q/health/live")
            .then().statusCode(200)
            .body("status",equalTo("UP"));
    }

}
