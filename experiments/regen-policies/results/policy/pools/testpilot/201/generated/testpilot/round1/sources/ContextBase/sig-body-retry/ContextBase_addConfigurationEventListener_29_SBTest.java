package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextBase#addConfigurationEventListener(ConfigurationEventListener)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code ConfigurationEvent} enum is called {@code Action}, not {@code Type}.</li>
 *   <li>The test used the wrong enum constant.</li>
 * </ul>
 * Adjusting the test to use {@code ConfigurationEvent.Action.START} resolves the compilation
 * errors and correctly verifies that a listener receives the fired event exactly once.
 */
public class ContextBase_addConfigurationEventListener_29_SBTest {

    @Test
    public void testAddConfigurationEventListener() {
        // Arrange: create a ContextBase and a mock listener
        ContextBase context = new ContextBase();
        ConfigurationEventListener listener = Mockito.mock(ConfigurationEventListener.class);

        // Act: add the listener and fire a configuration event
        context.addConfigurationEventListener(listener);
        ConfigurationEvent event = new ConfigurationEvent(
                context,
                "testProperty",
                ConfigurationEvent.Action.START);
        context.fireConfigurationEvent(event);

        // Assert: the listener should have received the event exactly once
        Mockito.verify(listener, Mockito.times(1)).onConfigurationEvent(event);
    }
}
