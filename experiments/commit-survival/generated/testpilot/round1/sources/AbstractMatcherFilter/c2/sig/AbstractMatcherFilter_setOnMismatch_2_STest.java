package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_STest {

    @Test
    public void testSetOnMismatch() {
        // Create a concrete instance of the abstract class where match always returns false.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public boolean match(Object event) {
                return false; // forces the filter to use the onMismatch reply
            }
        };

        // Verify the default onMismatch value (as defined by Logback) is DENY.
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change the onMismatch reply to NEUTRAL.
        filter.setOnMismatch(FilterReply.NEUTRAL);

        // The getter should now reflect the new value.
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Because match returns false, decide() must return the onMismatch reply we just set.
        FilterReply decision = filter.decide(new Object());
        assertEquals(FilterReply.NEUTRAL, decision);
    }
}
