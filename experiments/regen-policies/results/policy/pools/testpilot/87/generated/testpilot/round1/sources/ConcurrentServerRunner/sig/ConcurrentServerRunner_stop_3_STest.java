package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConcurrentServerRunner#stop()}.
 */
public class ConcurrentServerRunner_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create mocks for the resources that ConcurrentServerRunner is expected to close
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);

        // instantiate the class under test (uses the no‑arg constructor)
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // inject the mocks into the private fields of the runner via reflection
        // field names are taken from the Logback source (serverSocket, executor)
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, mockServerSocket);

        Field execField = ConcurrentServerRunner.class.getDeclaredField("executor");
        execField.setAccessible(true);
        execField.set(runner, mockExecutor);

        // ----- act -----------------------------------------------------------
        // invoke the method under test
        runner.stop();

        // ----- assert --------------------------------------------------------
        // verify that the server socket was closed exactly once
        verify(mockServerSocket, times(1)).close();

        // verify that the executor was asked to shut down
        verify(mockExecutor, times(1)).shutdownNow();

        // optional sanity check – the runner should now be in a stopped state.
        // The field name is "stopped" in the Logback implementation.
        Field stoppedField = ConcurrentServerRunner.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        boolean stopped = stoppedField.getBoolean(runner);
        assertTrue("Runner should be marked as stopped after stop()", stopped);
    }
}
