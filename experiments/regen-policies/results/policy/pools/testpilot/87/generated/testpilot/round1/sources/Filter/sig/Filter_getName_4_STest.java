package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Filter_getName_4_STest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Filter instance
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // By default the name should be null
        assertNull("Default name should be null", filter.getName());

        // Set a name and verify it is returned correctly
        String firstName = "myFilter";
        filter.setName(firstName);
        assertEquals("Name should match the value set via setName()", firstName, filter.getName());

        // Change the name and verify the new value
        String secondName = "newFilterName";
        filter.setName(secondName);
        assertThat("Name should reflect the most recent setName() call", filter.getName(), Matchers.is(secondName));
    }
}
