package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_SBTest {

    @Test
    public void testGetOnMismatch() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // The decide method is not relevant for this test.
                return null;
            }
        };

        // Verify the default value of onMismatch (should be NEUTRAL as per Logback defaults).
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch value and verify that the getter reflects the change.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change it again to a different value to ensure the setter/getter work consistently.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
