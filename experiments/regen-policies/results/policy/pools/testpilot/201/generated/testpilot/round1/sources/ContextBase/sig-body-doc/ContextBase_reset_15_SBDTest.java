package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextBase_reset_15_SBDTest {

    @Test
    public void testReset() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a ContextBase and populate it with state
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // a property
        context.putProperty("myProp", "myValue");
        assertEquals("myValue", context.getProperty("myProp"));

        // an object
        Object myObj = new Object();
        context.putObject("myObj", myObj);
        assertSame(myObj, context.getObject("myObj"));

        // a shutdown hook
        Thread hook = new Thread(() -> { /* no‑op */ });
        context.addShutdownHook(hook);

        // a LifeCycle component (mocked so we can verify stop() is called)
        LifeCycle lcMock = Mockito.mock(LifeCycle.class);
        context.register(lcMock);

        // ------------------------------------------------------------
        // Act – invoke reset()
        // ------------------------------------------------------------
        context.reset();

        // ------------------------------------------------------------
        // Assert – internal state must be cleared
        // ------------------------------------------------------------
        // 1. property map cleared
        assertNull("property should be cleared after reset", context.getProperty("myProp"));

        // 2. object map cleared
        assertNull("object should be cleared after reset", context.getObject("myObj"));

        // 3. shutdown hook removed (private field 'shutdownHook' must be null)
        Field shutdownHookField = ContextBase.class.getDeclaredField("shutdownHook");
        shutdownHookField.setAccessible(true);
        Object shutdownHookValue = shutdownHookField.get(context);
        assertNull("shutdownHook field should be null after reset", shutdownHookValue);

        // 4. LifeCycle components are stopped and cleared
        //    LifeCycleManager.reset() stops each registered component.
        Mockito.verify(lcMock, Mockito.times(1)).stop();
        //    After reset the component should no longer be registered.
        //    The LifeCycleManager does not expose a public query, but we can
        //    attempt to start it again via the context – it should not be
        //    started automatically, so we just ensure no further interactions.
        Mockito.verifyNoMoreInteractions(lcMock);
    }
}
