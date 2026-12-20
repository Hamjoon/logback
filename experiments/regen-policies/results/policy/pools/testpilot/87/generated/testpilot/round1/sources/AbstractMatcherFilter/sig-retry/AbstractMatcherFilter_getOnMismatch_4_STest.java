package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The actual decision logic is irrelevant for this test
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testGetOnMismatch() {
        DummyFilter filter = new DummyFilter();

        // Verify the default value defined by AbstractMatcherFilter
        assertEquals("Default onMismatch should be DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Change the onMismatch value and verify the getter reflects the change
        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("After setting, onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());

        // Set to another distinct value to ensure mutability works for all enum constants
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("After setting to ACCEPT, onMismatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
