package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractMatcherFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API of {@code AbstractMatcherFilter} (setters / getters).</li>
 *   <li>Default state after construction.</li>
 *   <li>Behaviour when {@code null} is supplied.</li>
 *   <li>Interaction with a minimal concrete subclass (the {@code decide} method).</li>
 *   <li>Lifecycle methods inherited from {@link Filter} – they must be callable without
 *       throwing an exception.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a tiny concrete implementation of the
 * abstract class is created inside the test file.
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation used only for exercising the inherited
     * {@code decide(E)} method.  It returns {@code getOnMatch()} when the supplied
     * event equals the string {@code "match"}; otherwise it returns {@code getOnMismatch()}.
     */
    private static class SimpleStringMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            if ("match".equals(event)) {
                return getOnMatch();
            } else {
                return getOnMismatch();
            }
        }
    }

    /**
     * Verify that a newly instantiated filter reports the default replies
     * (both {@code NEUTRAL}) as defined in the source code.
     */
    @Test
    public void testDefaultReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Simple setter / getter test for {@code setOnMatch}/{@code getOnMatch}.
     */
    @Test
    public void testSetOnMatch() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());
    }

    /**
     * Simple setter / getter test for {@code setOnMismatch}/{@code getOnMismatch}.
     */
    @Test
    public void testSetOnMismatch() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Edge case – the API does not forbid {@code null}. The filter should store
     * the {@code null} value and return it unchanged.
     */
    @Test
    public void testSetNullReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        filter.setOnMatch(null);
        filter.setOnMismatch(null);
        assertNull("onMatch should be null after setting null",
                filter.getOnMatch());
        assertNull("onMismatch should be null after setting null",
                filter.getOnMismatch());
    }

    /**
     * Verify that the concrete {@code decide} implementation respects the
     * current values of {@code onMatch} and {@code onMismatch}.
     */
    @Test
    public void testDecideRespectsReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        // configure distinct replies
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // matching event → onMatch
        assertEquals("Event \"match\" should yield onMatch (ACCEPT)",
                FilterReply.ACCEPT, filter.decide("match"));

        // non‑matching event → onMismatch
        assertEquals("Event \"other\" should yield onMismatch (DENY)",
                FilterReply.DENY, filter.decide("other"));
    }

    /**
     * Edge case – when {@code null} replies are configured, {@code decide}
     * should simply return {@code null}. This validates that no hidden
     * NPE‑guards are present in the abstract class.
     */
    @Test
    public void testDecideWithNullReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("Decide should return null for matching event when onMatch is null",
                filter.decide("match"));
        assertNull("Decide should return null for non‑matching event when onMismatch is null",
                filter.decide("something else"));
    }

    /**
     * The lifecycle methods are inherited from {@link Filter}.  The contract
     * only requires that they can be called; the base implementation in Logback
     * does not throw.  The test ensures they are callable without exception.
     */
    @Test
    public void testLifecycleMethodsDoNotThrow() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        // start / stop should not throw; isStarted is defined by the base class
        // (its exact semantics are not part of this test).
        try {
            filter.start();
            filter.stop();
        } catch (Exception e) {
            fail("Lifecycle methods should not throw any exception, but got: " + e);
        }
    }

    /**
     * Verify that the name property (inherited from {@link Filter}) works
     * correctly – setting and getting a name should be consistent.
     */
    @Test
    public void testNameProperty() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();
        String testName = "myTestFilter";

        filter.setName(testName);
        assertEquals("Filter name should be stored and returned correctly",
                testName, filter.getName());
    }
}
