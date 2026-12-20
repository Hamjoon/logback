package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_setName_5_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Filter instance
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before setting", filter.getName());

        // Set a non‑null name and verify
        String firstName = "TestFilter";
        filter.setName(firstName);
        assertEquals("Name should be set to the provided value", firstName, filter.getName());

        // Set the name to null and verify that it is cleared
        filter.setName(null);
        assertNull("Name should be null after setting to null", filter.getName());
    }
}
