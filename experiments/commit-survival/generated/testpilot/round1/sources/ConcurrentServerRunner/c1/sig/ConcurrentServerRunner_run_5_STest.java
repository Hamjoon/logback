package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test for {@link ConcurrentServerRunner#run()}.
 * The test creates a real {@link ServerSocket}, supplies a custom
 * {@link ConcurrentServerRunner.ServerThreadFactory} that records whether the
 * produced thread has been started, triggers a client connection and finally
 * shuts the runner down. The single assertion verifies that the factory‑created
 * thread was indeed started, proving that {@code run()} accepted the socket
 * and handed it to the factory.
 */
public class ConcurrentServerRunner_run_5_STest {

    @Test
    public void testRun() throws Exception {
        // 1. Prepare a ServerSocket on an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        // 2. Flag that will be set when the thread created by the factory runs.
        final boolean[] threadStarted = new boolean[]{false};

        // 3. Implement a simple ServerThreadFactory that creates a thread which
        //    sets the flag and then closes the client socket.
        ConcurrentServerRunner.ServerThreadFactory factory = new ConcurrentServerRunner.ServerThreadFactory() {
            @Override
            public Thread makeThread(final Socket socket) {
                return new Thread(() -> {
                    threadStarted[0] = true;
                    try {
                        socket.close();
                    } catch (IOException ignored) {
                    }
                });
            }
        };

        // 4. Create the runner with the socket and the factory.
        ConcurrentServerRunner runner = new ConcurrentServerRunner(serverSocket, factory);

        // 5. Run the runner in its own thread.
        Thread runnerThread = new Thread(runner, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // 6. Open a client socket to cause the server to accept a connection.
        try (Socket client = new Socket("localhost", port)) {
            // give the runner a little time to accept and start the thread
            Thread.sleep(200);
        }

        // 7. Shut down the runner cleanly.
        runnerThread.interrupt();          // break the while‑loop
        serverSocket.close();              // unblock accept if it is still waiting
        runnerThread.join(1000);           // wait for termination

        // 8. Verify that the factory‑created thread was started.
        assertTrue("The thread created by the ServerThreadFactory should have been started",
                threadStarted[0]);
    }
}
