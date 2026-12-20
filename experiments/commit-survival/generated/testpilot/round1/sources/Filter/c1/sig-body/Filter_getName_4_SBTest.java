package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.filter.Filter
// public String getName()
// public String getName() {
//         return name;
//     }
public class Filter_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract Filter class
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision for testing purposes
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default name is null
        assertNull("Default name should be null", filter.getName());

        // Set a name and verify it is returned correctly
        String firstName = "myFilter";
        filter.setName(firstName);
        assertEquals("Name should be set correctly", firstName, filter.getName());

        // Change the name and verify the new value
        String secondName = "newName";
        filter.setName(secondName);
        assertThat(filter.getName(), Matchers.is(secondName));
    }
}
