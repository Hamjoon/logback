package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange: mock the ServerSocket and ServerListener that the runner will use.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        ContextAwareBase context = new ContextAwareBase() {};

        // ConcurrentServerRunner is abstract, so we create an anonymous concrete subclass.
        ConcurrentServerRunner runner = new ConcurrentServerRunner(mockSocket, mockListener, context) {
            @Override
            public void run() {
                // No‑op implementation for the abstract method.
            }
        };

        // Act: invoke the method under test.
        runner.stop();

        // Assert: the ServerSocket should have been closed exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Also verify that the internal 'stopped' flag is set to true.
        Field stoppedField = ConcurrentServerRunner.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        boolean stopped = (boolean) stoppedField.get(runner);
        assertTrue("Runner should be marked as stopped after stop()", stopped);
    }
}
