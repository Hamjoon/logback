package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#reset()}.
 */
public class ContextBase_reset_14_SDTest {

    @Test
    public void testReset() {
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

        // listeners are cleared
        assertTrue("LifeCycle listeners should be cleared after reset",
                ctx.getCopyOfListenerList().isEmpty());

        // configuration listeners are cleared
        assertTrue("ConfigurationEventListeners should be cleared after reset",
                ctx.getCopyOfConfigurationEventListenerList().isEmpty());

        // status manager is cleared
        assertNull("StatusManager should be cleared after reset", ctx.getStatusManager());

        // name is cleared
        assertNull("Context name should be cleared after reset", ctx.getName());

        // the registered LifeCycle component must have been stopped exactly once
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();

        // the configuration listener should not have been invoked by reset,
        // but we can still assert that it remains registered (it is cleared, not called)
        // No further interaction is expected
        Mockito.verifyNoMoreInteractions(mockConfigListener);
    }
}
