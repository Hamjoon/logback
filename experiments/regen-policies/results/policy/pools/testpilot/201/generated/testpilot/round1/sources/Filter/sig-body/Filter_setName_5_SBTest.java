package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Filter#setName(String)}.
 */
public class Filter_setName_5_SBTest {

    @Test
    public void testSetName() throws Exception {
        // Create a concrete Filter instance (Filter is abstract)
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Verify that the name field is initially null
        Field nameField = Filter.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("Initial name should be null", nameField.get(filter));

        // Set a non‑null name and verify
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals("Name should be set to the provided value", expectedName, nameField.get(filter));

        // Set the name to null and verify
        filter.setName(null);
        assertNull("Name should be null after setting null", nameField.get(filter));
    }
}
