package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;

import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#stop()}.
 */
public class ContextBase_stop_13_STest {

    @Test
    public void testStop() {
        // Arrange: create a fresh context and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        /*
         * In the Logback version used for the tests, a {@link ConfigurationEventListener}
         * can be registered via {@code ContextBase#addListener}.  The listener
         * interface extends {@code ContextAware}, so the call is type‑compatible.
         */
        context.addListener(listener);

        // The context is not started yet; start it so that stop() has an effect
        context.start();
        assertTrue("Context should be started after start()", context.isStarted());

        // Act: stop the context
        context.stop();

        // Assert: the context reports not started
        assertFalse("Context should report not started after stop()", context.isStarted());

        // Verify that the listener received exactly one ON_STOP event
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(
                Mockito.argThat((ConfigurationEvent event) ->
                        event != null && event.getType() == ConfigurationEvent.ON_STOP));

        // No other interactions should have happened
        Mockito.verifyNoMoreInteractions(listener);

        // Act again: call stop a second time (should be idempotent)
        context.stop();

        // Verify that no additional events were sent on the second stop
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(
                Mockito.argThat((ConfigurationEvent event) ->
                        event != null && event.getType() == ConfigurationEvent.ON_STOP));
    }
}
