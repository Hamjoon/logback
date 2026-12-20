package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 * <p>
 * A minimal concrete subclass is defined inside the test class in order to
 * instantiate the abstract type. The subclass provides a trivial implementation
 * of the {@code decide} method required by {@link Filter}.
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}.
     * The {@code decide} method simply returns {@link FilterReply#NEUTRAL}
     * – the actual return value is irrelevant for the tests that target the
     * getter/setter behaviour of {@code onMatch} and {@code onMismatch}.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void defaultRepliesAreNeutral() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setAndGetOnMatchWorks() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should reflect the value set via setOnMatch",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated when setOnMatch is called again",
                FilterReply.DENY, filter.getOnMatch());
    }

    @Test
    public void setAndGetOnMismatchWorks() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should reflect the value set via setOnMismatch",
                FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be updated when setOnMismatch is called again",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }

    @Test
    public void onMatchAndOnMismatchAreIndependent() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should retain its own value",
                FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should retain its own value",
                FilterReply.DENY, filter.getOnMismatch());

        // Change only onMatch and verify onMismatch stays unchanged
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals("onMatch should change independently",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("onMismatch should remain unchanged",
                FilterReply.DENY, filter.getOnMismatch());
    }

    @Test
    public void settersAcceptNullValues() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // Although passing null is not typical usage, the setter does not guard
        // against it, so the field should simply hold the null reference.
        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("onMatch should be null after setting null", filter.getOnMatch());
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    @Test
    public void multipleInstancesMaintainSeparateState() {
        DummyMatcherFilter filter1 = new DummyMatcherFilter();
        DummyMatcherFilter filter2 = new DummyMatcherFilter();

        filter1.setOnMatch(FilterReply.ACCEPT);
        filter1.setOnMismatch(FilterReply.DENY);

        filter2.setOnMatch(FilterReply.DENY);
        filter2.setOnMismatch(FilterReply.ACCEPT);

        assertEquals("filter1 onMatch should be ACCEPT", FilterReply.ACCEPT, filter1.getOnMatch());
        assertEquals("filter1 onMismatch should be DENY", FilterReply.DENY, filter1.getOnMismatch());

        assertEquals("filter2 onMatch should be DENY", FilterReply.DENY, filter2.getOnMatch());
        assertEquals("filter2 onMismatch should be ACCEPT", FilterReply.ACCEPT, filter2.getOnMismatch());
    }
}
