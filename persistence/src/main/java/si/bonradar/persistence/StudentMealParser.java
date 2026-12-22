package si.bonradar.persistence;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class StudentMealParser {
    
    private static final Map<String,String> FEATURES=Map.of(
            "service-1","Brezmesno",
            "service-5","Dostava",
            "service-7","Solatni bar",
            "service-8","Dostop za invalide",
            "service-9","Študentske ugodnosti",
            "service-10","Celiakiji prijazni obroki",
            "service-12","Prava izbira",
            "service-15","Topel obrok");

    private StudentMealParser() {}


    //div.nekaj selecta vse dive ki imajo med razredi restaurant-row
    public static List<RestaurantEntity> parseList(String html) {
        return Jsoup.parse(html)
                .select("div.restaurant-row")
                .stream()
                .map(StudentMealParser::toEntity)
                .toList();
    }

    //element jsoupov tip za en html element in vse kar je v njem 
    private static RestaurantEntity toEntity(Element row) {
        RestaurantEntity r=new RestaurantEntity();
        r.setId(row.attr("data-posid"));
        r.setName(row.attr("data-lokal"));
        r.setAddress(row.attr("data-naslov"));
        r.setCity(row.attr("data-city"));
        r.setLat(Double.valueOf(row.attr("data-lat")));
        r.setLon(Double.valueOf(row.attr("data-lon")));
        r.setPrice(new BigDecimal(row.attr("data-doplacilo").replace(',','.')));
        r.setFeatures(new ArrayList<>(row.classNames()
                                        .stream()
                                        .map(FEATURES::get)
                                        .filter(Objects::nonNull)
                                        .toList()));                 
        return r;
    }

    //detajli so na /sl/restaurant/Details/{id} zatorej 
    //ne mores obedelati vsega v zgornji funkciji
    public static void addDetails(RestaurantEntity r,String html) {
        Document page=Jsoup.parse(html);
        r.setMenu(new ArrayList<>(page.select("#menu-list h5 strong")
                                .stream()
                                .map(dish -> dish.text().replaceFirst("^\\d+[\\s\\u00a0]+",""))
                                .toList()));
        //dodamo urnik
        //urnik nima id
        Element heading=page.selectFirst("h4:containsOwn(Delovni čas)");
        if (heading!=null) {
            String hours=heading.parent().parent().text()
                    .replace("Delovni čas","")
                    .strip();
            r.setOpeningHours(hours);
        }
        //dodamo telefon
        Element address=page.selectFirst("h3 + small");
        if (address!=null) {
            String text=address.text();
            int start=text.lastIndexOf('(');
            int end=text.lastIndexOf(')');
            if (start>=0 && end>start) {
                String phone=text.substring(start+1,end).strip();
                if (!phone.isEmpty() && phone.length()<=100) {r.setPhone(phone);}
            }
        }
    }
}
