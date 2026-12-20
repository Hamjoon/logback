package ch.qos.logback.core.filter;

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
                // The decision logic is irrelevant for this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value (as defined in AbstractMatcherFilter)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value and verify the getter reflects the change
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());
    }
}
