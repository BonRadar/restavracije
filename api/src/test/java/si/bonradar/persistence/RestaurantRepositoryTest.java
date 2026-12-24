package si.bonradar.persistence;

import jakarta.inject.Inject;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;


@QuarkusTest
public class RestaurantRepositoryTest {

    @Inject
    RestaurantRepository repo;

    private RestaurantEntity restaurant(String id,String city) {
        RestaurantEntity r=new RestaurantEntity();
        r.setId(id);
        r.setName("Name " + id);
        r.setAddress("Cesta 1");
        r.setLat(46.05);
        r.setLon(14.50);
        r.setCity(city);
        return r;
    }

    //tole zapise v bazo in pobrise predpomnilnik seje
    //da naslednji find res prebere iz baze
    private void flushAndClear() {
        repo.flush();
        repo.getEntityManager().clear();
    }

    @Test
    @TestTransaction
    public void upsertInsertsNewRestaurant() {
        RestaurantEntity r=restaurant("id1","Prevalje");
        r.setPrice(new BigDecimal("4.50"));
        r.setMenu(List.of("juha", "zrezek"));
        r.setFeatures(List.of("wifi"));
        assertEquals(1,repo.upsertAll(List.of(r)));
        flushAndClear();
        RestaurantEntity tmp=repo.findById("id1");
        assertEquals("Name id1",tmp.getName());
        assertEquals(0, new BigDecimal("4.50").compareTo(tmp.getPrice()));
        assertEquals(List.of("juha", "zrezek"), tmp.getMenu());
        assertEquals(List.of("wifi"), tmp.getFeatures());
    }

    @Test
    @TestTransaction
    public void upsertUpdatesAlreadyExistingRestaurant() {
        RestaurantEntity original=restaurant("id2","Ravne");
        original.setPrice(new BigDecimal("4.50"));
        original.setMenu(List.of("juha", "zrezek"));
        original.setFeatures(List.of("wifi"));
        repo.upsertAll(List.of(original));
        flushAndClear();
        RestaurantEntity changed=restaurant("id2", "Ravne");
        changed.setName("Novo ime");
        changed.setMenu(List.of("nova jed 1","nova jed 2"));
        repo.upsertAll(List.of(changed));
        flushAndClear();
        RestaurantEntity tmp=repo.findById("id2");
        assertEquals("Novo ime", tmp.getName());
        assertEquals(List.of("nova jed 1","nova jed 2"), tmp.getMenu());
    }

    @Test
    @TestTransaction
    public void upsertDoesNotCreateDuplicates() {
        long before = repo.count();
        repo.upsertAll(List.of(restaurant("id3", "Črna")));
        repo.upsertAll(List.of(restaurant("id3", "Črna")));
        flushAndClear();
        assertEquals(before+1, repo.count());
    }

    @Test
    @TestTransaction
    void findAllFiltersByCity() {
        repo.upsertAll(List.of(
                restaurant("id4", "Mežica"),
                restaurant("id5", "Mežica"),
                restaurant("id6", "Dravograd")));
        flushAndClear();

        List<RestaurantEntity> tmp=repo.findAll("Mežica", 1, 10);

        assertEquals(2, tmp.size());
        assertTrue(tmp.stream().allMatch(r -> "Mežica".equals(r.getCity())));
    }

    @Test
    @TestTransaction
    void findAllPagesInIdOrder() {
        repo.upsertAll(List.of(
                restaurant("id7", "SG"),
                restaurant("id8", "SG"),
                restaurant("id9", "SG")));
        flushAndClear();

        List<RestaurantEntity> page1=repo.findAll("SG", 1, 2);
        List<RestaurantEntity> page2=repo.findAll("SG", 2, 2);

        assertEquals(List.of("id7", "id8"), page1.stream().map(RestaurantEntity::getId).toList());
        assertEquals(List.of("id9"), page2.stream().map(RestaurantEntity::getId).toList());
    }

    @Test
    @TestTransaction
    void restaurantWithoutOptionalFieldsIsSaved() {
        RestaurantEntity r=restaurant("id10", null);   
        repo.upsertAll(List.of(r));
        flushAndClear();

        RestaurantEntity tmp=repo.findById("id10");
        assertNotNull(tmp);
        assertNull(tmp.getPhone());
        assertNull(tmp.getPrice());
    }
    
}
