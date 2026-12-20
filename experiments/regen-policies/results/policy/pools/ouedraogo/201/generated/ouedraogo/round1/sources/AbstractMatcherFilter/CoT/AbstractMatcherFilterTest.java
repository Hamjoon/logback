package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * The class under test is abstract, therefore a minimal concrete subclass is created
 * inside the test suite to be able to instantiate it.
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * that simply returns {@link FilterReply#NEUTRAL} from {@code decide}.
     */
    private static class DummyFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that the default values for onMatch and onMismatch are {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDefaultReplies() {
        DummyFilter filter = new DummyFilter();
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Verify that {@code setOnMatch} correctly updates the onMatch value.
     */
    @Test
    public void testSetOnMatch() {
        DummyFilter filter = new DummyFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        // ensure onMismatch stays unchanged
        assertEquals("onMismatch should remain NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Verify that {@code setOnMismatch} correctly updates the onMismatch value.
     */
    @Test
    public void testSetOnMismatch() {
        DummyFilter filter = new DummyFilter();
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY", FilterReply.DENY, filter.getOnMismatch());

        // ensure onMatch stays unchanged
        assertEquals("onMatch should remain NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
    }

    /**
     * Verify that the two setters are independent – setting one does not affect the other.
     */
    @Test
    public void testSettersIndependence() {
        DummyFilter filter = new DummyFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should be ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should be DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Edge case: passing {@code null} to {@code setOnMatch} should store {@code null}
     * and the getter should return {@code null}.
     */
    @Test
    public void testSetOnMatchNull() {
        DummyFilter filter = new DummyFilter();
        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());
    }

    /**
     * Edge case: passing {@code null} to {@code setOnMismatch} should store {@code null}
     * and the getter should return {@code null}.
     */
    @Test
    public void testSetOnMismatchNull() {
        DummyFilter filter = new DummyFilter();
        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Verify that repeated calls to the setters overwrite previous values.
     */
    @Test
    public void testRepeatedSetCalls() {
        DummyFilter filter = new DummyFilter();

        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());
    }
}
