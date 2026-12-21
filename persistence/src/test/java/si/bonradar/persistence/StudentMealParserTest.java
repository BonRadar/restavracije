package si.bonradar.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

public class StudentMealParserTest {

    //ime testov mora biti kaj testiras_kaj pricakujes
    @Test
    public void parseList_mapsRow() {
        String html = """
                <div class="row restaurant-row service-1 service-20"
                     data-posid="1478" data-lokal="ABI FALAFEL"
                     data-naslov="Trubarjeva cesta 40" data-city="LJUBLJANA"
                     data-lat="46.05" data-lon="14.51" data-doplacilo="3,81">
                </div>
                """;

        RestaurantEntity r = StudentMealParser.parseList(html).getFirst();

        assertEquals("1478", r.getId());
        assertEquals("ABI FALAFEL", r.getName());
        assertEquals("Trubarjeva cesta 40", r.getAddress());
        assertEquals("LJUBLJANA", r.getCity());
        assertEquals(46.05, r.getLat());
        assertEquals(14.51, r.getLon());
        assertEquals(new BigDecimal("3.81"), r.getPrice());
        assertEquals(List.of("Brezmesno"), r.getFeatures());
    }

    @Test
    public void addDetails_mapsDetails() {
        String html="""
                <h3>ABI FALAFEL</h3>
                <small>Trubarjeva cesta 40, 1000 Ljubljana (041 640 166)</small>
                <div>
                    <div><h4>Delovni čas</h4></div>
                    <div>Ponedeljek : <br/> 11:00 - 22:00 <br/> Nedelja : <br/> Zaprto</div>
                </div>
                <div id="menu-list">
                    <h5><strong>1 &nbsp; FALAFEL SENDVIČ</strong></h5>
                </div>
                """;
        RestaurantEntity r=new RestaurantEntity();
        StudentMealParser.addDetails(r, html);

        assertEquals("041 640 166", r.getPhone());
        assertEquals("Ponedeljek : 11:00 - 22:00 Nedelja : Zaprto", r.getOpeningHours());
        assertEquals(List.of("FALAFEL SENDVIČ"), r.getMenu());
    }

    @Test
    public void addDetails_ignoresEmptyPhone() {
        RestaurantEntity r = new RestaurantEntity();
        StudentMealParser.addDetails(r, "<h3>X</h3><small>Ulica 1, 1000 Ljubljana ()</small>");
        assertNull(r.getPhone());
    }
}
