package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_15_SBTest {

    /**
     * A concrete {@link ContextBase} that allows us to observe the side‑effects of {@code reset()}.
     */
    private static class TestContext extends ContextBase {
        private final LifeCycleManager mockLifeCycleManager;
        private boolean shutdownHookRemoved = false;

        TestContext(LifeCycleManager mockLifeCycleManager) {
            this.mockLifeCycleManager = mockLifeCycleManager;
        }

        @Override
        protected void removeShutdownHook() {
            // Record that the method was invoked instead of actually removing a hook.
            shutdownHookRemoved = true;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return mockLifeCycleManager;
        }

        boolean isShutdownHookRemoved() {
            return shutdownHookRemoved;
        }

        java.util.Map<String, String> getPropertyMap() {
            return propertyMap;
        }

        java.util.Map<String, Object> getObjectMap() {
            return objectMap;
        }
    }

    @Test
    public void testReset() {
        // Arrange: create a mock LifeCycleManager and a ContextBase instance that uses it.
        LifeCycleManager mockManager = Mockito.mock(LifeCycleManager.class);
        TestContext ctx = new TestContext(mockManager);

        // Populate the context with a property and an object.
        ctx.putProperty("testKey", "testValue");
        ctx.putObject("objKey", new Object());

        assertFalse("propertyMap should contain entries before reset", ctx.getPropertyMap().isEmpty());
        assertFalse("objectMap should contain entries before reset", ctx.getObjectMap().isEmpty());

        // Act: invoke reset().
        ctx.reset();

        // Assert: shutdown hook removal was attempted.
        assertTrue("removeShutdownHook should have been called", ctx.isShutdownHookRemoved());

        // Assert: LifeCycleManager.reset() was delegated to.
        Mockito.verify(mockManager, Mockito.times(1)).reset();

        // Assert: both maps are cleared.
        assertTrue("propertyMap should be empty after reset", ctx.getPropertyMap().isEmpty());
        assertTrue("objectMap should be empty after reset", ctx.getObjectMap().isEmpty());
    }
}
