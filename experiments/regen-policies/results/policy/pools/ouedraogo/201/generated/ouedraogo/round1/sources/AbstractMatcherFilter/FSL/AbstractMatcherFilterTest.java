package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * required to instantiate the abstract class. The {@code decide}
     * method simply returns {@link FilterReply#NEUTRAL} – its behaviour
     * is irrelevant for the tests that focus on the matcher‑filter
     * configuration (onMatch / onMismatch) logic.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Not exercised in the current test suite.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void defaultRepliesShouldBeNeutral() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // By specification the defaults are NEUTRAL
        assertSame("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertSame("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setOnMatchShouldStoreProvidedValue() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertSame("onMatch should be ACCEPT after setting it",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertSame("onMatch should be DENY after setting it",
                FilterReply.DENY, filter.getOnMatch());

        filter.setOnMatch(FilterReply.NEUTRAL);
        assertSame("onMatch should be NEUTRAL after resetting it",
                FilterReply.NEUTRAL, filter.getOnMatch());
    }

    @Test
    public void setOnMismatchShouldStoreProvidedValue() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.DENY);
        assertSame("onMismatch should be DENY after setting it",
                FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertSame("onMismatch should be ACCEPT after setting it",
                FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertSame("onMismatch should be NEUTRAL after resetting it",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void settingOnMatchDoesNotAffectOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertSame("onMatch should be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());
        assertSame("onMismatch should be DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Change only onMatch and verify onMismatch stays unchanged
        filter.setOnMatch(FilterReply.DENY);
        assertSame("onMatch should now be DENY",
                FilterReply.DENY, filter.getOnMatch());
        assertSame("onMismatch should still be DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Change only onMismatch and verify onMatch stays unchanged
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertSame("onMatch should still be DENY",
                FilterReply.DENY, filter.getOnMatch());
        assertSame("onMismatch should now be ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }

    @Test
    public void setOnMatchAcceptsNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());

        // Ensure onMismatch is still the default NEUTRAL
        assertSame("onMismatch should remain NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setOnMismatchAcceptsNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());

        // Ensure onMatch is still the default NEUTRAL
        assertSame("onMatch should remain NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
    }
}
