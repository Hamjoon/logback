package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and exercise the public setter/getter methods.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The decide method is not relevant for the tests of setters/getters.
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that a freshly created filter reports the default values
     * (NEUTRAL) for both onMatch and onMismatch.
     */
    @Test
    public void testDefaultValues() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Verify that setOnMatch stores the supplied FilterReply and that the
     * corresponding getter returns the same value.
     */
    @Test
    public void testSetOnMatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be set to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
    }

    /**
     * Verify that setOnMismatch stores the supplied FilterReply and that the
     * corresponding getter returns the same value.
     */
    @Test
    public void testSetOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be set to DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Ensure that setting onMatch to null does not throw and that the getter
     * returns null. This is an edge‑case because the API does not forbid null.
     */
    @Test
    public void testSetOnMatchNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());
    }

    /**
     * Ensure that setting onMismatch to null does not throw and that the getter
     * returns null.
     */
    @Test
    public void testSetOnMismatchNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Verify that the two properties are independent – changing one does not
     * affect the other.
     */
    @Test
    public void testIndependenceBetweenMatchAndMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should remain ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should remain DENY", FilterReply.DENY, filter.getOnMismatch());

        // Change only onMatch and verify onMismatch stays unchanged
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals("onMatch should now be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("onMismatch should still be DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Verify that multiple successive calls overwrite the previous value
     * (last‑write wins semantics).
     */
    @Test
    public void testMultipleAssignments() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should reflect the last value set (ACCEPT)",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should reflect the last value set (DENY)",
                FilterReply.DENY, filter.getOnMismatch());
    }
}
