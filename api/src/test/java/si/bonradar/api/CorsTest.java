package si.bonradar.api;

import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class CorsTest {
    
    @Test
    public void allowedOriginGetsCorsHeader() {
        given().header("Origin","http://localhost:4200")
                .header("Access-Control-Request-Method","GET")
                .when().options("/v1/restaurants")
                .then().statusCode(200)
                .header("Access-Control-Allow-Origin","http://localhost:4200");
    }
}
