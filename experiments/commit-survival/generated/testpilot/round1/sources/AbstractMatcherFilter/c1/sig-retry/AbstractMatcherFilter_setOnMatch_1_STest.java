package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_STest {

    @Test
    public void testSetOnMatch() {
        // Create a minimal concrete subclass of the abstract filter.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple stub implementation – not used in this test.
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value (as defined by Logback) is NEUTRAL.
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value to ACCEPT and verify.
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());

        // Change the onMatch value to DENY and verify.
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());
    }
}
