package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link ConcurrentServerRunner#run()} method.
 *
 * The test creates a {@link ConcurrentServerRunner} with a mocked {@link ServerSocket}
 * that returns a mocked {@link Socket}. It also supplies a mocked {@link ServerRunner}
 * and verifies that the runner delegates the accepted socket to {@code ServerRunner.run(Socket)}.
 *
 * The runner is executed in its own thread and interrupted after the verification,
 * ensuring the test finishes promptly.
 */
public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the mocks that the ConcurrentServerRunner will use
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerRunner mockServerRunner = Mockito.mock(ServerRunner.class);

        // The first call to accept() returns the mock socket.
        // Subsequent calls will block; the test thread will interrupt the runner
        // after the verification, causing the loop to exit.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // ---------------------------------------------------------------
        // Build a ConcurrentServerRunner instance and inject the mocks.
        // ---------------------------------------------------------------
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // Use reflection to set the private fields (names are the ones used in
        // the Logback source code).
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, mockServerSocket);

        Field srField = ConcurrentServerRunner.class.getDeclaredField("serverRunner");
        srField.setAccessible(true);
        srField.set(runner, mockServerRunner);

        Field daemonField = ConcurrentServerRunner.class.getDeclaredField("daemon");
        daemonField.setAccessible(true);
        daemonField.setBoolean(runner, false); // non‑daemon threads for the test

        // ---------------------------------------------------------------
        // Act – run the runner in a separate thread so we can interrupt it.
        // ---------------------------------------------------------------
        Thread runnerThread = new Thread(runner::run);
        runnerThread.start();

        // Give the runner a little time to accept the socket and hand it off.
        // The timeout in the verification below also provides a safety net.
        Thread.sleep(200);

        // ---------------------------------------------------------------
        // Assert – verify that the ServerRunner was asked to handle the socket.
        // ---------------------------------------------------------------
        verify(mockServerRunner, timeout(1000)).run(eq(mockSocket));

        // ---------------------------------------------------------------
        // Clean up – stop the runner thread.
        // ---------------------------------------------------------------
        runnerThread.interrupt();
        runnerThread.join(1000);
        assertFalse("Runner thread should have terminated", runnerThread.isAlive());
    }
}
