package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_setName_5_STest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Filter instance via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the behaviour of decide is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify initial name is null
        assertNull("Initial filter name should be null", filter.getName());

        // Set a new name and verify it is stored correctly
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals("Filter name should be set to the provided value", expectedName, filter.getName());

        // Change the name to a different value and verify the update
        String newName = "anotherName";
        filter.setName(newName);
        assertEquals("Filter name should reflect the latest set value", newName, filter.getName());

        // Setting the name to null should clear it
        filter.setName(null);
        assertNull("Filter name should be null after setting to null", filter.getName());
    }
}
