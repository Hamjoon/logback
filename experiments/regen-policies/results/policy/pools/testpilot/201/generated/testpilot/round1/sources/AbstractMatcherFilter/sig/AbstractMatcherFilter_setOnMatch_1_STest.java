package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMatch_1_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Simple deterministic behavior; not relevant for setOnMatch test
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testSetOnMatch() {
        DummyFilter filter = new DummyFilter();

        // Verify the default value before any change
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());

        // Change the onMatch value
        filter.setOnMatch(FilterReply.ACCEPT);

        // Verify that the new value is correctly stored
        assertEquals("onMatch should be updated to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        // Change it again to a different value
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated to DENY", FilterReply.DENY, filter.getOnMatch());
    }
}
