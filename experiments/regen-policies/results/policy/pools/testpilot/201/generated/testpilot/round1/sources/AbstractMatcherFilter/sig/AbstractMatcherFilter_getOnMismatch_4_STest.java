package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_STest {

    @Test
    public void testGetOnMismatch() {
        // Create a minimal concrete subclass of the abstract filter
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify the default value (as defined in AbstractMatcherFilter)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch value and verify the getter reflects the change
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
