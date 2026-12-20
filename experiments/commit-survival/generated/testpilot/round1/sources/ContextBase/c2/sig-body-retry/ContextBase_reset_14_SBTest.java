package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_SBTest {

    /**
     * A {@link ContextBase} subclass that exposes hooks for verification.
     */
    private static class TestContext extends ContextBase {
        boolean shutdownHookRemoved = false;
        /** Holds the mock that replaces the internal LifeCycleManager. */
        private final Object mockLifeCycleManager;

        TestContext() {
            try {
                // Replace the private LifeCycleManager instance with a Mockito mock.
                java.lang.reflect.Field f = ContextBase.class.getDeclaredField("lifeCycleManager");
                f.setAccessible(true);
                Class<?> lcClass = f.getType();                     // the real LifeCycleManager class
                mockLifeCycleManager = Mockito.mock(lcClass);       // create a mock of that class
                f.set(this, mockLifeCycleManager);                  // inject the mock
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected void removeShutdownHook() {
            // Record that the method was invoked.
            shutdownHookRemoved = true;
        }

        Object getMockLifeCycleManager() {
            return mockLifeCycleManager;
        }
    }

    @Test
    public void testReset() {
        // Arrange: create a context, populate it and verify initial state.
        TestContext ctx = new TestContext();
        ctx.putProperty("myKey", "myValue");
        Object myObj = new Object();
        ctx.putObject("myObj", myObj);

        assertEquals("myValue", ctx.getProperty("myKey"));
        assertSame(myObj, ctx.getObject("myObj"));
        assertFalse(ctx.shutdownHookRemoved);
        // No interactions with the mocked LifeCycleManager yet.
        assertTrue(Mockito.mockingDetails(ctx.getMockLifeCycleManager()).getInvocations().isEmpty());

        // Act: invoke reset.
        ctx.reset();

        // Assert: shutdown hook removal was attempted.
        assertTrue("removeShutdownHook should have been called", ctx.shutdownHookRemoved);

        // Assert: LifeCycleManager.reset() was called exactly once.
        long resetInvocations = Mockito.mockingDetails(ctx.getMockLifeCycleManager())
                .getInvocations()
                .stream()
                .filter(i -> i.getMethod().getName().equals("reset"))
                .count();
        assertEquals("LifeCycleManager.reset() should be called once", 1L, resetInvocations);

        // Assert: property and object maps are cleared.
        assertNull("Properties should be cleared after reset", ctx.getProperty("myKey"));
        assertNull("Objects should be cleared after reset", ctx.getObject("myObj"));
    }
}
