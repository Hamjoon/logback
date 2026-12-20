package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_SBTest {

    @Test
    public void testGetOnMatch() {
        // Create a minimal concrete subclass of the abstract filter
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify the default value
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());

        // Change to ACCEPT and verify
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("After setting to ACCEPT, getOnMatch should return ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        // Change to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("After setting to DENY, getOnMatch should return DENY", FilterReply.DENY, filter.getOnMatch());
    }
}
