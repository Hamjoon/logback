package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_STest {

    @Test
    public void testSetOnMatch() {
        // Create a minimal concrete subclass of the abstract filter
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public boolean decide(Object event) {
                // Not relevant for this test
                return false;
            }
        };

        // Verify the default value
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change to ACCEPT and verify
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());

        // Change to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());
    }
}
