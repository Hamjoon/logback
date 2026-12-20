package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 *
 * The class under test is abstract, therefore a minimal concrete implementation
 * is provided inside the test file solely to instantiate the object and exercise
 * the public final methods defined in {@code AbstractMatcherFilter}.
 */
public class AbstractMatcherFilterTest {

    /**
     * Simple concrete subclass of {@link AbstractMatcherFilter} used only for testing
     * the behaviour of the abstract base class. The generic type is {@link String}
     * and the {@code decide} method returns {@link FilterReply#NEUTRAL} – the value
     * is irrelevant for the tests in this class.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            // Dummy implementation – not used in the current test suite.
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify the default values of {@code onMatch} and {@code onMismatch}
     * when a new filter instance is created.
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
     * Basic test for {@code setOnMatch} and {@code getOnMatch}.
     */
    @Test
    public void testSetAndGetOnMatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be set to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMatch());
    }

    /**
     * Basic test for {@code setOnMismatch} and {@code getOnMismatch}.
     */
    @Test
    public void testSetAndGetOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be set to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Edge‑case test: passing {@code null} to the setters.
     * The contract of the class does not forbid {@code null}, therefore the
     * implementation should store the {@code null} value without throwing.
     */
    @Test
    public void testSetOnMatchNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());
    }

    @Test
    public void testSetOnMismatchNull() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Verify that the setter methods are idempotent when called repeatedly with
     * the same value.
     */
    @Test
    public void testRepeatedSetSameValue() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("Repeated setting of the same value should keep ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        filter.setOnMismatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("Repeated setting of the same value should keep DENY",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Verify that the setter methods can be called in any order and that each
     * field is independent of the other.
     */
    @Test
    public void testInterleavedSetters() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals(FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch());
        assertEquals(FilterReply.DENY, filter.getOnMismatch());
    }
}
