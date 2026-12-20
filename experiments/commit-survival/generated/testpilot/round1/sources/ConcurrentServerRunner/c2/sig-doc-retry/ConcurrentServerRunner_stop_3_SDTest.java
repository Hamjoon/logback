package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_stop_3_SDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the dependencies required by the ConcurrentServerRunner constructor.
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        // Mock the ServerSocket that we want to verify is closed.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Create a concrete instance of the abstract ConcurrentServerRunner.
        // We use a raw type (or Object) and provide a no‑op implementation of
        // the abstract configureClient method.
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>(mockListener, mockExecutor) {
            @Override
            protected void configureClient(Object client) {
                // No configuration needed for this test.
            }
        };

        // Inject the mocked ServerSocket into the private field 'serverSocket' via reflection.
        Field serverSocketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(runner, mockSocket);

        // Invoke stop – it should close the server socket without throwing.
        runner.stop();

        // Verify that close() was called on the mock ServerSocket.
        Mockito.verify(mockSocket).close();
    }
}
