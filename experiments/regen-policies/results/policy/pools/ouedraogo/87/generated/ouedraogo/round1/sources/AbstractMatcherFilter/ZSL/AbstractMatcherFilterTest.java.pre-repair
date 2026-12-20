package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * that simply returns {@link FilterReply#NEUTRAL} for any event.
     * The generic type used for the event is {@link String}.
     */
    private static class StringMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            // The decision logic is irrelevant for the tests that target
            // the matcher‑related setters/getters.
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void defaultRepliesShouldBeNeutral() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setOnMatchShouldUpdateValue() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        // Ensure that onMismatch is untouched
        assertEquals("onMismatch should remain the default NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setOnMismatchShouldUpdateValue() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());

        // Ensure that onMatch is untouched
        assertEquals("onMatch should remain the default NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
    }

    @Test
    public void setBothRepliesShouldWorkIndependently() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should be ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should be DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    @Test
    public void repeatedAssignmentsShouldOverridePreviousValues() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();

        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("Latest onMatch assignment should win (ACCEPT)",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("Latest onMismatch assignment should win (DENY)",
                FilterReply.DENY, filter.getOnMismatch());
    }

    @Test
    public void gettersReturnExactEnumInstances() {
        AbstractMatcherFilter<String> filter = new StringMatcherFilter();

        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.ACCEPT);

        // Enum instances are singletons; identity comparison is safe.
        assertSame("Getter should return the exact enum instance for onMatch",
                FilterReply.DENY, filter.getOnMatch());
        assertSame("Getter should return the exact enum instance for onMismatch",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }
}
