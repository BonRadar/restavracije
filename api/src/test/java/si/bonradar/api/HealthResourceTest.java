package si.bonradar.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class HealthResourceTest {
    
    @Test
    public void livenessIsUp() {
        given().when().get("/q/health/live")
            .then().statusCode(200)
            .body("status",equalTo("UP"));
    }

    @Test
    public void readinessIsUp() {
        given().when().get("/q/health/ready")
            .then().statusCode(200)
            .body("status",equalTo("UP"));
    }
}
