package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FilterAttachableImpl}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical usage of all public methods.</li>
 *   <li>Edge cases such as an empty filter chain.</li>
 *   <li>Behaviour when filters return different {@link FilterReply}s.</li>
 *   <li>Correct ordering and independence of the returned copy list.</li>
 *   <li>Early exit semantics of {@code getFilterChainDecision}.</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete {@link Filter}
 * subclasses are defined locally for the purpose of the tests.
 */
public class FilterAttachableImplTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete Filter implementations used by the tests.
     * --------------------------------------------------------------------- */

    /** A filter that always returns the reply supplied at construction time. */
    private static class ConstantFilter extends Filter<String> {
        private final FilterReply reply;

        ConstantFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            return reply;
        }
    }

    /** A filter that records whether its {@code decide} method has been invoked. */
    private static class RecordingFilter extends Filter<String> {
        private boolean called = false;
        private final FilterReply reply;

        RecordingFilter(FilterReply reply) {
            this.reply = reply;
        }

        @Override
        public FilterReply decide(String event) {
            called = true;
            return reply;
        }

        boolean wasCalled() {
            return called;
        }

        void reset() {
            called = false;
        }
    }

    /* --------------------------------------------------------------------- *
     * Test cases for addFilter / getCopyOfAttachedFiltersList
     * --------------------------------------------------------------------- */

    @Test
    public void testAddFilterAndCopyListOrder() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        ConstantFilter f1 = new ConstantFilter(FilterReply.NEUTRAL);
        ConstantFilter f2 = new ConstantFilter(FilterReply.ACCEPT);
        ConstantFilter f3 = new ConstantFilter(FilterReply.DENY);

        attachable.addFilter(f1);
        attachable.addFilter(f2);
        attachable.addFilter(f3);

        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();

        // Verify size and order
        assertEquals(3, copy.size());
        assertSame(f1, copy.get(0));
        assertSame(f2, copy.get(1));
        assertSame(f3, copy.get(2));

        // Modifying the returned list must NOT affect the internal list
        copy.remove(0);
        assertEquals(3, attachable.getCopyOfAttachedFiltersList().size());
    }

    /* --------------------------------------------------------------------- *
     * Test cases for clearAllFilters
     * --------------------------------------------------------------------- */

    @Test
    public void testClearAllFiltersEmptiesChain() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new ConstantFilter(FilterReply.ACCEPT));
        attachable.addFilter(new ConstantFilter(FilterReply.DENY));

        assertFalse(attachable.getCopyOfAttachedFiltersList().isEmpty());

        attachable.clearAllFilters();

        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty());

        // After clearing, decision must be NEUTRAL (no filters)
        FilterReply decision = attachable.getFilterChainDecision("any event");
        assertEquals(FilterReply.NEUTRAL, decision);
    }

    /* --------------------------------------------------------------------- *
     * Test cases for getFilterChainDecision – empty chain
     * --------------------------------------------------------------------- */

    @Test
    public void testDecisionWithNoFiltersReturnsNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        FilterReply result = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, result);
    }

    /* --------------------------------------------------------------------- *
     * Test cases for getFilterChainDecision – all NEUTRAL
     * --------------------------------------------------------------------- */

    @Test
    public void testAllNeutralFiltersYieldNeutral() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));

        FilterReply result = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.NEUTRAL, result);
    }

    /* --------------------------------------------------------------------- *
     * Test cases for early exit on ACCEPT
     * --------------------------------------------------------------------- */

    @Test
    public void testAcceptStopsFurtherEvaluation() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        RecordingFilter first  = new RecordingFilter(FilterReply.ACCEPT);
        RecordingFilter second = new RecordingFilter(FilterReply.DENY); // should NOT be called

        attachable.addFilter(first);
        attachable.addFilter(second);

        FilterReply result = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, result);
        assertTrue(first.wasCalled());
        assertFalse(second.wasCalled());
    }

    /* --------------------------------------------------------------------- *
     * Test cases for early exit on DENY
     * --------------------------------------------------------------------- */

    @Test
    public void testDenyStopsFurtherEvaluation() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        RecordingFilter first  = new RecordingFilter(FilterReply.NEUTRAL);
        RecordingFilter second = new RecordingFilter(FilterReply.DENY);
        RecordingFilter third  = new RecordingFilter(FilterReply.ACCEPT); // should NOT be called

        attachable.addFilter(first);
        attachable.addFilter(second);
        attachable.addFilter(third);

        FilterReply result = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.DENY, result);
        assertTrue(first.wasCalled());
        assertTrue(second.wasCalled());
        assertFalse(third.wasCalled());
    }

    /* --------------------------------------------------------------------- *
     * Test case for mixed replies – ensure first decisive reply wins
     * --------------------------------------------------------------------- */

    @Test
    public void testFirstDecisiveReplyWinsRegardlessOfLaterFilters() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        // First filter returns NEUTRAL, second returns ACCEPT, third returns DENY
        // The ACCEPT should be the final decision; DENY must never be consulted.
        RecordingFilter neutral = new RecordingFilter(FilterReply.NEUTRAL);
        RecordingFilter accept  = new RecordingFilter(FilterReply.ACCEPT);
        RecordingFilter deny    = new RecordingFilter(FilterReply.DENY);

        attachable.addFilter(neutral);
        attachable.addFilter(accept);
        attachable.addFilter(deny);

        FilterReply result = attachable.getFilterChainDecision("event");
        assertEquals(FilterReply.ACCEPT, result);
        assertTrue(neutral.wasCalled());
        assertTrue(accept.wasCalled());
        assertFalse(deny.wasCalled());
    }

    /* --------------------------------------------------------------------- *
     * Test case: adding a null filter – verify that NPE is thrown when decision is evaluated.
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddNullFilterLeadsToNPEOnDecision() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(null);          // allowed by the implementation
        // The next call will attempt to invoke decide() on a null entry.
        attachable.getFilterChainDecision("event");
    }

    /* --------------------------------------------------------------------- *
     * Test case: verify that the internal COWArrayList correctly reflects size after operations.
     * --------------------------------------------------------------------- */

    @Test
    public void testInternalListSizeMatchesPublicViews() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();

        assertEquals(0, attachable.getCopyOfAttachedFiltersList().size());

        attachable.addFilter(new ConstantFilter(FilterReply.NEUTRAL));
        assertEquals(1, attachable.getCopyOfAttachedFiltersList().size());

        attachable.addFilter(new ConstantFilter(FilterReply.ACCEPT));
        assertEquals(2, attachable.getCopyOfAttachedFiltersList().size());

        attachable.clearAllFilters();
        assertEquals(0, attachable.getCopyOfAttachedFiltersList().size());
    }
}
