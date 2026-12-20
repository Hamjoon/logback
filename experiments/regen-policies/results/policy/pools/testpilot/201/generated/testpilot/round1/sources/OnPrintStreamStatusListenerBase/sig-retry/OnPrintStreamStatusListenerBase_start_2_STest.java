package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnPrintStreamStatusListenerBase_start_2_STest {

    @Test
    public void testStart() {
        // Arrange: use a concrete listener implementation
        OnPrintStreamStatusListener listener = new OnPrintStreamStatusListener();

        // Create a real ContextBase and mock its StatusManager
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // inject the mocked context
        listener.setContext(context);

        // Act: start the listener
        listener.start();

        // Assert: the listener reports that it is started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Verify that the listener was registered with the StatusManager
        verify(mockStatusManager, times(1)).add(listener);
    }
}
