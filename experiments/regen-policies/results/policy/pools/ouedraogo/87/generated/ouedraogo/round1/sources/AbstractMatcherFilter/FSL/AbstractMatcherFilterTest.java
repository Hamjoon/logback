package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * <p>Since {@code AbstractMatcherFilter} is abstract we provide a minimal concrete
 * implementation solely for the purpose of exercising the non‑abstract API
 * (the {@code set/getOnMatch} and {@code set/getOnMismatch} methods).</p>
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete subclass that implements the {@code decide} method.
     * The implementation simply returns {@link FilterReply#NEUTRAL} because
     * the behaviour of {@code decide} is irrelevant for the tests in this class.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void defaultRepliesShouldBeNeutral() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    @Test
    public void setOnMatchShouldUpdateValue() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated to DENY", FilterReply.DENY, filter.getOnMatch());
    }

    @Test
    public void setOnMismatchShouldUpdateValue() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY", FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be updated to ACCEPT", FilterReply.ACCEPT, filter.getOnMismatch());
    }

    @Test
    public void setBothRepliesIndependently() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should be ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should be DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    @Test
    public void setOnMatchAndOnMismatchAcceptNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // The API does not forbid null; ensure the setter stores the null reference.
        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("onMatch should be null after setting null", filter.getOnMatch());
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    @Test
    public void lifecycleMethodsDoNotAffectReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // Change replies before starting
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        filter.start();
        assertTrue("Filter should report started after start()", filter.isStarted());

        // Verify replies are unchanged after start
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        // Change replies after start
        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.ACCEPT);

        // Verify new values are reflected
        assertEquals(FilterReply.DENY, filter.getOnMatch());
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());

        filter.stop();
        assertFalse("Filter should report not started after stop()", filter.isStarted());

        // Replies should still retain their last set values
        assertEquals(FilterReply.DENY, filter.getOnMatch());
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());
    }

    @Test
    public void namePropertyIsInheritedFromFilter() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        String testName = "myDummyFilter";

        filter.setName(testName);
        assertEquals("Filter name should be set correctly", testName, filter.getName());
    }
}
