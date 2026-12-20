package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Filter}.
 *
 * <p>The tests cover the lifecycle methods (start/stop/isStarted),
 * the name property (getName/setName) and a concrete implementation of the
 * abstract {@code decide} method.</p>
 *
 * <p>A minimal concrete subclass {@code StringFilter} is defined inside the test
 * class so that we can instantiate {@code Filter} without using any mocking
 * framework (the problem statement forbids mocking library classes).</p>
 */
public class FilterTest {

    /**
     * Minimal concrete filter that returns {@link FilterReply#ACCEPT}
     * when the supplied string equals the filter's {@code expected} value,
     * otherwise returns {@link FilterReply#NEUTRAL}.
     */
    private static class StringFilter extends Filter<String> {
        private final String expected;
        private final FilterReply replyIfMatch;

        StringFilter(String expected, FilterReply replyIfMatch) {
            this.expected = expected;
            this.replyIfMatch = replyIfMatch;
        }

        @Override
        public FilterReply decide(String event) {
            if (event == null && expected == null) {
                return replyIfMatch;
            }
            return (event != null && event.equals(expected)) ? replyIfMatch : FilterReply.NEUTRAL;
        }
    }

    /* ---------------------------------------------------------
     *  Lifecycle tests
     * --------------------------------------------------------- */

    @Test
    public void start_setsStartedTrue() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);
        assertFalse("Initially not started", filter.isStarted());

        filter.start();
        assertTrue("After start() filter must be started", filter.isStarted());
    }

    @Test
    public void stop_resetsStartedFlag() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);
        filter.start();
        assertTrue(filter.isStarted());

        filter.stop();
        assertFalse("After stop() filter must not be started", filter.isStarted());
    }

    @Test
    public void startAndStop_areIdempotent() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);

        // start twice
        filter.start();
        filter.start();
        assertTrue(filter.isStarted());

        // stop twice
        filter.stop();
        filter.stop();
        assertFalse(filter.isStarted());
    }

    /* ---------------------------------------------------------
     *  Name property tests
     * --------------------------------------------------------- */

    @Test
    public void getName_returnsNullByDefault() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);
        assertNull("Name should be null before it is set", filter.getName());
    }

    @Test
    public void setName_andGetName_workCorrectly() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        filter.setName("");
        assertEquals("", filter.getName());

        filter.setName(null);
        assertNull(filter.getName());
    }

    @Test
    public void setName_doesNotAffectLifecycle() {
        StringFilter filter = new StringFilter("foo", FilterReply.ACCEPT);
        filter.setName("lifecycleTest");
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());
    }

    /* ---------------------------------------------------------
     *  decide() implementation tests
     * --------------------------------------------------------- */

    @Test
    public void decide_returnsConfiguredReplyWhenMatch() {
        StringFilter filter = new StringFilter("matchMe", FilterReply.ACCEPT);
        FilterReply reply = filter.decide("matchMe");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void decide_returnsNeutralWhenNoMatch() {
        StringFilter filter = new StringFilter("expected", FilterReply.DENY);
        FilterReply reply = filter.decide("different");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_handlesNullEventAndNullExpected() {
        StringFilter filter = new StringFilter(null, FilterReply.DENY);
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.DENY, reply);
    }

    @Test
    public void decide_handlesNullEventWhenExpectedIsNotNull() {
        StringFilter filter = new StringFilter("notNull", FilterReply.ACCEPT);
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    /* ---------------------------------------------------------
     *  Miscellaneous sanity checks
     * --------------------------------------------------------- */

    @Test
    public void filter_implementsLifeCycleInterface() {
        StringFilter filter = new StringFilter("x", FilterReply.NEUTRAL);
        assertThat(filter, instanceOf(LifeCycle.class));
    }

    @Test
    public void filterReply_constants_areDistinct() {
        assertNotSame(FilterReply.ACCEPT, FilterReply.DENY);
        assertNotSame(FilterReply.ACCEPT, FilterReply.NEUTRAL);
        assertNotSame(FilterReply.DENY, FilterReply.NEUTRAL);
    }
}
