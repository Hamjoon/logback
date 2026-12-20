package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnPrintStreamStatusListenerBase_stop_7_STest {

    // Concrete subclass to expose the abstract getPrintStream() method
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock PrintStream and a listener instance
        PrintStream mockPrintStream = mock(PrintStream.class);
        TestListener listener = new TestListener(mockPrintStream);

        // Act: start the listener (initialises the output and sets started flag)
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: the started flag is cleared
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // Verify that the underlying PrintStream was flushed exactly once
        verify(mockPrintStream, times(1)).flush();

        // Verify no other interactions with the mock
        verifyNoMoreInteractions(mockPrintStream);
    }
}
