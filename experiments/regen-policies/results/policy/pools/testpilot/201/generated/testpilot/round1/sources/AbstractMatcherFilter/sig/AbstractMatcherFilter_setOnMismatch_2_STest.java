package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_STest {

    @Test
    public void testSetOnMismatch() {
        // Create a concrete instance of the abstract filter.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public boolean match(Object event) {
                // Always cause a mismatch so that onMismatch is exercised.
                return false;
            }
        };

        // The filter must be started before it evaluates events.
        filter.start();

        // By default the onMismatch reply is NEUTRAL.
        assertEquals(FilterReply.NEUTRAL, filter.decide(new Object()));

        // Change the onMismatch reply and verify that it is honoured.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.decide(new Object()));
    }
}
