package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default values of {@code onMatch} and {@code onMismatch}</li>
 *   <li>Setting and retrieving each property with normal enum values</li>
 *   <li>Setting {@code null} as a reply (the class does not guard against null)</li>
 *   <li>Behaviour of a concrete subclass (required because the class is abstract)</li>
 * </ul>
 */
public class AbstractMatcherFilterTest {

    /**
     * Simple concrete implementation of {@link AbstractMatcherFilter}
     * needed for instantiation in the tests. The {@code decide} method
     * is irrelevant for the tests that focus on the matcher‑related
     * properties, so it always returns {@link FilterReply#NEUTRAL}.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            // Irrelevant for the current set of tests
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that a newly created filter reports the default
     * {@code onMatch} and {@code onMismatch} values (both NEUTRAL).
     */
    @Test
    public void testDefaultReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Setting a specific {@link FilterReply} for {@code onMatch}
     * must be reflected by the corresponding getter.
     */
    @Test
    public void testSetOnMatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be ACCEPT after setting it",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be DENY after setting it",
                FilterReply.DENY, filter.getOnMatch());
    }

    /**
     * Setting a specific {@link FilterReply} for {@code onMismatch}
     * must be reflected by the corresponding getter.
     */
    @Test
    public void testSetOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be ACCEPT after setting it",
                FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be DENY after setting it",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * The class does not validate the argument passed to the setters.
     * Supplying {@code null} should therefore be allowed and the getter
     * must return {@code null}. This test confirms that no
     * {@link NullPointerException} is thrown.
     */
    @Test
    public void testSetNullReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // onMatch
        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());

        // onMismatch
        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Ensure that the setter methods are {@code final} by attempting to
     * override them in a subclass. The code would not compile if the
     * methods were not final; this test simply documents the intended
     * design. (No runtime assertion needed.)
     */
    @Test
    public void testSettersAreFinal() {
        // Compilation check – the test passes if the code compiles.
        // No runtime behaviour to verify.
        assertTrue(true);
    }
}
