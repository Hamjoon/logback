package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_setName_5_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract Filter class via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify that the default name is null
        assertNull("Initial filter name should be null", filter.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myFilter";
        filter.setName(firstName);
        assertEquals("Filter name should be set to the provided value", firstName, filter.getName());

        // Change the name to another value and verify the update
        String secondName = "updatedFilter";
        filter.setName(secondName);
        assertEquals("Filter name should reflect the latest set value", secondName, filter.getName());

        // Set the name to null and verify that it becomes null again
        filter.setName(null);
        assertNull("Filter name should be null after setting null", filter.getName());
    }
}
