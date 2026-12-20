package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_STest {

    @Test
    public void testGetOnMatch() {
        // Create a minimal concrete subclass of the abstract filter.
        // The decide method must return a FilterReply (the abstract Filter contract).
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // The actual decision logic is irrelevant for this test,
                // we simply return NEUTRAL.
                return FilterReply.NEUTRAL;
            }
        };

        // Verify the default value of onMatch (as defined by AbstractMatcherFilter)
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value and verify the getter reflects the change
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        // Change it again to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("After setting, onMatch should be DENY",
                FilterReply.DENY, filter.getOnMatch());
    }
}
