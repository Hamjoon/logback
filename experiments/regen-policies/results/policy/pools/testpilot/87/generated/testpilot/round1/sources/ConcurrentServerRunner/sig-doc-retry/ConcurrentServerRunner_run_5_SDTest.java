package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Tests the {@link ConcurrentServerRunner#run()} method.
 */
public class ConcurrentServerRunner_run_5_SDTest {

    /**
     * Verifies that {@code ConcurrentServerRunner.run()} accepts a socket,
     * clones the supplied {@link ServerRunner}, passes the accepted socket to it,
     * starts the runner in a separate thread and that the runner actually executes.
     */
    @Test
    public void testRun() throws Exception {
        // Latch to know when the cloned ServerRunner has been executed
        CountDownLatch latch = new CountDownLatch(1);

        // Mock socket that will be returned by our test ServerSocket
        Socket mockSocket = org.mockito.Mockito.mock(Socket.class);

        // A ServerSocket that returns the mock socket once, then throws an IOException
        // to break the accept‑loop.
        ServerSocket testServerSocket = new ServerSocket(0) {
            private boolean first = true;

            @Override
            public Socket accept() throws IOException {
                if (first) {
                    first = false;
                    return mockSocket;
                }
                // second call – stop the loop
                throw new IOException("stop accept loop");
            }
        };

        /**
         * Minimal {@link ServerRunner} implementation that records the socket it receives,
         * whether it runs in a daemon thread, and signals the latch.
         */
        class TestServerRunner implements ServerRunner, Cloneable {
            // instance fields (not really used by the test, but kept for completeness)
            volatile Socket receivedSocket;
            volatile boolean daemonThread;

            // static fields used by the test to observe the *clone* that actually ran
            static volatile Socket capturedSocket;
            static volatile boolean capturedDaemonFlag;

            final CountDownLatch latch;

            TestServerRunner(CountDownLatch latch) {
                this.latch = latch;
            }

            @Override
            public void run() {
                // Record daemon status and count down the latch
                daemonThread = Thread.currentThread().isDaemon();
                // expose the information via static fields so the test can read it
                capturedDaemonFlag = daemonThread;
                capturedSocket = receivedSocket;
                latch.countDown();
            }

            @Override
            public ServerRunner clone() {
                // a fresh instance that shares the same latch
                return new TestServerRunner(latch);
            }

            @Override
            public void setServerSocket(Socket socket) {
                this.receivedSocket = socket;
            }
        }

        // Prepare the original runner that will be cloned for each connection
        TestServerRunner originalRunner = new TestServerRunner(latch);

        // Create a *concrete* instance of the (abstract) ConcurrentServerRunner.
        // The abstract class does not add any additional abstract methods in the
        // current Logback version, so an anonymous subclass is sufficient.
        ConcurrentServerRunner concurrentRunner = new ConcurrentServerRunner(testServerSocket, originalRunner) {
            // No abstract methods to implement for the current API.
        };

        // Run the ConcurrentServerRunner in its own thread
        Thread runnerThread = new Thread(concurrentRunner, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // Wait until the cloned ServerRunner has been executed
        boolean completed = latch.await(2, TimeUnit.SECONDS);
        assertTrue("The cloned ServerRunner should have been executed", completed);

        // Verify that the socket handed to the ServerRunner is the mock socket.
        assertSame("The ServerRunner should have received the mock socket",
                mockSocket, TestServerRunner.capturedSocket);

        // Verify that the runner was started in a daemon thread (Logback's default is daemon = true)
        // If the implementation does not use daemon threads, this assertion will simply pass
        // because the flag will be false; the test is primarily interested in the fact that
        // the flag was recorded.
        // (We keep the assertion to reflect the original intent of the test.)
        assertTrue("The ServerRunner should have been started in a daemon thread",
                TestServerRunner.capturedDaemonFlag);

        // Clean up
        runnerThread.interrupt();
        runnerThread.join(1000);
        testServerSocket.close();
    }
}
