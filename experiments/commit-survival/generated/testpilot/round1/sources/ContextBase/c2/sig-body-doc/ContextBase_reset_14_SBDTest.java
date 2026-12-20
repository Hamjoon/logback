package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_SBDTest {

    /**
     * Verifies that {@code reset()} clears the property map, the object map,
     * removes the registered shutdown hook and delegates to the {@link LifeCycleManager}
     * to reset its state.
     */
    @Test
    public void testReset() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a ContextBase that uses a mocked LifeCycleManager
        // --------------------------------------------------------------------
        LifeCycleManager mockLifeCycleManager = Mockito.mock(LifeCycleManager.class);

        class TestContext extends ContextBase {
            private final LifeCycleManager lcm;

            TestContext(LifeCycleManager lcm) {
                this.lcm = lcm;
            }

            @Override
            public LifeCycleManager getLifeCycleManager() {
                return lcm;
            }
        }

        TestContext context = new TestContext(mockLifeCycleManager);

        // Populate property map and object map via public API
        context.putProperty("myProp", "myValue");
        Object myObj = new Object();
        context.putObject("myObj", myObj);

        // Install a dummy shutdown hook via reflection (avoid real Runtime registration)
        Thread dummyHook = new Thread(() -> {});
        Field shutdownHookField = ContextBase.class.getDeclaredField("shutdownHook");
        shutdownHookField.setAccessible(true);
        shutdownHookField.set(context, dummyHook);

        // --------------------------------------------------------------------
        // Act – invoke reset()
        // --------------------------------------------------------------------
        context.reset();

        // --------------------------------------------------------------------
        // Assert – internal state has been cleared
        // --------------------------------------------------------------------
        // property map cleared
        assertNull("Property should be cleared after reset", context.getProperty("myProp"));
        // object map cleared
        assertNull("Object should be cleared after reset", context.getObject("myObj"));
        // shutdown hook removed
        Object hookAfterReset = shutdownHookField.get(context);
        assertNull("Shutdown hook should be removed after reset", hookAfterReset);
        // LifeCycleManager#reset() invoked exactly once
        Mockito.verify(mockLifeCycleManager, Mockito.times(1)).reset();
    }
}
