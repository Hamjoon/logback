package ch.qos.logback.core.net.server;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 */
public class ConcurrentServerRunner_stop_3_SDTest {

    @Test
    public void testStop() throws Exception {
        // Create a mock of the abstract class that calls real methods for concrete members
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // Mock the ServerSocket that the runner will close
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        // Mock the ExecutorService that the runner will shut down
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);

        // Inject the mocks via reflection (the fields are private in the real class)
        Field socketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(runner, mockSocket);

        Field executorField = ConcurrentServerRunner.class.getDeclaredField("executorService");
        executorField.setAccessible(true);
        executorField.set(runner, mockExecutor);

        // Invoke stop()
        runner.stop();

        // Verify that the ServerSocket was closed and the executor was shut down
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockExecutor, Mockito.times(1)).shutdownNow();
    }
}
