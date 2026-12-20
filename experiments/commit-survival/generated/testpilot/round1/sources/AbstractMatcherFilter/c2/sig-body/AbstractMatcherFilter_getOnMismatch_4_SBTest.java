package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_SBTest {

    @Test
    public void testGetOnMismatch() {
        // Create a concrete instance of the abstract class
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify that the getter returns the value set via the setter
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("Getter should return the value set to DENY", FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("Getter should return the value set to ACCEPT", FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("Getter should return the value set to NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }
}
