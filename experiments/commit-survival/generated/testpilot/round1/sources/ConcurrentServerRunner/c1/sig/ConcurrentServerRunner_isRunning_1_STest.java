package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_STest {

    @Test
    public void testIsRunning() throws Exception {
        // Arrange – create a runner with mocked dependencies
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);
        ConcurrentServerRunner runner = new ConcurrentServerRunner(mockSocket, mockRunner);

        // Initially the runner should report that it is not running
        assertFalse("Runner should not be running before a thread is attached", runner.isRunning());

        // Create a dummy thread that stays alive for a short period
        Thread dummyThread = new Thread(() -> {
            try {
                // Keep the thread alive long enough for the assertion
                Thread.sleep(2000);
            } catch (InterruptedException ignored) {
                // No‑op
            }
        });
        dummyThread.start();

        // Inject the dummy thread into the private 'thread' field of ConcurrentServerRunner
        Field threadField = ConcurrentServerRunner.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        threadField.set(runner, dummyThread);

        // Act & Assert – after injection the runner should report it is running
        assertTrue("Runner should report running after a live thread is set", runner.isRunning());

        // Clean‑up: stop the dummy thread
        dummyThread.interrupt();
        dummyThread.join(1000);
    }
}
