package ch.qos.logback.core.net.server;

import org.junit.Test;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConcurrentServerRunner#stop()}.
 */
public class ConcurrentServerRunner_stop_3_STest {

    /**
     * Minimal concrete implementation of the abstract {@link ConcurrentServerRunner}
     * so that we can instantiate it in the test.
     */
    private static class ConcreteConcurrentServerRunner extends ConcurrentServerRunner {
        @Override
        public void run() {
            // No‑op – the test only cares about {@link #stop()}.
        }
    }

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create mocks for the resources that ConcurrentServerRunner is expected to close
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);

        // instantiate the concrete subclass (uses the no‑arg constructor of the super‑class)
        ConcurrentServerRunner runner = new ConcreteConcurrentServerRunner();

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

        // verify that the executor was asked to shut down immediately
        verify(mockExecutor, times(1)).shutdownNow();

        // sanity check – the runner should now be in a stopped state.
        Field stoppedField = ConcurrentServerRunner.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        boolean stopped = stoppedField.getBoolean(runner);
        assertTrue("Runner should be marked as stopped after stop()", stopped);
    }
}
