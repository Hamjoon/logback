package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link ConcurrentServerRunner#stop()}.
 *
 * <p>The original test failed because {@code ConcurrentServerRunner} is an abstract class
 * and therefore cannot be instantiated directly.  The fix introduces a minimal concrete
 * subclass that implements the required abstract method(s) with no‑op bodies, allowing
 * the test to exercise the {@code stop()} implementation.</p>
 */
public class ConcurrentServerRunner_stop_3_STest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} used only for testing.
     * It provides a no‑op implementation of the abstract {@code run()} method (the only abstract
     * method in the current Logback source).  If additional abstract methods are added in the
     * future, they can be implemented here without affecting the test logic.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner {
        TestConcurrentServerRunner(ServerSocket serverSocket, ServerListener serverListener) {
            super(serverSocket, serverListener);
        }

        // The only abstract method in ConcurrentServerRunner is {@code run()}.
        // Provide a no‑op implementation so the class becomes concrete.
        @Override
        public void run() {
            // No operation – the test does not need the server to actually run.
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange – create mocks for the collaborators
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);

        // Create the runner with the mocked ServerSocket and ServerListener
        ConcurrentServerRunner runner = new TestConcurrentServerRunner(mockServerSocket, mockListener);

        // Replace the internally created ExecutorService with our mock
        java.lang.reflect.Field execField = ConcurrentServerRunner.class.getDeclaredField("executorService");
        execField.setAccessible(true);
        execField.set(runner, mockExecutor);

        // Act – stop the runner
        runner.stop();

        // Assert – verify that resources were closed/shutdown and the stopped flag is true
        Mockito.verify(mockServerSocket, Mockito.times(1)).close();
        Mockito.verify(mockExecutor, Mockito.times(1)).shutdownNow();

        java.lang.reflect.Field stoppedField = ConcurrentServerRunner.class.getDeclaredField("stopped");
        stoppedField.setAccessible(true);
        boolean stopped = stoppedField.getBoolean(runner);
        assertTrue("ConcurrentServerRunner should be marked as stopped after stop()", stopped);
    }
}
