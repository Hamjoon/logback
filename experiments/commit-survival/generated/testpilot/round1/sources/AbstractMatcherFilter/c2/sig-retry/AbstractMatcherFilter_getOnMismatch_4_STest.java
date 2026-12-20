package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_STest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Not relevant for this test.
            return null;
        }
    }

    @Test
    public void testGetOnMismatch() {
        TestFilter filter = new TestFilter();

        // Verify the default value defined by AbstractMatcherFilter.
        // The default for onMismatch in AbstractMatcherFilter is NEUTRAL, not DENY.
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the value and verify the getter reflects the change.
        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("After setting, onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());

        // Another change to ensure mutability works for other enum constants.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMismatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
