package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_SBTest {

    @Test
    public void testGetOnMismatch() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify the default value (as defined in AbstractMatcherFilter)
        // The default onMismatch in AbstractMatcherFilter is FilterReply.NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch value using the public setter
        filter.setOnMismatch(FilterReply.ACCEPT);

        // Verify that getOnMismatch returns the newly set value
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
