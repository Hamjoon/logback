package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Filter_setName_5_SBTest {

    @Test
    public void testSetName() throws Exception {
        // Create a concrete instance of the abstract Filter class
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // First, set a non‑null name and verify via reflection
        String expectedName = "myFilter";
        filter.setName(expectedName);

        Field nameField = Filter.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(filter);
        assertEquals("The name should be set to the provided value", expectedName, actualName);

        // Then, set the name to null and verify that the field is cleared
        filter.setName(null);
        String nullName = (String) nameField.get(filter);
        assertNull("The name should be null after setting null", nullName);
    }
}
