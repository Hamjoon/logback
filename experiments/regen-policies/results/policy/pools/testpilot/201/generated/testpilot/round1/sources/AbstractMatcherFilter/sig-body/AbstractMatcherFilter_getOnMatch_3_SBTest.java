package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_SBTest {

    @Test
    public void testGetOnMatch() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple stub implementation – not relevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value (as defined in the abstract class)
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value to ACCEPT and verify
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be set to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        // Change the onMatch value to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be set to DENY", FilterReply.DENY, filter.getOnMatch());
    }
}
