package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_SBTest {

    @Test
    public void testSetOnMatch() {
        // Create a concrete instance of the abstract class
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple implementation – not used in this test
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value (as defined in AbstractMatcherFilter)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value
        filter.setOnMatch(FilterReply.DENY);

        // Verify that the new value has been stored correctly
        assertEquals(FilterReply.DENY, filter.getOnMatch());
    }
}
