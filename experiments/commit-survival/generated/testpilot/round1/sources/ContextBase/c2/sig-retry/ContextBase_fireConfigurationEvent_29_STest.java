package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_29_STest {

    @Test
    public void testFireConfigurationEvent() {
        // -----------------------------------------------------------------
        // 1. Normal delivery – the listener must receive the event exactly once
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        ConfigurationEventListener goodListener = Mockito.mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(goodListener);

        // The current Logback API provides a constructor that takes an EventType and an origin object.
        ConfigurationEvent event = new ConfigurationEvent(EventType.PROPERTY_CHANGE, this);
        context.fireConfigurationEvent(event);

        // Verify that the listener was invoked exactly once with the same event instance.
        Mockito.verify(goodListener, Mockito.times(1)).onConfigurationEvent(event);

        // -----------------------------------------------------------------
        // 2. Listener throws – ContextBase must swallow the exception and
        //    record an error status
        // -----------------------------------------------------------------
        ConfigurationEventListener badListener = Mockito.mock(ConfigurationEventListener.class);
        Mockito.doThrow(new RuntimeException("boom"))
               .when(badListener)
               .onConfigurationEvent(Mockito.any(ConfigurationEvent.class));

        context.addConfigurationEventListener(badListener);
        context.fireConfigurationEvent(event);

        // the bad listener is still invoked once
        Mockito.verify(badListener, Mockito.times(1)).onConfigurationEvent(event);

        // an error status should have been added to the context's StatusManager
        boolean hasErrorStatus = context.getStatusManager()
                                         .getCopyOfStatusList()
                                         .stream()
                                         .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("An error status should be recorded when a listener throws an exception", hasErrorStatus);
    }
}
