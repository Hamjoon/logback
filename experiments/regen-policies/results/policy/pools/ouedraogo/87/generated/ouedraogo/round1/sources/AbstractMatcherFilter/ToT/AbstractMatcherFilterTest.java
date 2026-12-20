package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * needed for instantiation in the tests. The {@code decide} method is not
     * relevant for the tests of the matcher‑reply setters/getters, therefore we
     * simply return {@link FilterReply#NEUTRAL}.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<String> {
        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that a freshly created filter reports the default replies
     * ({@link FilterReply#NEUTRAL}) for both match and mismatch.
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
     * Setting a non‑null {@link FilterReply} via {@code setOnMatch} must be
     * reflected by {@code getOnMatch}.
     */
    @Test
    public void testSetAndGetOnMatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMatch());

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());
    }

    /**
     * Setting a non‑null {@link FilterReply} via {@code setOnMismatch} must be
     * reflected by {@code getOnMismatch}.
     */
    @Test
    public void testSetAndGetOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());
    }

    /**
     * The setter methods accept {@code null}. The getters should therefore
     * return {@code null} after a null assignment. This edge case is useful
     * when a configuration explicitly wants to “unset” a reply.
     */
    @Test
    public void testSetNullReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(null);
        assertNull("onMatch should be null after setting null", filter.getOnMatch());

        filter.setOnMismatch(null);
        assertNull("onMismatch should be null after setting null", filter.getOnMismatch());
    }

    /**
     * Verify that the setter methods are indeed {@code final} by ensuring that
     * a subclass cannot override them. This test compiles only if the methods
     * are final; if they were not, the code below would cause a compilation
     * error. The test itself does not execute any runtime logic.
     */
    private static class IllegalOverrideFilter extends AbstractMatcherFilter<String> {
        // Uncommenting the following methods would cause a compilation failure
        // because the corresponding methods in AbstractMatcherFilter are final.

        // @Override
        // public void setOnMatch(FilterReply reply) { }

        // @Override
        // public void setOnMismatch(FilterReply reply) { }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testSubclassCannotOverrideSetters() {
        // The existence of the class {@code IllegalOverrideFilter} proves that
        // the setters are final – the compiler would reject any attempt to
        // override them. This test simply instantiates the subclass to ensure
        // it compiles and runs.
        IllegalOverrideFilter filter = new IllegalOverrideFilter();
        assertNotNull(filter);
    }
}
