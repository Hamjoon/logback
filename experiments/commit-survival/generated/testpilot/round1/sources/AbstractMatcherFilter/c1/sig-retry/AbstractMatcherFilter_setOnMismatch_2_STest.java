package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilter_setOnMismatch_2_STest {

    // Simple concrete implementation of AbstractMatcherFilter for testing purposes.
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {
        private final boolean matchResult;

        TestMatcherFilter(boolean matchResult) {
            this.matchResult = matchResult;
        }

        @Override
        public boolean match(Object event) {
            return matchResult;
        }

        // AbstractMatcherFilter (in the version used for the test) does not provide an
        // implementation of decide(E).  We supply the standard behaviour here:
        @Override
        public FilterReply decide(Object event) {
            // If the filter has not been started, the contract is to return NEUTRAL.
            if (!isStarted()) {
                return FilterReply.NEUTRAL;
            }
            // Use the match result to pick the appropriate reply.
            return match(event) ? getOnMatch() : getOnMismatch();
        }
    }

    @Test
    public void testSetOnMismatch() {
        // Create a filter that always reports a mismatch (matchResult = false)
        TestMatcherFilter filter = new TestMatcherFilter(false);
        filter.start(); // required before calling decide()

        // 1. Set onMismatch to NEUTRAL and verify getter and behaviour
        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("Getter should return the value set via setOnMismatch",
                FilterReply.NEUTRAL, filter.getOnMismatch());
        assertEquals("decide() should return the onMismatch value when match fails",
                FilterReply.NEUTRAL, filter.decide(new Object()));

        // 2. Change onMismatch to ACCEPT and verify again
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("Getter should reflect the new onMismatch value",
                FilterReply.ACCEPT, filter.getOnMismatch());
        assertEquals("decide() should now return ACCEPT for a mismatch",
                FilterReply.ACCEPT, filter.decide(new Object()));
    }
}
