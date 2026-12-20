package ch.qos.logback.core.filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link Filter}.
 * Covers lifecycle handling, name handling and basic subclass behaviour.
 */
public class FilterTest {

    /**
     * A minimal concrete implementation of {@link Filter} for testing purposes.
     * It decides based on the content of the supplied {@link String}.
     */
    private static class TestStringFilter extends Filter<String> {
        @Override
        public FilterReply decide(String event) {
            if (event == null) {
                return FilterReply.NEUTRAL;
            }
            switch (event) {
                case "accept":
                    return FilterReply.ACCEPT;
                case "deny":
                    return FilterReply.DENY;
                default:
                    return FilterReply.NEUTRAL;
            }
        }
    }

    @Test
    public void testDefaultLifecycleState() {
        Filter<String> filter = new TestStringFilter();
        // By default a filter is not started
        assertFalse("Filter should not be started before start() is called", filter.isStarted());
    }

    @Test
    public void testStartAndStopLifecycle() {
        Filter<String> filter = new TestStringFilter();

        // Start the filter and verify state
        filter.start();
        assertTrue("Filter should be started after start()", filter.isStarted());

        // Starting again should leave it started (idempotent)
        filter.start();
        assertTrue("Filter should remain started after a second start()", filter.isStarted());

        // Stop the filter and verify state
        filter.stop();
        assertFalse("Filter should not be started after stop()", filter.isStarted());

        // Stopping again should stay stopped (idempotent)
        filter.stop();
        assertFalse("Filter should remain stopped after a second stop()", filter.isStarted());
    }

    @Test
    public void testNameGetterAndSetter() {
        Filter<String> filter = new TestStringFilter();

        // Initially name is null
        assertNull("Name should be null initially", filter.getName());

        // Set a regular name
        filter.setName("MyFilter");
        assertEquals("Name should be set correctly", "MyFilter", filter.getName());

        // Change to another name
        filter.setName("AnotherName");
        assertEquals("Name should be updated correctly", "AnotherName", filter.getName());

        // Set to empty string
        filter.setName("");
        assertEquals("Empty string should be accepted as a name", "", filter.getName());

        // Set to null again
        filter.setName(null);
        assertNull("Name should be null after setting null", filter.getName());
    }

    @Test
    public void testDecideLogic() {
        TestStringFilter filter = new TestStringFilter();

        // Accepted case
        assertEquals("Event \"accept\" should be ACCEPT",
                FilterReply.ACCEPT, filter.decide("accept"));

        // Denied case
        assertEquals("Event \"deny\" should be DENY",
                FilterReply.DENY, filter.decide("deny"));

        // Neutral for other strings
        assertEquals("Event \"maybe\" should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide("maybe"));

        // Null event should be treated as NEUTRAL
        assertEquals("Null event should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(null));
    }

    @Test
    public void testContextAwareBehaviour() {
        TestStringFilter filter = new TestStringFilter();

        // Create a mock Context (allowed by the task description)
        Context mockContext = Mockito.mock(Context.class);
        filter.setContext(mockContext);

        // Verify that the context is stored and returned correctly
        assertSame("Context set via setContext should be returned by getContext",
                mockContext, filter.getContext());

        // The underlying ContextAwareBase stores the declared origin; we can
        // retrieve it via the protected getDeclaredOrigin() method using reflection.
        // This is not required for functional testing, but demonstrates that the
        // filter really inherits from ContextAwareBase.
        try {
            java.lang.reflect.Method m = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
            m.setAccessible(true);
            Object origin = m.invoke(filter);
            // The declared origin for a freshly created filter should be the filter itself
            assertThat("Declared origin should be the filter instance", origin, sameInstance(filter));
        } catch (Exception e) {
            fail("Reflection on ContextAwareBase failed: " + e);
        }
    }

    @Test
    public void testImplementsLifeCycleInterface() {
        Filter<String> filter = new TestStringFilter();

        // Verify that the filter is an instance of LifeCycle
        assertTrue("Filter should implement LifeCycle", filter instanceof LifeCycle);

        // Cast and use LifeCycle methods
        LifeCycle lc = (LifeCycle) filter;
        assertFalse("Initially not started", lc.isStarted());

        lc.start();
        assertTrue("After start() via LifeCycle, should be started", lc.isStarted());

        lc.stop();
        assertFalse("After stop() via LifeCycle, should not be started", lc.isStarted());
    }
}
