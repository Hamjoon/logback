package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_SDTest {

    /**
     * Utility that invokes a non‑public method on {@link ContextBase} and returns the result.
     */
    @SuppressWarnings("unchecked")
    private static <T> T invokeNonPublic(ContextBase ctx, String methodName) throws Exception {
        Method m = ContextBase.class.getDeclaredMethod(methodName);
        m.setAccessible(true);
        return (T) m.invoke(ctx);
    }

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate it with state
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();

        // put an object and a property
        String objKey = "myObject";
        Object myObject = new Object();
        ctx.putObject(objKey, myObject);
        ctx.putProperty("myProp", "myValue");

        // register a LifeCycle component (mock) – it must be stopped on reset
        LifeCycle mockLifeCycle = Mockito.mock(LifeCycle.class);
        ctx.register(mockLifeCycle);

        // add a configuration event listener (mock)
        ConfigurationEventListener mockConfigListener = Mockito.mock(ConfigurationEventListener.class);
        ctx.addConfigurationEventListener(mockConfigListener);

        // set a custom status manager
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        ctx.setStatusManager(mockStatusManager);

        // give the context a name
        ctx.setName("testContext");

        // ------------------------------------------------------------
        // Act – invoke reset()
        // ------------------------------------------------------------
        ctx.reset();

        // ------------------------------------------------------------
        // Assert – verify that all internal state has been cleared
        // ------------------------------------------------------------
        // objects and properties are removed
        assertNull("Object map should be cleared after reset", ctx.getObject(objKey));
        assertNull("Property map should be cleared after reset", ctx.getProperty("myProp"));

        // listeners are cleared (accessed via reflection because the method is protected)
        List<?> lifeCycleListeners = invokeNonPublic(ctx, "getCopyOfListenerList");
        assertTrue("LifeCycle listeners should be cleared after reset", lifeCycleListeners.isEmpty());

        // configuration listeners are cleared (also via reflection)
        List<?> configListeners = invokeNonPublic(ctx, "getCopyOfConfigurationEventListenerList");
        assertTrue("ConfigurationEventListeners should be cleared after reset", configListeners.isEmpty());

        // status manager is cleared
        assertNull("StatusManager should be cleared after reset", ctx.getStatusManager());

        // name is cleared
        assertNull("Context name should be cleared after reset", ctx.getName());

        // the registered LifeCycle component must have been stopped exactly once
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();

        // the configuration listener should not have been invoked by reset,
        // and no further interaction is expected
        Mockito.verifyNoMoreInteractions(mockConfigListener);
    }
}
