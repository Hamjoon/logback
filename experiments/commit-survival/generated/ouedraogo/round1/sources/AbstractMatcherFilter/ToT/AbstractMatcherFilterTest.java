package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * <p>This test suite validates the behaviour of the four public accessor
 * methods:
 * <ul>
 *   <li>{@code setOnMatch}</li>
 *   <li>{@code setOnMismatch}</li>
 *   <li>{@code getOnMatch}</li>
 *   <li>{@code getOnMismatch}</li>
 * </ul>
 *
 * <p>A minimal concrete subclass {@code DummyMatcherFilter} is provided
 * because {@code AbstractMatcherFilter} is abstract. The subclass implements
 * the required {@code decide(Object)} method with a trivial implementation
 * (always returns {@link FilterReply#NEUTRAL}). No other functionality of the
 * superclass is exercised – the tests focus solely on the state‑handling
 * performed by the accessor methods.</p>
 *
 * <p>Test cases cover:
 * <ul>
 *   <li>Default values (both replies should be {@link FilterReply#NEUTRAL}
 *       immediately after construction).</li>
 *   <li>Typical usage – setting each reply to a different enum constant and
 *       verifying that the getter returns the exact value that was set.</li>
 *   <li>Idempotence – calling a setter repeatedly overrides the previous value.</li>
 *   <li>Independence – changing {@code onMatch} does not affect {@code onMismatch}
 *       and vice‑versa.</li>
 *   <li>Null handling – the setters accept {@code null} (the API does not forbid
 *       it) and the getters return {@code null} accordingly.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; the concrete subclass is a
 * real object created via its public constructor, satisfying the requirement
 * to avoid mocking or subclassing library abstract classes/interfaces.</p>
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * for the purpose of testing the accessor methods.
     *
     * @param <E> the type of the event (Object is sufficient for these tests)
     */
    private static class DummyMatcherFilter<E> extends AbstractMatcherFilter<E> {
        @Override
        public FilterReply decide(E event) {
            // The decision logic is irrelevant for the accessor tests.
            return FilterReply.NEUTRAL;
        }
    }

    /** Helper to create a fresh filter instance for each test. */
    private DummyMatcherFilter<Object> newFilter() {
        return new DummyMatcherFilter<>();
    }

    /** Verify that the default values are NEUTRAL for both match and mismatch. */
    @Test
    public void defaultRepliesShouldBeNeutral() {
        DummyMatcherFilter<Object> filter = newFilter();

        assertEquals("Default onMatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("Default onMismatch should be NEUTRAL",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /** Typical usage: set distinct non‑null replies and verify getters. */
    @Test
    public void setAndGetNonNullReplies() {
        DummyMatcherFilter<Object> filter = newFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should return the value set via setOnMatch",
                FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should return the value set via setOnMismatch",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /** Setting a reply multiple times should replace the previous value. */
    @Test
    public void settersOverridePreviousValue() {
        DummyMatcherFilter<Object> filter = newFilter();

        // First assignment
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());

        // Override with a different value
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("Subsequent setOnMatch should overwrite the prior value",
                FilterReply.ACCEPT, filter.getOnMatch());

        // Same test for onMismatch
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals("Subsequent setOnMismatch should overwrite the prior value",
                FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /** Changing one reply must not affect the other reply. */
    @Test
    public void matchAndMismatchAreIndependent() {
        DummyMatcherFilter<Object> filter = newFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        // Change only onMatch
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals("Changing onMatch must not modify onMismatch",
                FilterReply.DENY, filter.getOnMismatch());

        // Change only onMismatch
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("Changing onMismatch must not modify onMatch",
                FilterReply.NEUTRAL, filter.getOnMatch());
    }

    /** The setters accept null; the getters should return null accordingly. */
    @Test
    public void settersAcceptNullValues() {
        DummyMatcherFilter<Object> filter = newFilter();

        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("getOnMatch should return null after setting null",
                filter.getOnMatch());
        assertNull("getOnMismatch should return null after setting null",
                filter.getOnMismatch());
    }
}
