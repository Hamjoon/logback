package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestFilter extends AbstractMatcherFilter<Object> {
        @Override
        protected boolean decide(Object event) {
            // Simple deterministic behavior; not relevant for setOnMatch testing
            return false;
        }
    }

    @Test
    public void testSetOnMatch() {
        TestFilter filter = new TestFilter();

        // Verify the default value (as defined in AbstractMatcherFilter)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());

        // Change to ACCEPT and verify
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());

        // Change to DENY and verify
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());
    }
}
