package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link Filter#getName()}.
 */
public class Filter_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Filter implementation
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // 1. By default the name should be null
        assertNull("Default name should be null", filter.getName());

        // 2. After setting a name, getName() must return the same value
        String expectedName = "myTestFilter";
        filter.setName(expectedName);

        // Classic JUnit assertion
        assertEquals("Name returned by getName() does not match the set value", expectedName, filter.getName());

        // Hamcrest assertion (demonstrates alternative style)
        assertThat("Hamcrest check for name", filter.getName(), Matchers.is(expectedName));
    }
}
