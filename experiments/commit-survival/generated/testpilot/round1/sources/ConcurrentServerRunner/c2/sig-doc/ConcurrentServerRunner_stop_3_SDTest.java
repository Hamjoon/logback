package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_stop_3_SDTest {

    @Test
    public void testStop() throws Exception {
        // Create a mock ServerSocket that we can verify close() is invoked.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Instantiate a ConcurrentServerRunner that will use the mock socket.
        // We override createServerSocket just in case start() is called elsewhere.
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected ServerSocket createServerSocket(int port) throws IOException {
                return mockSocket;
            }
        };

        // Inject the mock ServerSocket into the private field 'serverSocket' via reflection.
        Field serverSocketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(runner, mockSocket);

        // Call stop() – it should close the server socket without throwing.
        runner.stop();

        // Verify that close() was indeed called on the mock ServerSocket.
        Mockito.verify(mockSocket).close();
    }
}
