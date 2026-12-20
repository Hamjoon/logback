package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test for {@link ConcurrentServerRunner#run()}.
 * The test creates a real {@link ServerSocket}, supplies a concrete
 * {@link ConcurrentServerRunner} implementation that records whether the
 * produced thread has been started, triggers a client connection and finally
 * shuts the runner down. The single assertion verifies that the
 * implementation‑created thread was indeed started, proving that {@code run()}
 * accepted the socket and handed it to the implementation.
 */
public class ConcurrentServerRunner_run_5_STest {

    /**
     * Minimal concrete implementation of the abstract {@link ConcurrentServerRunner}
     * that simply creates a thread which flips a flag and closes the client socket.
     */
    private static final class TestRunner extends ConcurrentServerRunner {
        private final boolean[] threadStarted;

        TestRunner(ServerSocket serverSocket, boolean[] threadStarted) {
            super(serverSocket);
            this.threadStarted = threadStarted;
        }

        @Override
        protected Thread makeThread(final Socket socket) {
            // The runner will start the returned thread, so we only create it here.
            return new Thread(() -> {
                threadStarted[0] = true;
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            });
        }
    }

    @Test
    public void testRun() throws Exception {
        // 1. Prepare a ServerSocket on an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        // 2. Flag that will be set when the thread created by the runner runs.
        final boolean[] threadStarted = new boolean[]{false};

        // 3. Create the concrete runner with the socket and the flag holder.
        ConcurrentServerRunner runner = new TestRunner(serverSocket, threadStarted);

        // 4. Run the runner in its own thread.
        Thread runnerThread = new Thread(runner, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // 5. Open a client socket to cause the server to accept a connection.
        try (Socket client = new Socket("localhost", port)) {
            // give the runner a little time to accept and start the thread
            Thread.sleep(200);
        }

        // 6. Shut down the runner cleanly.
        runnerThread.interrupt();          // break the while‑loop inside the runner
        serverSocket.close();              // unblock accept if it is still waiting
        runnerThread.join(1000);           // wait for termination

        // 7. Verify that the runner‑created thread was started.
        assertTrue("The thread created by the TestRunner should have been started",
                threadStarted[0]);
    }
}
