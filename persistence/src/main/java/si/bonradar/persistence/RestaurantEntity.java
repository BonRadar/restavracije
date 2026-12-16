package si.bonradar.persistence;

import java.util.List;


public class RestaurantEntity {

    private String id;
    private String name;
    private String address;
    private Double lat;
    private Double lon;
    private String city;
    private String openingHours;
    private Double price;
    private String phone;
    private List<String> menu = List.of();
    private List<String> features = List.of();
    private long version;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Double getLat() { return lat; }
    public Double getLon() { return lon; }
    public String getCity() { return city; }
    public String getOpeningHours() { return openingHours; }
    public Double getPrice() { return price; }
    public String getPhone() { return phone; }
    public List<String> getMenu() { return menu; }
    public List<String> getFeatures() { return features; }
    public long getVersion() { return version; }
}
