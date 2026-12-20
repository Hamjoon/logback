package ch.qos.logback.core.filter;

import ch.qos.logback.core.filter.AbstractMatcherFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_getOnMismatch_4_STest {

    // Minimal concrete implementation of the abstract class for testing purposes.
    private static class TestFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // This method is not exercised in this test.
            return null;
        }
    }

    @Test
    public void testGetOnMismatch() {
        TestFilter filter = new TestFilter();

        // Verify the default value as defined by AbstractMatcherFilter.
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change the onMismatch value and verify the getter reflects the change.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("After setting, onMismatch should be DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Set to another valid enum constant and verify again.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("After setting, onMismatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
