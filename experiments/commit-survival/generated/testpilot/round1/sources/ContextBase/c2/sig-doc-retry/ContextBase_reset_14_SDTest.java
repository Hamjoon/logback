package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextListener;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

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

        // add a context listener – we will verify that it receives events
        // before reset but not after reset
        ContextListener mockListener = mock(ContextListener.class);
        context.addListener(mockListener);

        // fire a start event to make sure the listener is wired correctly
        context.start();
        verify(mockListener, times(1)).onStart(context);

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
        context.start(); // this would normally trigger onStart again
        // still only the first invocation should be recorded
        verify(mockListener, times(1)).onStart(any());
    }
}
