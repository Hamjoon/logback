package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextBase_reset_14_SDTest {

    @Test
    public void testReset() {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate it with state
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // put an arbitrary object and a property
        Object storedObject = new Object();
        context.putObject("myObj", storedObject);
        context.putProperty("myProp", "myValue");

        // register a LifeCycle component – we will verify that it is stopped
        LifeCycle mockLifeCycle = mock(LifeCycle.class);
        context.register(mockLifeCycle);

        // add a configuration listener – we will verify that it receives events
        // before reset but not after reset
        ConfigurationEventListener mockListener = mock(ConfigurationEventListener.class);
        context.addListener(mockListener);

        // fire an event to make sure the listener is wired correctly
        ConfigurationEvent beforeStart = new ConfigurationEvent(this, ConfigurationEvent.BEFORE_START);
        context.fireConfigurationEvent(beforeStart);
        verify(mockListener, times(1)).onConfigurationEvent(beforeStart);

        // ------------------------------------------------------------
        // Act – reset the context
        // ------------------------------------------------------------
        context.reset();

        // ------------------------------------------------------------
        // Assert – verify that all state has been cleared
        // ------------------------------------------------------------
        // objects and properties are cleared
        assertNull("Object map should be cleared after reset", context.getObject("myObj"));
        assertNull("Property map should be cleared after reset", context.getProperty("myProp"));

        // LifeCycle component should have been stopped exactly once
        verify(mockLifeCycle, times(1)).stop();

        // Listener should no longer receive events
        ConfigurationEvent afterReset = new ConfigurationEvent(this, ConfigurationEvent.AFTER_STOP);
        context.fireConfigurationEvent(afterReset);
        // still only the first invocation should be recorded
        verify(mockListener, times(1)).onConfigurationEvent(any(ConfigurationEvent.class));
    }
}
