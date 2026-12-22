package si.bonradar.api;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.Test;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import si.bonradar.services.SyncService;
import si.bonradar.services.exceptions.SyncAlreadyRunningException;
import si.bonradar.services.model.SyncState;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;

@QuarkusTest
public class AdminResourceTest {
    
    @InjectMock
    SyncService syncService;

    @Test
    public void syncStartGives202() {
        given().when().post("/v1/admin/sync")
            .then().statusCode(202)
            .header("Location",containsString("/admin/sync/status"))
            .header("Retry-After",equalTo("5"))
            .body(emptyOrNullString());

        verify(syncService).start();
    }

    @Test
    public void syncStartWhenAlreadyRunningGives409() {
        doThrow(new SyncAlreadyRunningException()).when(syncService).start();
        given().when().post("/v1/admin/sync")
            .then().statusCode(409)
            .contentType("application/problem+json")
            .body("status",equalTo(409))
            .body("type",equalTo("/problems/sync-already-running"));
    }

    @Test
    public void syncStartUnexpectedErrorGives500() {
        //ne mores uporabit tega ker start vrne void
        doThrow(new RuntimeException()).when(syncService).start();

        given().when().post("/v1/admin/sync")
            .then().statusCode(500)
            .contentType("application/problem+json")
            .body("status", equalTo(500))
            .body("type", equalTo("/problems/unexpected-error"))
            .body("detail", equalTo("Prišlo je do nepričakovane napake"));
    }

    @Test
    public void syncStatusGives200() {
        when(syncService.getStatus()).thenReturn(
            new SyncState(SyncState.State.IDLE, null, null, null, 0, null));

        given().when().get("/v1/admin/sync/status")
                .then().statusCode(200)
                .body("state", equalTo("IDLE"))
                .body("restaurantCount", equalTo(0));

        verify(syncService).getStatus();
    }

    @Test
    public void syncStatusUnexpectedErrorGives500() {
        when(syncService.getStatus()).thenThrow(new RuntimeException());

        given().when().get("/v1/admin/sync/status")
                .then().statusCode(500)
                .contentType("application/problem+json")
                .body("status", equalTo(500))
                .body("type", equalTo("/problems/unexpected-error"))
                .body("detail", equalTo("Prišlo je do nepričakovane napake"));
    }
}
