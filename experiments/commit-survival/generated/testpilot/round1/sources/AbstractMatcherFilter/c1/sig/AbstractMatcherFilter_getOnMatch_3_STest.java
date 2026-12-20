package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_STest {

    @Test
    public void testGetOnMatch() {
        // Create a concrete instance of the abstract class via an anonymous subclass.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test.
                return null;
            }
        };

        // 1. Verify the default value (as defined in AbstractMatcherFilter) is NEUTRAL.
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());

        // 2. Change the onMatch value to ACCEPT and verify the getter reflects the change.
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        // 3. Change the onMatch value to DENY and verify again.
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("After setting, onMatch should be DENY",
                FilterReply.DENY, filter.getOnMatch());
    }
}
