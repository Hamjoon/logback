package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnPrintStreamStatusListenerBase_start_2_STest {

    @Test
    public void testStart() {
        // Arrange: create the listener and mock the Logback context infrastructure
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // inject the mocked context
        listener.setContext(mockContext);

        // Act: start the listener
        listener.start();

        // Assert: the listener reports that it is started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Verify that the listener was registered with the StatusManager
        verify(mockStatusManager, times(1)).add(listener);
    }
}
