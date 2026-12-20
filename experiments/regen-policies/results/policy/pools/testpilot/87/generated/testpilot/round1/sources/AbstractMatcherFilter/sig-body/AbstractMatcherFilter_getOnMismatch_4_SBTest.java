package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_SBTest {

    // Simple concrete subclass of the abstract filter for testing purposes.
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Not relevant for this test.
            return null;
        }
    }

    @Test
    public void testGetOnMismatch() {
        DummyFilter filter = new DummyFilter();

        // Verify the default value (Logback's default is NEUTRAL).
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch value and verify the getter reflects the change.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change it again to another value.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
