package si.bonradar.persistence;

import java.math.BigDecimal;
import java.util.List;
import jakarta.persistence.*;
import java.util.ArrayList;

@Entity
@Table(name="restaurant")
public class RestaurantEntity {

    @Id
    private String id;
    private String name;
    private String address;
    private Double lat;
    private Double lon;
    private String city;
    @Column(name="opening_hours")
    private String openingHours;
    private BigDecimal price;
    private String phone;
    @ElementCollection
    @CollectionTable(name="menu",joinColumns= @JoinColumn(name="restaurant_id"))
    @Column(name="dish")
    private List<String> menu = new ArrayList<>();
    @ElementCollection
    @CollectionTable(name="features",joinColumns= @JoinColumn(name="restaurant_id"))
    @Column(name="feature")
    private List<String> features = new ArrayList<>();
    @Version
    private long version;


    //double je priblizek bigdecimal pa je nazancen 
    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Double getLat() { return lat; }
    public Double getLon() { return lon; }
    public String getCity() { return city; }
    public String getOpeningHours() { return openingHours; }
    public BigDecimal getPrice() { return price; }
    public String getPhone() { return phone; }
    public List<String> getMenu() { return menu; }
    public List<String> getFeatures() { return features; }
    public long getVersion() { return version; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setLat(Double lat) { this.lat = lat; }
    public void setLon(Double lon) { this.lon = lon; }
    public void setCity(String city) { this.city = city; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setMenu(List<String> menu) { this.menu = menu; }
    public void setFeatures(List<String> features) { this.features = features; }
}
