package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMatch_3_STest {

    @Test
    public void testGetOnMatch() {
        // Create a minimal concrete subclass of the abstract filter
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public boolean decide(Object event) {
                // The actual decision logic is irrelevant for this test
                return false;
            }
        };

        // Verify the default value of onMatch (as defined by AbstractMatcherFilter)
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value and verify the getter reflects the change
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMatch should be ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        // Change it again to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("After setting, onMatch should be DENY", FilterReply.DENY, filter.getOnMatch());
    }
}
