package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of the abstract class to allow instantiation.
     */
    private static class ConcreteMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // Simple deterministic implementation; not used in these tests.
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Test that the default values of onMatch and onMismatch are NEUTRAL.
     */
    @Test
    public void testDefaultReplies() {
        ConcreteMatcherFilter filter = new ConcreteMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Test basic setter and getter functionality for onMatch.
     */
    @Test
    public void testSetAndGetOnMatch() {
        ConcreteMatcherFilter filter = new ConcreteMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be set to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be set to DENY", FilterReply.DENY, filter.getOnMatch());

        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals("onMatch should be set back to NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
    }

    /**
     * Test basic setter and getter functionality for onMismatch.
     */
    @Test
    public void testSetAndGetOnMismatch() {
        ConcreteMatcherFilter filter = new ConcreteMatcherFilter();

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be set to ACCEPT", FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be set to DENY", FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("onMismatch should be set back to NEUTRAL", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Edge‑case test: passing {@code null} to the setters.
     * The class does not guard against null, so the getters should return null after such a call.
     */
    @Test
    public void testSetNullReplies() {
        ConcreteMatcherFilter filter = new ConcreteMatcherFilter();

        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());

        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Verify that the setters do not interfere with each other.
     * Changing one does not affect the other.
     */
    @Test
    public void testIndependenceOfSetters() {
        ConcreteMatcherFilter filter = new ConcreteMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should remain ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should remain DENY", FilterReply.DENY, filter.getOnMismatch());

        // Change only onMatch and verify onMismatch stays unchanged
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals("onMatch should be updated to NEUTRAL", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("onMismatch should still be DENY", FilterReply.DENY, filter.getOnMismatch());
    }
}
