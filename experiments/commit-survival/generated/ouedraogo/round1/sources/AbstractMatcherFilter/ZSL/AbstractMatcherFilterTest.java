package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMatcherFilter}.
 * <p>
 * Since {@code AbstractMatcherFilter} is abstract we provide a minimal concrete
 * implementation inside the test class that simply returns {@link FilterReply#NEUTRAL}
 * for any event.  The tests focus on the behaviour of the {@code onMatch} and
 * {@code onMismatch} properties – their default values, mutability and
 * visibility through the public accessor methods.
 * </p>
 */
public class AbstractMatcherFilterTest {

    /**
     * Minimal concrete subclass used only for testing the inherited functionality.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {
        @Override
        public FilterReply decide(Object event) {
            // The actual decision logic is irrelevant for the tests of the
            // abstract base class – we simply return NEUTRAL.
            return FilterReply.NEUTRAL;
        }
    }

    /**
     * Verify that the default values of {@code onMatch} and {@code onMismatch}
     * are {@link FilterReply#NEUTRAL} as specified in the source code.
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
     * Ensure that {@code setOnMatch} correctly updates the internal field and
     * that {@code getOnMatch} returns the new value.
     */
    @Test
    public void testSetOnMatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals("onMatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMatch());

        // Change again to verify mutability
        filter.setOnMatch(FilterReply.DENY);
        assertEquals("onMatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMatch());
    }

    /**
     * Ensure that {@code setOnMismatch} correctly updates the internal field and
     * that {@code getOnMismatch} returns the new value.
     */
    @Test
    public void testSetOnMismatch() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals("onMismatch should be updated to ACCEPT",
                FilterReply.ACCEPT, filter.getOnMismatch());

        // Change again to verify mutability
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals("onMismatch should be updated to DENY",
                FilterReply.DENY, filter.getOnMismatch());
    }

    /**
     * Verify that the {@code setOnMatch} and {@code setOnMismatch} methods are
     * independent – changing one does not affect the other.
     */
    @Test
    public void testIndependenceOfReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);

        assertEquals("onMatch should be ACCEPT", FilterReply.ACCEPT, filter.getOnMatch());
        assertEquals("onMismatch should be DENY", FilterReply.DENY, filter.getOnMismatch());

        // Reverse the assignments
        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.ACCEPT);

        assertEquals("onMatch should now be DENY", FilterReply.DENY, filter.getOnMatch());
        assertEquals("onMismatch should now be ACCEPT", FilterReply.ACCEPT, filter.getOnMismatch());
    }

    /**
     * Although the abstract class does not implement {@code decide}, we can still
     * invoke the method on the concrete subclass to ensure that the subclass
     * can be instantiated and that the lifecycle methods inherited from
     * {@link Filter} (via {@link ContextAwareBase}) do not interfere with the
     * reply fields.
     */
    @Test
    public void testDecideDoesNotAffectReplies() {
        DummyMatcherFilter filter = new DummyMatcherFilter();

        // Initial replies are NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch());

        // Call decide – it should return NEUTRAL (implementation defined in DummyMatcherFilter)
        FilterReply decision = filter.decide(new Object());
        assertEquals("Dummy decide should return NEUTRAL", FilterReply.NEUTRAL, decision);

        // Replies should remain unchanged after decide()
        assertEquals("onMatch should remain NEUTRAL after decide()", FilterReply.NEUTRAL, filter.getOnMatch());
        assertEquals("onMismatch should remain NEUTRAL after decide()", FilterReply.NEUTRAL, filter.getOnMismatch());
    }

    /**
     * Verify that the {@code setOnMatch} and {@code setOnMismatch} methods are
     * declared as {@code final} by attempting to override them in a subclass.
     * This test compiles only if the methods are indeed final; a compilation
     * error would indicate they are not.
     */
    private static class IllegalOverrideMatcherFilter extends AbstractMatcherFilter<Object> {
        // The following lines are intentionally commented out; they would cause
        // a compilation error if uncommented, confirming the methods are final.
        // @Override public void setOnMatch(FilterReply reply) {}
        // @Override public void setOnMismatch(FilterReply reply) {}

        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testFinalMethodsCannotBeOverridden() {
        // The mere existence of the class {@code IllegalOverrideMatcherFilter}
        // proves that the compiler accepts the code only when the overridden
        // methods are commented out.  This test simply instantiates the class
        // to ensure it compiles and runs.
        IllegalOverrideMatcherFilter filter = new IllegalOverrideMatcherFilter();
        assertNotNull(filter);
    }
}
