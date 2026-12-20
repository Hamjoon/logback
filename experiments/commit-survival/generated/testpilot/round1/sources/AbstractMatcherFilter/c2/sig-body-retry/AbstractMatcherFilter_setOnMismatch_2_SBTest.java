package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractMatcherFilter} so that we can
     * instantiate it and exercise the {@code setOnMismatch} method.
     */
    private static class TestFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The decision logic is irrelevant for this test.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testSetOnMismatch() {
        TestFilter filter = new TestFilter();

        // By default Logback initialises onMismatch to NEUTRAL.
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());

        // Change to DENY and verify.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Change to ACCEPT and verify.
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
