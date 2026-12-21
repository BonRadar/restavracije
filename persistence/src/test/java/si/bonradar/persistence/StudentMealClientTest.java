package si.bonradar.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StudentMealClientTest {
    @Mock private StudentMealApi api;
    
    private static final String ROW="""
                <div class="restaurant-row" data-posid="%s"
                 data-lat="46.0" data-lon="14.5" data-doplacilo="3,00"></div>
                """;

    @Test
    public void fetchAll_skipsRestaurantThatFails() {
        when(api.list()).thenReturn(ROW.formatted("1")+ROW.formatted("2"));
        when(api.details("1")).thenThrow(new RuntimeException("timeout"));
        when(api.details("2")).thenReturn("<html></html>");
        var result=new StudentMealClient(api).fetchAll();

        assertEquals(1, result.size());
        assertEquals("2",result.getFirst().getId());
    }

    @Test
    public void fetchAll_throwsWhenNothingIsRead() {
        when(api.list()).thenReturn("<html></html>");
        assertThrows(IllegalStateException.class, ()->new StudentMealClient(api).fetchAll());
    }
}
