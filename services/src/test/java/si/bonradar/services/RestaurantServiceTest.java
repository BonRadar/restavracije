package si.bonradar.services;


import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.Optional;

import si.bonradar.persistence.RestaurantEntity;
import si.bonradar.persistence.RestaurantRepository;
import si.bonradar.services.model.NearbyRestaurant;
import si.bonradar.services.model.RestaurantData;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RestaurantServiceTest {
 
    @Mock private RestaurantRepository repo;
    private RestaurantService service;

    //pred vsakem ustvarimo pripravljen objekt
    @BeforeEach
    public void setUp() {
        service=new RestaurantService(new RestaurantServiceMapper(), repo);
    }

    //ustvari lazno entiteto
    private RestaurantEntity entity(String id,Double lat,Double lon) {
        RestaurantEntity e=mock(RestaurantEntity.class);
        lenient().when(e.getId()).thenReturn(id);
        lenient().when(e.getLat()).thenReturn(lat);
        lenient().when(e.getLon()).thenReturn(lon);
        return e;
    }

    @Test
    public void findById_returnsRestaurantWhenExists() {
        var e = entity("1",46.05,14.50);
        when(repo.findByIdOptional("1")).thenReturn(Optional.of(e));

        Optional<RestaurantData> result=service.findById("1");
        assertTrue(result.isPresent());
        assertEquals("1",result.get().id());
    }

    @Test
    public void findById_returnsEmptyWhenMissing() {
        when(repo.findByIdOptional("42")).thenReturn(Optional.empty());
        assertTrue(service.findById("42").isEmpty());
    }

    @Test
    public void  findAll_passesParametersToRepoAndMapsResult() {
        var e = entity("1",46.05,14.50);
        when(repo.findAll("Ljubljana",0,10)).thenReturn(List.of(e));

        List<RestaurantData> result=service.findAll("Ljubljana",0,10);
        assertEquals(1,result.size());
        //s tem dejansko preverimo ali je service dejansko poklical 
        //repo, mockito si ob testu zapomni vse klice na mock
        verify(repo).findAll("Ljubljana",0,10);
    }

    @Test
    public void findNearby_includesOnlyRestaurantsWithinRadius() {
        var near=entity("near", 46.0510, 14.5060);   // ~ 100 m od središča
        var far=entity("far",  46.5547, 15.6459);   // Maribor
        when(repo.listAll()).thenReturn(List.of(near, far));

        List<NearbyRestaurant> result = service.findNearby(46.0511, 14.5051, 1000, 10);

        assertEquals(1, result.size());
        assertEquals("near", result.get(0).restaurant().id());
    }

    @Test
    public void findNearby_skipsRestaurantsWithoutCoordinates() {
        var noCoords = entity("x", null, null);
        var ok = entity("ok", 46.0511, 14.5051);
        when(repo.listAll()).thenReturn(List.of(noCoords, ok));

        List<NearbyRestaurant> result = service.findNearby(46.0511, 14.5051, 1000, 10);

        assertEquals(1, result.size());
        assertEquals("ok", result.get(0).restaurant().id());
    }

    @Test
    public void findNearby_sortsByDistanceAscending() {
        var a = entity("a", 46.0600, 14.5051);  // dlje
        var b = entity("b", 46.0515, 14.5051);  // bliže
        when(repo.listAll()).thenReturn(List.of(a, b));

        List<NearbyRestaurant> result = service.findNearby(46.0511, 14.5051, 5000, 10);

        assertEquals(List.of("b", "a"),
                result.stream().map(n -> n.restaurant().id()).toList());
    }

    @Test
    public void findNearby_respectsLimit() {
        var e1 = entity("1", 46.0511, 14.5051);
        var e2 = entity("2", 46.0512, 14.5051);
        var e3 = entity("3", 46.0513, 14.5051);
        when(repo.listAll()).thenReturn(List.of(e1, e2, e3));

        assertEquals(2, service.findNearby(46.0511, 14.5051, 5000, 2).size());
    }

    @Test
    public void findNearby_computesApproximateDistance() {
        // Ljubljana → Maribor je približno 103,6 km zračne črte
        var mb = entity("mb", 46.5547, 15.6459);
        when(repo.listAll()).thenReturn(List.of(mb));

        List<NearbyRestaurant> result = service.findNearby(46.0569, 14.5058, 200_000, 10);

        assertEquals(103_600, result.get(0).distanceMeters(), 500);
    }

    @Test
    public void findNearby_returnsEmptyWhenNoRestaurants() {
        when(repo.listAll()).thenReturn(List.of());

        assertTrue(service.findNearby(46.0, 14.5, 1000, 10).isEmpty());
    }

}
