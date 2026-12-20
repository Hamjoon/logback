package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEvent.EventType;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ContextBase#fireConfigurationEvent(ConfigurationEvent)}.
 */
public class ContextBase_fireConfigurationEvent_31_STest {

    @Test
    public void testFireConfigurationEvent() {
        // ----- arrange -------------------------------------------------------
        ContextBase context = new ContextBase();

        // a well‑behaving listener
        ConfigurationEventListener goodListener = mock(ConfigurationEventListener.class);
        // a listener that throws an exception when notified
        ConfigurationEventListener badListener = mock(ConfigurationEventListener.class);
        doThrow(new RuntimeException("listener failure"))
                .when(badListener).onConfigurationEvent(any(ConfigurationEvent.class));

        context.addConfigurationEventListener(goodListener);
        context.addConfigurationEventListener(badListener);

        // create a configuration event using the current constructor signature
        ConfigurationEvent event = new ConfigurationEvent(EventType.ADD, "testValue");

        // ----- act -----------------------------------------------------------
        context.fireConfigurationEvent(event);

        // ----- assert --------------------------------------------------------
        // the good listener must have received the event exactly once
        verify(goodListener, times(1)).onConfigurationEvent(event);
        // the bad listener is also invoked (its exception is swallowed internally)
        verify(badListener, times(1)).onConfigurationEvent(event);

        // the exception from the bad listener should be recorded as an ErrorStatus
        StatusManager statusManager = context.getStatusManager();
        assertNotNull("StatusManager must be present", statusManager);

        boolean hasErrorStatus = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("listener failure"));
        assertTrue("An ErrorStatus for the listener exception should be present", hasErrorStatus);
    }
}
