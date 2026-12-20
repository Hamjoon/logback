package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertTrue;

public class ConcurrentServerRunner_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange – create mocks for the collaborators
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);

        // Create the runner with the mocked ServerSocket and ServerListener
        ConcurrentServerRunner runner = new ConcurrentServerRunner(mockServerSocket, mockListener);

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
