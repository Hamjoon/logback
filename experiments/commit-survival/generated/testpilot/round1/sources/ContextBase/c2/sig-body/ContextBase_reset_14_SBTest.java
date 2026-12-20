package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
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
        final LifeCycleManager mockLifeCycleManager = Mockito.mock(LifeCycleManager.class);

        @Override
        protected void removeShutdownHook() {
            // Record that the method was invoked.
            shutdownHookRemoved = true;
        }

        @Override
        public LifeCycleManager getLifeCycleManager() {
            // Return the mock so we can verify that its reset() method is called.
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
        Mockito.verifyNoInteractions(ctx.mockLifeCycleManager);

        // Act: invoke reset.
        ctx.reset();

        // Assert: shutdown hook removal was attempted.
        assertTrue("removeShutdownHook should have been called", ctx.shutdownHookRemoved);

        // Assert: LifeCycleManager.reset() was called exactly once.
        Mockito.verify(ctx.mockLifeCycleManager, Mockito.times(1)).reset();

        // Assert: property and object maps are cleared.
        assertNull("Properties should be cleared after reset", ctx.getProperty("myKey"));
        assertNull("Objects should be cleared after reset", ctx.getObject("myObj"));
    }
}
