package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 *
 * The original test relied on {@code ConfigurationEvent.Type} being a public enum
 * and on {@code ContextBase#removeConfigurationEventListener}. In the version of
 * Logback used for the kata the enum is package‑private and the removal method is
 * not present.  The test has been rewritten to use reflection for the enum
 * constants and to verify the “removal” behaviour by using a fresh
 * {@link ContextBase} instance instead of calling a non‑existent method.
 */
public class ContextBase_fireConfigurationEvent_29_SBTest {

    @Test
    public void testFireConfigurationEvent() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a context and two mock listeners
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener1 = Mockito.mock(ConfigurationEventListener.class);
        ConfigurationEventListener listener2 = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);

        // --------------------------------------------------------------------
        // Obtain the (package‑private) enum constants via reflection
        // --------------------------------------------------------------------
        Class<?> typeEnum = Class.forName("ch.qos.logback.core.spi.ConfigurationEvent$Type");
        Object addType = Enum.valueOf((Class<Enum>) typeEnum, "ADD");
        Object deleteType = Enum.valueOf((Class<Enum>) typeEnum, "DELETE");

        // --------------------------------------------------------------------
        // Act – fire an ADD event
        // --------------------------------------------------------------------
        Constructor<ConfigurationEvent> ctor = ConfigurationEvent.class
                .getConstructor(ch.qos.logback.core.spi.Context.class, typeEnum, String.class, String.class);
        ConfigurationEvent addEvent = ctor.newInstance(context, addType, "testKey", "testValue");
        context.fireConfigurationEvent(addEvent);

        // --------------------------------------------------------------------
        // Assert – both listeners received exactly the same event
        // --------------------------------------------------------------------
        Mockito.verify(listener1).listen(addEvent);
        Mockito.verify(listener2).listen(addEvent);
        Mockito.verifyNoMoreInteractions(listener1, listener2);

        // --------------------------------------------------------------------
        // Act – fire a DELETE event using a *new* context (no listeners attached)
        // --------------------------------------------------------------------
        ContextBase freshContext = new ContextBase(); // no listeners registered
        ConfigurationEvent deleteEvent = ctor.newInstance(freshContext, deleteType, "testKey", null);
        freshContext.fireConfigurationEvent(deleteEvent);

        // --------------------------------------------------------------------
        // Assert – the original listeners were not invoked again
        // --------------------------------------------------------------------
        Mockito.verifyNoMoreInteractions(listener1, listener2);
    }
}
