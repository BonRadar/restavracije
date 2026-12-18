package si.bonradar.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.bonradar.persistence.RestaurantRepository;
import si.bonradar.persistence.StudentMealClient;
import si.bonradar.services.exceptions.SyncAlreadyRunningException;
import si.bonradar.services.model.SyncState;

import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SyncServiceTest {

    @Mock StudentMealClient client;
    @Mock RestaurantRepository repo;
    SyncService service;

    @BeforeEach
    public void setUp() {
        service = new SyncService(client, repo);
    }

    //getStatus, tukaj je to prvi uvoz, zato uspesnega 
    //uvoza prej se ni bilo, zato mora biti oboje null

    @Test
    public void getStatus_isIdleInitially() {
        SyncState s = service.getStatus();

        assertEquals(SyncState.State.IDLE, s.state());
        assertNull(s.startedAt());
        assertNull(s.lastSuccessAt());
        assertEquals(0, s.restaurantCount());
    }

    //countdown latch je mehanizem za sinhronizacijo med razlicnimi nitmi
    //start

    @Test
    void start_setsStateToRunningWhileImportIsInProgress() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);
        when(client.fetchAll()).thenAnswer(inv -> { started.countDown(); release.await(); return List.of(); });

        service.start();
        //test pocaka najvec dve sekundi, da se started zmanjsa na 0
        assertTrue(started.await(2, java.util.concurrent.TimeUnit.SECONDS)); // the import thread actually called the client

        assertEquals(SyncState.State.RUNNING, service.getStatus().state());
        assertNotNull(service.getStatus().startedAt());
        release.countDown();
    }

    @Test
    void start_throwsWhenImportAlreadyRunning() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);
        when(client.fetchAll()).thenAnswer(inv -> { started.countDown(); release.await(); return List.of(); });

        service.start();
        assertTrue(started.await(2, java.util.concurrent.TimeUnit.SECONDS));

        assertThrows(SyncAlreadyRunningException.class, () -> service.start());
        release.countDown();
    }

    @Test
    void start_endsFailedWithMessageWhenClientThrows() {
        when(client.fetchAll()).thenThrow(new RuntimeException("napaka"));

        service.start();

        await().atMost(2, java.util.concurrent.TimeUnit.SECONDS)
                .until(() -> service.getStatus().state() == SyncState.State.FAILED);
        SyncState s = service.getStatus();
        assertEquals("napaka", s.errorMessage());
        //ni null tudi ce se uvoz konca z napako
        assertNotNull(s.finishedAt());
        assertNull(s.lastSuccessAt());
    }
}
