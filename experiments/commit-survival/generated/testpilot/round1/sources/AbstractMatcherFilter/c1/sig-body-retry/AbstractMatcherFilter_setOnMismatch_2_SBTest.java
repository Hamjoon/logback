package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_SBTest {

    @Test
    public void testSetOnMismatch() {
        // Create a concrete instance of the abstract filter that never matches.
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {
            @Override
            public boolean match(Object event) {
                // Always return false so that the filter uses the onMismatch reply.
                return false;
            }

            @Override
            public FilterReply decide(Object event) {
                // Replicate the default behaviour of AbstractMatcherFilter:
                // if the event matches, return the onMatch reply,
                // otherwise return the onMismatch reply.
                return match(event) ? getOnMatch() : getOnMismatch();
            }
        };

        // Verify the default onMismatch is NEUTRAL (the default in Logback).
        // This is just a sanity check; the main focus is the setter.
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch reply.
        filter.setOnMismatch(FilterReply.DENY);

        // The getter should now reflect the new value.
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // When the event does not match, the filter should return the newly set reply.
        FilterReply result = filter.decide(new Object());
        assertEquals(FilterReply.DENY, result);
    }
}
