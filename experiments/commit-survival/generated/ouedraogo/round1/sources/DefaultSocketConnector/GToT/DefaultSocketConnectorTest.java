package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link DefaultSocketConnector}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic behaviour.</li>
 *   <li>Edge cases such as repeated connection failures, retry logic,
 *       and thread interruption.</li>
 *   <li>Verification that the supplied {@link ExceptionHandler}
 *       and {@link SocketFactory} are used correctly.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real sockets and
 * concrete implementations are created via the public constructors
 * and factory methods that exist in the source code supplied.
 */
public class DefaultSocketConnectorTest {

    /** Simple {@link DelayStrategy} that never sleeps – useful for fast tests. */
    private static class NoDelay implements DelayStrategy {
        @Override public long nextDelay() { return 0L; }
    }

    /** Records calls to {@link ExceptionHandler#connectionFailed}. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        private int callCount = 0;
        private Exception lastException = null;

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            callCount++;
            lastException = ex;
        }

        int getCallCount() { return callCount; }
        Exception getLastException() { return lastException; }
    }

    /**
     * Test {@link SocketFactory} that can be configured to fail a
     * given number of times before returning a pre‑constructed socket.
     */
    private static class FailableSocketFactory extends SocketFactory {

        private final int failuresBeforeSuccess;
        private final Socket socketToReturn;
        private int attempts = 0;

        FailableSocketFactory(int failuresBeforeSuccess, Socket socketToReturn) {
            this.failuresBeforeSuccess = failuresBeforeSuccess;
            this.socketToReturn = socketToReturn;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            attempts++;
            if (attempts <= failuresBeforeSuccess) {
                throw new IOException("forced failure #" + attempts);
            }
            return socketToReturn;
        }

        // The remaining abstract methods delegate to the primary one.
        @Override public Socket createSocket(String host, int port) throws IOException {
            return createSocket(InetAddress.getByName(host), port);
        }
        @Override public Socket createSocket(InetAddress host, int port,
                                             InetAddress localHost, int localPort) throws IOException {
            return createSocket(host, port);
        }
        @Override public Socket createSocket(String host, int port,
                                             InetAddress localHost, int localPort) throws IOException {
            return createSocket(host, port);
        }

        int getAttempts() { return attempts; }
    }

    /** Helper that starts a simple TCP server listening on an OS‑chosen port. */
    private ServerSocket startEchoServer() throws IOException {
        ServerSocket ss = new ServerSocket(0); // 0 ⇒ any free port
        Thread acceptThread = new Thread(() -> {
            try (Socket s = ss.accept()) {
                // Immediately close – we only need the accept to succeed.
            } catch (IOException ignored) {}
        });
        acceptThread.setDaemon(true);
        acceptThread.start();
        return ss;
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic successful connection (no retries, no exceptions)          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCall_SuccessOnFirstAttempt() throws Exception {
        ServerSocket server = startEchoServer();
        int port = server.getLocalPort();
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // Socket that will be returned by our custom factory – it connects to the server.
        Socket goodSocket = new Socket(address, port);
        FailableSocketFactory factory = new FailableSocketFactory(0, goodSocket);

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, new NoDelay());
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(new RecordingExceptionHandler());

        Socket result = connector.call();

        assertNotNull("Connector should return a non‑null socket", result);
        assertSame("Returned socket must be the one supplied by the factory",
                goodSocket, result);

        // Clean‑up
        result.close();
        goodSocket.close();
        server.close();
    }

    /* --------------------------------------------------------------------- */
    /* 2. Retry logic – several failures before a successful connection    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCall_RetriesAndExceptionHandlerInvoked() throws Exception {
        ServerSocket server = startEchoServer();
        int port = server.getLocalPort();
        InetAddress address = InetAddress.getByName("127.0.0.1");

        Socket goodSocket = new Socket(address, port);
        // Fail twice, succeed on the third attempt.
        FailableSocketFactory factory = new FailableSocketFactory(2, goodSocket);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, port, new NoDelay());
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);

        Socket result = connector.call();

        assertNotNull("After retries a socket must be returned", result);
        assertSame(goodSocket, result);
        assertEquals("ExceptionHandler should have been called exactly twice",
                2, handler.getCallCount());
        assertEquals(3, factory.getAttempts());

        // Clean‑up
        result.close();
        goodSocket.close();
        server.close();
    }

    /* --------------------------------------------------------------------- */
    /* 3. Thread interruption while waiting for a connection               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCall_InterruptedReturnsNull() throws Exception {
        // Use a factory that always throws – the connector will loop forever
        // unless the thread is interrupted.
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int dummyPort = 12345; // port does not matter – we never succeed

        FailableSocketFactory alwaysFailFactory = new FailableSocketFactory(Integer.MAX_VALUE, null);
        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, dummyPort, new NoDelay());
        connector.setSocketFactory(alwaysFailFactory);
        connector.setExceptionHandler(handler);

        AtomicReference<Socket> resultRef = new AtomicReference<>();

        Thread t = new Thread(() -> {
            try {
                resultRef.set(connector.call());
            } catch (InterruptedException e) {
                // The call method propagates InterruptedException only from the
                // Thread.sleep; we capture it as a null result for this test.
                Thread.currentThread().interrupt(); // restore interrupt flag
                resultRef.set(null);
            }
        });
        t.start();

        // Give the thread a moment to enter the retry loop.
        Thread.sleep(50);
        t.interrupt();          // request termination
        t.join(1000);           // wait for thread to finish

        assertTrue("Thread should have terminated after interruption", !t.isAlive());
        assertNull("Interrupted call should return null", resultRef.get());

        // Even though we interrupted, the exception handler should have been
        // invoked at least once (because the first attempt fails).
        assertTrue("ExceptionHandler should have been called at least once",
                handler.getCallCount() > 0);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Setter methods – basic contract verification                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetters_AssignValues() throws Exception {
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector =
                new DefaultSocketConnector(address, 9999, new FixedDelay(0));

        // Verify that we can replace the defaults with custom instances.
        RecordingExceptionHandler handler = new RecordingExceptionHandler();
        connector.setExceptionHandler(handler);
        // use a factory that always fails – we only need to verify the reference.
        FailableSocketFactory factory = new FailableSocketFactory(0, new Socket());
        connector.setSocketFactory(factory);

        // No public getters exist, but we can indirectly test that the
        // supplied objects are used by invoking call().
        // The factory will succeed immediately, so call() must return the socket.
        Socket result = connector.call();
        assertNotNull(result);
    }
}
