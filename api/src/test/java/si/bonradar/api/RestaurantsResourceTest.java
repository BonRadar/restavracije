package si.bonradar.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import si.bonradar.services.RestaurantService;
import si.bonradar.services.model.NearbyRestaurant;
import si.bonradar.services.model.RestaurantData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;


@QuarkusTest
public class RestaurantsResourceTest {
    
    //ker ta test dejansko zazne quarkus mora quarkus sam injectat
    //mock ne pa ti kot prej v service in persistence
    @InjectMock
    RestaurantService restaurantService;

    @Test
    public void nearbyRestaurantsGive200() {
        var data = new RestaurantData("1", "Test", "Naslov 1", 46.05, 14.50,
                "Ljubljana", null, null, null, null, null, 1L);
        when(restaurantService.findNearby(46.05, 14.50, 1000, 15))
                .thenReturn(List.of(new NearbyRestaurant(data, 120.0)));

        given().queryParam("lat", 46.05).queryParam("lon", 14.50)
                .when().get("/v1/restaurants/nearby")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].id", equalTo("1"))
                .body("[0].name", equalTo("Test"))
                .body("[0].distanceMeters", equalTo(120.0f));

        verify(restaurantService).findNearby(46.05, 14.50, 1000, 15);
    }

    @Test
    public void nearbyWithLatOutOfRange422() {
        given().queryParam("lat", 95).queryParam("lon", 14.50)
            .when().get("/v1/restaurants/nearby")
            .then().statusCode(422)
            .contentType("application/problem+json")
            .body("status", equalTo(422))
            .body("type", equalTo("/problems/validation-error"))
            .body("detail", containsString ("lat"));

        verify(restaurantService, never()).findNearby(any(), any(), any(), any());
    }

    @Test
    public void nearbyWithLatNonNumericValue400() {
        given().queryParam("lat", "abc").queryParam("lon",14.50)
                .when().get("/v1/restaurants/nearby")
                .then().statusCode(400)
                .contentType("application/problem+json")
                .body("status",equalTo(400));
        verify(restaurantService,never()).findNearby(any(), any(), any(),any());
    }

    @Test
    public void nearbyUnexpectedError500() {
        when(restaurantService.findNearby(46.05, 14.50, 1000, 15))
            .thenThrow(new RuntimeException());

        given().queryParam("lat", 46.05).queryParam("lon", 14.50)
            .when().get("/v1/restaurants/nearby")
            .then().statusCode(500)
            .contentType("application/problem+json")
            .body("status", equalTo(500))
            .body("type", equalTo("/problems/unexpected-error"))
            .body("detail", equalTo("Prišlo je do nepričakovane napake"));
    }

    @Test
    public void restaurantWithIdGives200() {
        var data = new RestaurantData("1", "Test", "Naslov 1", 46.05, 14.50,
                "Ljubljana", null, null, null, null, null, 3L);
        when(restaurantService.findById("1"))
                .thenReturn(Optional.of(data));

        given().when().get("/v1/restaurants/1")
                .then().statusCode(200)
                .header("ETag", equalTo("\"3\""))
                .header("Cache-Control", containsString("max-age=60"))
                .body("id", equalTo("1"))
                .body("name", equalTo("Test"))
                .body("city", equalTo("Ljubljana"));

        verify(restaurantService).findById(any());
    }

    @Test
    public void restaurantWithIdNotModified304() {
        var data = new RestaurantData("1", "Test", "Naslov 1", 46.05, 14.50,
            "Ljubljana", null, null, null, null, null, 3L);
        when(restaurantService.findById("1")).thenReturn(Optional.of(data));

        given().header("If-None-Match", "\"3\"")
                .when().get("/v1/restaurants/1")
                .then().statusCode(304)
                .header("Cache-Control", containsString("max-age=60"))
                .body(emptyOrNullString());

        verify(restaurantService).findById(any());
    }

    @Test
    public void restaurantWithIdNotFound404() {
        when(restaurantService.findById("1")).thenReturn(Optional.empty());

        given().when().get("/v1/restaurants/1")
            .then().statusCode(404)
            .contentType("application/problem+json")
            .body("status",equalTo(404))
            .body("type", equalTo("/problems/restaurant-not-found"));
            
        verify(restaurantService).findById(any());
    }

    @Test
    public void restaurantWithIdUnexpectedError500() {
        when(restaurantService.findById("1"))
            .thenThrow(new RuntimeException());

        given().when().get("/v1/restaurants/1")
            .then().statusCode(500)
            .contentType("application/problem+json")
            .body("status", equalTo(500))
            .body("type", equalTo("/problems/unexpected-error"))
            .body("detail", equalTo("Prišlo je do nepričakovane napake"));
        verify(restaurantService).findById(any());
    }
       
    @Test
    public void restaurantsAllGive200() {
        var data1 = new RestaurantData("1", "Test1", "Naslov 1", 46.05, 14.50,
            "Ljubljana", null, null, null, null, null, 3L);
        var data2 = new RestaurantData("2", "Test2", "Naslov 2", 46.06, 14.51,
        "Ljubljana", null, null, null, null, null, 3L);

        when(restaurantService.findAll("Ljubljana",1,15))
                .thenReturn(List.of(data1,data2));

        given().queryParam("city", "Ljubljana")
                .when().get("/v1/restaurants")
                .then().statusCode(200)
                .body("$",hasSize(2))
                .body("[0].id", equalTo("1"))
                .body("[0].name", equalTo("Test1"))
                .body("[0].address", equalTo("Naslov 1"))
                .body("[1].id", equalTo("2"))
                .body("[1].name",equalTo("Test2"))
                .body("[1].address",equalTo("Naslov 2"));

        verify(restaurantService).findAll(any(),any(),any());
    }

    @Test
    public void restaurantsAllWithLimitTooHigh422() {
        given().queryParam("limit", 41)
            .when().get("/v1/restaurants")
            .then().statusCode(422)
            .contentType("application/problem+json")
            .body("status", equalTo(422))
            .body("type", equalTo("/problems/validation-error"))
            .body("detail",containsString("limit"));
        verify(restaurantService,never()).findAll(any(), any(),any());
    }

    @Test
    public void restaurantsAllWithPageZero422() {
        given().queryParam("page", 0)
                .when().get("/v1/restaurants")
                .then().statusCode(422)
                .contentType("application/problem+json")
                .body("status", equalTo(422))
                .body("detail", containsString("page"));

        verify(restaurantService, never()).findAll(any(), any(), any());
    }

    @Test
    public void restaurantsAllWithLimitNonNumericValue400() {
        given().queryParam("limit","abc")
                .when().get("/v1/restaurants")
                .then().statusCode(400)
                .contentType("application/problem+json")
                .body("status",equalTo(400));
        verify(restaurantService,never()).findAll(any(), any(),any());
    }

    @Test
    public void restaurantsAllUnexpectedError500() {
        when(restaurantService.findAll("Ljubljana", 1000, 15))
            .thenThrow(new RuntimeException());

        given().queryParam("limit", 15)
            .queryParam("city","Ljubljana")
            .queryParam("page",1000)
            .when().get("/v1/restaurants")
            .then().statusCode(500)
            .contentType("application/problem+json")
            .body("status", equalTo(500))
            .body("type", equalTo("/problems/unexpected-error"))
            .body("detail", equalTo("Prišlo je do nepričakovane napake"));
    }
}
