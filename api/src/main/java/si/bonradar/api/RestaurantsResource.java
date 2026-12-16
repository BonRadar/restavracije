package si.bonradar.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import si.bonradar.restaurants.api.RestaurantsApi;
import si.bonradar.restaurants.model.Restaurant;
import si.bonradar.services.exceptions.RestaurantNotFoundException;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Request;
import si.bonradar.services.RestaurantService;
import si.bonradar.services.model.RestaurantData;

import java.util.List;

public class RestaurantsResource implements RestaurantsApi {
    
    
    private final RestaurantService restaurantService;
    private final RestaurantApiMapper mapper;
    
    @Inject
    public RestaurantsResource(RestaurantService restaurantService,RestaurantApiMapper mapper) {
        this.restaurantService=restaurantService;
        this.mapper=mapper;
    } 

    @Context
    Request request;

    @Override
    public Response getAllRestaurants(String city, Integer page, Integer limit) {
        List<Restaurant> result=restaurantService.findAll(city,page,limit).stream()
                .map(mapper::toRestaurant)
                .toList();
        return Response.ok(result).build();
    }

    @Override
    public Response getNearbyRestaurants(Double lat,Double lon,Integer radius,Integer limit) {
        List<Restaurant> result=restaurantService.findNearby(lat,lon,radius,limit).stream()
                .map(n -> mapper.toRestaurant(n.restaurant()).distanceMeters(n.distanceMeters()))
                .toList();
        return Response.ok(result).build(); 
    }

    @Override
    public Response getRestaurantById(String id) {
        RestaurantData r=restaurantService.findById(id).
            orElseThrow(() -> new RestaurantNotFoundException(id));
        EntityTag etag=new EntityTag(Long.toString(r.version()));
        CacheControl cc=new CacheControl();
        cc.setMaxAge(60);
        Response.ResponseBuilder rb=request.evaluatePreconditions(etag);
        if (rb!=null) return rb.cacheControl(cc).build();
        return Response.ok(mapper.toDetails(r)).tag(etag).cacheControl(cc).build();
    }
}
