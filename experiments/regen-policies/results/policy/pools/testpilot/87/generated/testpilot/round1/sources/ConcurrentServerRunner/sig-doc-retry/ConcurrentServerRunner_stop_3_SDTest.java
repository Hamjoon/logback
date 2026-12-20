package ch.qos.logback.core.net.server;

import org.junit.Test;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 */
public class ConcurrentServerRunner_stop_3_SDTest {

    /** Minimal {@link Client} implementation required for the generic type. */
    private static class DummyClient implements Client {
        // no behaviour needed for this test
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete runner and inject mocks for the
        // ServerSocket and the Thread that the runner will try to stop.
        // --------------------------------------------------------------------
        ServerListener mockListener = Mockito.mock(ServerListener.class);
        Executor executor = Executors.newSingleThreadExecutor();

        // Concrete runner with a no‑op configureClient implementation.
        ConcurrentServerRunner<DummyClient> runner =
                new ConcurrentServerRunner<DummyClient>(mockListener, executor) {
                    @Override
                    protected void configureClient(DummyClient client) {
                        // nothing – not needed for this test
                    }
                };

        // Mock ServerSocket – we only need to verify that close() is invoked.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        // The fields `serverSocket` and `thread` are private, so we set them via reflection.
        Field socketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(runner, mockSocket);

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
        Field threadField = ConcurrentServerRunner.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        threadField.set(runner, dummyThread);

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
