package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_SBTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The filtering logic is irrelevant for this test; just return a neutral reply.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testSetOnMismatch() {
        TestMatcherFilter filter = new TestMatcherFilter();

        // Verify the default value (Logback defaults to NEUTRAL).
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch reply and verify the change.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change it again to a different value.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
