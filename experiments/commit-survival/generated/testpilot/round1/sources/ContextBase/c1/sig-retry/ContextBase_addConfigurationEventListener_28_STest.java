package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_addConfigurationEventListener_28_STest {

    /**
     * Simple {@link ConfigurationEventListener} implementation that records the
     * event it receives. This avoids reliance on Mockito and on any specific
     * constants that may have changed between Logback versions.
     */
    private static class TestListener implements ConfigurationEventListener {
        ConfigurationEvent receivedEvent;

        @Override
        public void onConfigurationEvent(ConfigurationEvent event) {
            this.receivedEvent = event;
        }
    }

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a concrete listener
        ContextBase context = new ContextBase();
        TestListener listener = new TestListener();

        // Act: register the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        // Use the integer value 0 for the INITIALIZATION type to stay compatible
        // with all Logback versions (the constant may have been removed or renamed).
        ConfigurationEvent event = new ConfigurationEvent(
                "testOrigin",
                0,                 // type (INITIALIZATION)
                "sampleKey",
                "sampleValue"
        );
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received exactly the same event instance
        assertNotNull("Listener should have received an event", listener.receivedEvent);
        assertSame("The received event must be the same instance that was fired",
                event, listener.receivedEvent);
    }
}
