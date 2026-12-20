package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_getName_4_STest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Filter instance
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // By default the name should be null
        assertNull("Default name should be null", filter.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals("Name should match the value set via setName()", expectedName, filter.getName());

        // Change the name again to ensure mutability works
        String newName = "anotherName";
        filter.setName(newName);
        assertEquals("Name should reflect the most recent setName() call", newName, filter.getName());
    }
}
