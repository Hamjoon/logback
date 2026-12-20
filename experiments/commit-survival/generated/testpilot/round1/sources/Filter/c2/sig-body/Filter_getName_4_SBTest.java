package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_getName_4_SBTest {

    @Test
    public void testGetName() {
        // Create a minimal concrete Filter instance via an anonymous subclass
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // The actual decision logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Set a known name and verify that getName() returns it
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals("The name returned by getName() should match the one set via setName()", 
                     expectedName, filter.getName());
    }
}
