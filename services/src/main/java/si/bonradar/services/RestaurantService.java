package si.bonradar.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.bonradar.services.model.NearbyRestaurant;
import si.bonradar.services.model.RestaurantData;
import si.bonradar.persistence.RestaurantRepository;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Comparator;

@ApplicationScoped
public class RestaurantService {

    private final RestaurantServiceMapper mapper;
    private final RestaurantRepository repo;

    @Inject
    public RestaurantService(RestaurantServiceMapper mapper,RestaurantRepository repo) {
        this.mapper=mapper;
        this.repo=repo;
    }


    @Transactional
    public List<RestaurantData> findAll(String city, Integer page, Integer limit) {
        return repo.findAll(city,page,limit).stream()
                .map(mapper::toRestaurantData)
                .toList();
    }

    @Transactional
    public List<NearbyRestaurant> findNearby(Double lat, Double lon, Integer radius, Integer limit) {
        return repo.listAll().stream()
                .map(mapper::toRestaurantData)
                .filter(r -> r.lat()!=null && r.lon()!=null)
                .map(r -> mapper.toNearbyRestaurant(r,distanceMeters(lat,lon,r.lat(),r.lon())))
                .filter(n -> n.distanceMeters()<=radius)
                .sorted(Comparator.comparingDouble(NearbyRestaurant::distanceMeters))     
                .limit(limit)
                .toList();   
    }   

    @Transactional
    public Optional<RestaurantData> findById(String id) {
        return repo.findByIdOptional(id)
            .map(mapper::toRestaurantData);
    }


    private static double distanceMeters(double lat1,double lon1,double lat2,double lon2) {
        double r=6_371_000;
        double dLat=Math.toRadians(lat2-lat1);
        double dLon=Math.toRadians(lon2-lon1);
        double a=Math.pow(Math.sin(dLat/2),2)
                +Math.cos(Math.toRadians(lat1))
                *Math.cos(Math.toRadians(lat2))
                *Math.pow(Math.sin(dLon/2),2);
        return 2*r*Math.asin(Math.sqrt(a));
    }

    //za lasten health check 
    @Transactional
    public long count() {
        return repo.count();
    }
}
