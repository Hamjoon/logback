package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Filter_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Create a concrete instance of the abstract Filter class via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple neutral decision – the actual logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Set a known name and verify that getName() returns it
        String expectedName = "myTestFilter";
        filter.setName(expectedName);

        String actualName = filter.getName();

        // Classic JUnit assertion
        assertEquals("The name returned by getName() should match the name set via setName()", expectedName, actualName);

        // Hamcrest matcher assertion (demonstrates alternative style)
        assertThat(actualName, Matchers.is(expectedName));
    }
}
