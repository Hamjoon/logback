package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 */
public class ConcurrentServerRunner_stop_3_SDTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete runner and inject mocks for the
        // ServerSocket and the Thread that the runner will try to stop.
        // --------------------------------------------------------------------
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected ServerSocket createServerSocket() throws IOException {
                // Not used in this test – the socket is injected directly.
                return null;
            }
        };

        // Mock ServerSocket – we only need to verify that close() is invoked.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        // The fields `serverSocket` and `thread` are package‑private in the
        // original class, therefore they are directly accessible from this
        // test class (same package).
        runner.serverSocket = mockSocket;

        // Dummy thread that records whether interrupt() was called.
        class DummyThread extends Thread {
            volatile boolean interrupted = false;
            @Override
            public void interrupt() {
                interrupted = true;
                super.interrupt();
            }
        }
        DummyThread dummyThread = new DummyThread();
        runner.thread = dummyThread;

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        runner.stop();

        // --------------------------------------------------------------------
        // Assert – verify the expected interactions.
        // --------------------------------------------------------------------
        // The server socket must be closed exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // The thread must have been interrupted.
        assertTrue("Thread should have been interrupted by stop()", dummyThread.interrupted);
    }
}
