package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * <p>The class under test is abstract, therefore a minimal concrete
 * implementation is provided inside the test suite.  The implementation
 * supplies a trivial {@code decide} method because the abstract class
 * does not define any behaviour for it – the tests focus solely on the
 * {@code onMatch}/{@code onMismatch} handling logic.</p>
 *
 * <p>The test cases cover:</p>
 * <ul>
 *   <li>Default values of {@code onMatch} and {@code onMismatch}.</li>
 *   <li>Setting each {@link FilterReply} constant and retrieving it.</li>
 *   <li>Accepting {@code null} values (the class does not guard against them).</li>
 * </ul>
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete subclass needed to instantiate the abstract class.
     * The {@code decide} method simply returns {@link FilterReply#NEUTRAL}
     * because the behaviour of {@code decide} is irrelevant for the
     * properties being tested.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // No matching logic needed for these tests.
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that a newly created filter reports the default
     * {@link FilterReply#NEUTRAL} for both match and mismatch.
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
     * Set each possible {@link FilterReply} value for both match and mismatch
     * and ensure the getter returns the exact same instance.
     */
    @Test
    public void testSetAndGetReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // Test all enum constants for onMatch
        for (FilterReply reply : FilterReply.values()) {
            filter.setOnMatch(reply);
            assertEquals("onMatch getter should return the value just set",
                    reply, filter.getOnMatch());
        }

        // Test all enum constants for onMismatch
        for (FilterReply reply : FilterReply.values()) {
            filter.setOnMismatch(reply);
            assertEquals("onMismatch getter should return the value just set",
                    reply, filter.getOnMismatch());
        }
    }

    /**
     * The implementation does not perform null‑checks, so passing {@code null}
     * should simply store the null reference. This test confirms that
     * behaviour (and guards against future defensive checks that could
     * change the contract unintentionally).
     */
    @Test
    public void testSetNullReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(null);
        filter.setOnMismatch(null);

        assertNull("onMatch should be null after setting null", filter.getOnMatch());
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }
}
