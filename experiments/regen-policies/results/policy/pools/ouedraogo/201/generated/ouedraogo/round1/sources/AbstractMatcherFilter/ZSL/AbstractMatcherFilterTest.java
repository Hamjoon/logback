package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * <p>
 * A minimal concrete subclass {@code SimpleStringMatcherFilter} is defined inside the test
 * file. It returns {@code onMatch} when the supplied event string equals the literal
 * {@code "match"} and {@code onMismatch} otherwise. This allows us to verify that the
 * {@code onMatch} and {@code onMismatch} properties are correctly stored and used
 * by subclasses.
 * </p>
 */
public class AbstractMatcherFilterTest {

    /**
     * Simple concrete implementation of {@link AbstractMatcherFilter} for testing purposes.
     */
    private static class SimpleStringMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            // Return the appropriate reply based on the content of the event string.
            return "match".equals(event) ? getOnMatch() : getOnMismatch();
        }
    }

    /**
     * Verify that a newly created filter reports the default {@code onMatch}
     * and {@code onMismatch} values (both {@link FilterReply#NEUTRAL}).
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
     * Verify that {@code setOnMatch} and {@code setOnMismatch} correctly store
     * the supplied {@link FilterReply} values and that the corresponding getters
     * return the same instances.
     */
    @Test
    public void testSetAndGetReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        // Change both properties to non‑default values.
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should be set to ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should be set to DENY", FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Verify that the filter correctly uses the stored replies when {@code decide}
     * is invoked. The test covers both the matching and non‑matching paths.
     */
    @Test
    public void testDecideUsesConfiguredReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        // Configure distinct replies for match / mismatch.
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // Matching event should cause ACCEPT.
        FilterReply replyForMatch = filter.decide("match");
        assertEquals("Matching event should return onMatch (ACCEPT)",
                FilterReply.ACCEPT, replyForMatch);

        // Any other string should cause DENY.
        FilterReply replyForNonMatch = filter.decide("something else");
        assertEquals("Non‑matching event should return onMismatch (DENY)",
                FilterReply.DENY, replyForNonMatch);
    }

    /**
     * Verify that {@code setOnMatch} and {@code setOnMismatch} accept {@code null}
     * values without throwing an exception (the class does not guard against nulls).
     * Subsequent getters should return {@code null}.
     */
    @Test
    public void testSetNullReplies() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("onMatch should be null after setting null", filter.getOnMatch());
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());

        // The decide method will now return null for any input.
        assertNull("decide should return null when onMatch is null and event matches",
                filter.decide("match"));
        assertNull("decide should return null when onMismatch is null and event does not match",
                filter.decide("other"));
    }

    /**
     * Verify that the filter can be started and stopped via the {@link Filter}
     * lifecycle methods inherited from {@link ContextAwareBase}. Although the
     * concrete implementation of {@code start}/{@code stop} is not part of
     * {@code AbstractMatcherFilter}, the test ensures the object can be used
     * as a {@link Filter} without throwing exceptions.
     */
    @Test
    public void testLifecycleMethodsDoNotThrow() {
        SimpleStringMatcherFilter filter = new SimpleStringMatcherFilter();

        // The base class provides default (no‑op) implementations; they should not throw.
        filter.start();
        assertTrue("isStarted should return false by default (no start logic)", !filter.isStarted());

        filter.stop();
        // No assertion needed; the call must complete without exception.
    }
}
