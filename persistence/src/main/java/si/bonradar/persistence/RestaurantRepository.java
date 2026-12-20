package si.bonradar.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import io.quarkus.panache.common.Sort;
import io.quarkus.panache.common.Page;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;


//to je v bistvu dao
@ApplicationScoped
public class RestaurantRepository implements PanacheRepositoryBase<RestaurantEntity, String> {

    public List<RestaurantEntity> findAll(String city, Integer page, Integer limit) {
        if (city==null) {
            return findAll(Sort.by("id")).page(Page.of(page-1,limit)).list();
        }
        //find po stolpcu city, sortirani ter nazadnje the value 
        //to compare with
        return find("city",Sort.by("id"),city)
            .page(Page.of(page-1,limit))
            .list();
    }

    public int upsertAll(List<RestaurantEntity> restaurants) {
        for ( RestaurantEntity r: restaurants) {upsert(r);}
        return restaurants.size();
    }

    private void upsert(RestaurantEntity r) {
        Optional<RestaurantEntity> existing=findByIdOptional(r.getId());
        if (existing.isEmpty()) {persist(r);}
        else {update(existing.get(),r);}
    }

    private void update(RestaurantEntity r1,RestaurantEntity r2) {
        r1.setName(r2.getName());
        r1.setAddress(r2.getAddress());
        r1.setLat(r2.getLat());
        r1.setLon(r2.getLon());
        r1.setCity(r2.getCity());
        r1.setOpeningHours(r2.getOpeningHours());
        r1.setPrice(r2.getPrice());
        r1.setPhone(r2.getPhone());
        r1.getMenu().clear();
        r1.getMenu().addAll(r2.getMenu());
        r1.getFeatures().clear();
        r1.getFeatures().addAll(r2.getFeatures());
    }
}
