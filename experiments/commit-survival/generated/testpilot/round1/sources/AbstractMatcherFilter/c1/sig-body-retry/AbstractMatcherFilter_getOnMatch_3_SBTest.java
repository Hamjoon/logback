package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_SBTest {

    @Test
    public void testGetOnMatch() {
        // Create a minimal concrete implementation of the abstract class
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // The decision logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value and verify the getter reflects the change
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());
    }
}
