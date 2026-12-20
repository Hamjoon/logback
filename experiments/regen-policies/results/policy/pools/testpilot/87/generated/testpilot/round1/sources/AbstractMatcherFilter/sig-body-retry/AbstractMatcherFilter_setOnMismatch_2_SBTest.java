package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_SBTest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The actual decision is irrelevant for this test; return a neutral reply.
            return FilterReply.NEUTRAL;
        }

        @Override
        public boolean matches(Object event) {
            // Matching logic is irrelevant for this test.
            return false;
        }
    }

    @Test
    public void testSetOnMismatch() {
        TestFilter filter = new TestFilter();

        // Verify the default value (as defined in AbstractMatcherFilter) is NEUTRAL.
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch reply and verify the change took effect.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change it again to a different value to ensure mutability.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
