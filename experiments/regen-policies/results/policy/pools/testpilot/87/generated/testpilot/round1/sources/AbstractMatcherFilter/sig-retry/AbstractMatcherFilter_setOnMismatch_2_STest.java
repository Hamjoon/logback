package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractMatcherFilter#setOnMismatch(FilterReply)}.
 */
public class AbstractMatcherFilter_setOnMismatch_2_STest {

    /**
     * A minimal concrete matcher filter that always reports a mismatch.
     * It also provides an implementation of {@code decide(Object)} which
     * delegates to the {@code onMatch}/{@code onMismatch} settings defined
     * in {@link AbstractMatcherFilter}.
     */
    private static class AlwaysMismatchFilter extends AbstractMatcherFilter<Object> {

        @Override
        public boolean match(Object event) {
            // Always return false so that the onMismatch branch is taken.
            return false;
        }

        @Override
        public FilterReply decide(Object event) {
            // The default behaviour of AbstractMatcherFilter is reproduced here
            // because in the version of Logback used for the test the method is
            // still abstract.
            if (!isStarted()) {
                return FilterReply.NEUTRAL;
            }
            if (match(event)) {
                return getOnMatch();
            } else {
                return getOnMismatch();
            }
        }
    }

    @Test
    public void testSetOnMismatch() {
        // Arrange: create filter and configure it.
        AlwaysMismatchFilter filter = new AlwaysMismatchFilter();

        // The default onMismatch is NEUTRAL; we change it to DENY.
        filter.setOnMismatch(FilterReply.DENY);
        // The filter must be started for decide() to be effective.
        filter.start();

        // Act: invoke decide() which should follow the onMismatch path.
        FilterReply result = filter.decide(new Object());

        // Assert: the result must reflect the value set via setOnMismatch().
        assertThat("decide() should return the reply set by setOnMismatch()", result,
                Matchers.is(FilterReply.DENY));
    }
}
