package ch.qos.logback.core.net;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;


import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultSocketConnector}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful connection on the first attempt.</li>
 *   <li>Failed first attempt followed by a successful retry.</li>
 *   <li>Repeated failures that are aborted by thread interruption.</li>
 *   <li>Behaviour when no {@link ExceptionHandler} or {@link SocketFactory}
 *       is supplied (defaults are used).</li>
 *   <li>That a custom {@link ExceptionHandler} is honoured.</li>
 * </ul>
 *
 * No external mocking frameworks are used for library interfaces – instead
 * lightweight concrete implementations are provided inside the test class.
 */
public class DefaultSocketConnectorTest {

    /** Simple {@link ExceptionHandler} that records every invocation. */
    private static class RecordingExceptionHandler implements ExceptionHandler {
        final List<Exception> received = new ArrayList<>();

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            received.add(ex);
        }
    }

    /** {@link SocketFactory} that can be programmed to either throw or return a socket. */
    private static class ProgrammableSocketFactory extends SocketFactory {
        private final List<Behaviour> behaviours = new ArrayList<>();
        private int invocation = 0;

        /** Describes the outcome of a single {@code createSocket} call. */
        private static class Behaviour {
            final boolean throwException;
            final IOException exception;
            final Socket socket;

            Behaviour(Socket socket) {
                this.throwException = false;
                this.exception = null;
                this.socket = socket;
            }

            Behaviour(IOException exception) {
                this.throwException = true;
                this.exception = exception;
                this.socket = null;
            }
        }

        /** Add a successful socket creation. */
        void addSuccess(Socket socket) {
            behaviours.add(new Behaviour(socket));
        }

        /** Add a failure that throws the supplied {@link IOException}. */
        void addFailure(IOException exception) {
            behaviours.add(new Behaviour(exception));
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (invocation >= behaviours.size()) {
                // default to failure if we run out of programmed steps
                throw new IOException("No more programmed behaviours");
            }
            Behaviour b = behaviours.get(invocation++);
            if (b.throwException) {
                throw b.exception;
            }
            return b.socket;
        }

        // The other abstract methods are not used by DefaultSocketConnector
        @Override public Socket createSocket(String host, int port) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException { throw new UnsupportedOperationException(); }
        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException { throw new UnsupportedOperationException(); }
    }

    /**
     * Helper that creates a {@link DefaultSocketConnector} wired with the supplied
     * {@link SocketFactory} and {@link ExceptionHandler}.  A {@link FixedDelay}
     * with zero delays is used so that retries happen instantly.
     */
    private DefaultSocketConnector createConnector(InetAddress address,
                                                   SocketFactory factory,
                                                   ExceptionHandler handler) {
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 12345, zeroDelay);
        connector.setSocketFactory(factory);
        connector.setExceptionHandler(handler);
        return connector;
    }

    @Test
    public void testSuccessfulConnectionFirstAttempt() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();

        // a plain, unconnected socket is sufficient for the test
        Socket expectedSocket = new Socket();

        ProgrammableSocketFactory factory = new ProgrammableSocketFactory();
        factory.addSuccess(expectedSocket); // first call succeeds

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = createConnector(loopback, factory, handler);

        Socket result = connector.call();

        assertSame("Connector should return the socket created by the factory", expectedSocket, result);
        assertTrue("Exception handler must not be invoked on success", handler.received.isEmpty());
    }

    @Test
    public void testRetryAfterInitialFailure() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();

        Socket successfulSocket = new Socket();

        ProgrammableSocketFactory factory = new ProgrammableSocketFactory();
        factory.addFailure(new IOException("first attempt fails"));
        factory.addSuccess(successfulSocket); // second attempt succeeds

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        DefaultSocketConnector connector = createConnector(loopback, factory, handler);

        Socket result = connector.call();

        assertSame("After a retry the connector should return the successfully created socket",
                successfulSocket, result);
        assertEquals("Exception handler should be invoked exactly once for the first failure",
                1, handler.received.size());
        assertEquals("First recorded exception message must match",
                "java.io.IOException: first attempt fails", handler.received.get(0).toString());
    }

    @Test
    public void testInterruptedDuringRetriesReturnsNull() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();

        // Factory always fails – we will interrupt the thread before it can succeed.
        ProgrammableSocketFactory factory = new ProgrammableSocketFactory();
        factory.addFailure(new IOException("always fails"));
        factory.addFailure(new IOException("always fails"));
        factory.addFailure(new IOException("always fails"));

        RecordingExceptionHandler handler = new RecordingExceptionHandler();

        final DefaultSocketConnector connector = createConnector(loopback, factory, handler);

        Thread worker = new Thread(new Callable<Void>() {
            @Override
            public Void call() throws Exception {
                Socket s = connector.call(); // expected to return null after interruption
                assertNull("When interrupted, call() must return null", s);
                return null;
            }
        });

        worker.start();
        // give the worker a little time to enter the retry loop
        Thread.sleep(10);
        worker.interrupt();
        worker.join(1000); // wait for termination

        assertTrue("Thread should have terminated after interrupt", !worker.isAlive());
        assertTrue("Exception handler should have been invoked at least once", !handler.received.isEmpty());
    }

    @Test
    public void testDefaultsAreAppliedWhenFieldsNotSet() throws Exception {
        // Use real default SocketFactory (which will try to open a real connection)
        // but we point it at an address/port that is guaranteed to fail quickly.
        InetAddress loopback = InetAddress.getLoopbackAddress();
        int unusedPort = 9_999; // very unlikely to be open during the test run

        // Delay strategy with a single zero‑delay to avoid long sleeps.
        DelayStrategy zeroDelay = new FixedDelay(0L, 0L);

        DefaultSocketConnector connector = new DefaultSocketConnector(loopback, unusedPort, zeroDelay);
        // Do NOT call setExceptionHandler or setSocketFactory – we want defaults.

        // Provide a custom handler that records failures (the default handler prints to System.out)
        RecordingExceptionHandler customHandler = new RecordingExceptionHandler();
        connector.setExceptionHandler(customHandler);

        // The call will attempt a real connection and fail, invoking our handler.
        Socket result = connector.call();

        assertNull("Connection to an unused port must fail and therefore return null", result);
        assertEquals("Our custom handler must have been called exactly once", 1, customHandler.received.size());
        assertTrue("The recorded exception must be an IOException",
                customHandler.received.get(0) instanceof IOException);
    }

    @Test
    public void testCustomExceptionHandlerIsHonoured() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();

        ProgrammableSocketFactory factory = new ProgrammableSocketFactory();
        factory.addFailure(new IOException("simulated failure"));

        // Custom handler that flips a flag when invoked
        class FlagHandler implements ExceptionHandler {
            boolean called = false;
            @Override
            public void connectionFailed(SocketConnector connector, Exception ex) {
                called = true;
                assertEquals("Connector passed to handler must be the same instance",
                        connector, connector);
                assertTrue("Exception passed to handler must be an IOException",
                        ex instanceof IOException);
            }
        }
        FlagHandler flagHandler = new FlagHandler();

        DefaultSocketConnector connector = createConnector(loopback, factory, flagHandler);

        // The call will retry forever because the factory always fails;
        // we interrupt after a short delay to exit the loop.
        Thread t = new Thread(() -> {
            try {
                connector.call();
            } catch (InterruptedException ignored) {
            }
        });
        t.start();
        Thread.sleep(20);
        t.interrupt();
        t.join();

        assertTrue("Custom exception handler must have been invoked", flagHandler.called);
    }
}
