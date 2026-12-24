package si.bonradar.persistence;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.hibernate.stat.Statistics;

import jakarta.inject.Inject;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import si.bonradar.persistence.RestaurantEntity;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;

//n+1 test
@QuarkusTest
public class RestaurantQueryCountTest {
    @Inject
    RestaurantRepository repo;

    @Inject
    SessionFactory sessionFactory;

    @Test
    @TestTransaction
    public void listingRestaurantDoesNotQueryPerRow() {
        List<RestaurantEntity> data=new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            RestaurantEntity r = new RestaurantEntity();
            r.setId("id" + i);
            r.setName("Name " + i);
            r.setAddress("Cesta 1");
            r.setLat(46.05);
            r.setLon(14.50);
            r.setCity("Radlje");
            r.setMenu(List.of("juha", "zrezek"));
            r.setFeatures(List.of("wifi"));
            data.add(r);
        }
        repo.upsertAll(data);
        repo.flush();
        repo.getEntityManager().clear();

        Statistics stats=sessionFactory.getStatistics();
        stats.clear();
        for (RestaurantEntity r: repo.findAll("Radlje",1,10)) {
            r.getMenu().size();
            r.getFeatures().size();
        }
        long queries=stats.getPrepareStatementCount();
        assertTrue(queries<=3,"Število querijev je"+queries);
    }
}
