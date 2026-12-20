package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Before;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractServerSocketAppender}.
 * <p>
 * A concrete test subclass {@link TestAppender} is defined inside the test file.
 * It supplies trivial implementations of the abstract methods and overrides
 * {@link AbstractServerSocketAppender#createServerRunner(ServerListener, Executor)}
 * to inject a controllable {@link TestServerRunner}.
 * </p>
 */
public class AbstractServerSocketAppenderTest {

    private TestAppender appender;
    private Context context;

    @Before
    public void setUp() {
        context = new ContextBase();
        appender = new TestAppender();
        appender.setContext(context);
    }

    /* --------------------------------------------------------------------- */
    /*  Public getter / setter tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testBacklogGetterSetter() {
        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());
    }

    @Test
    public void testAddressGetterSetter() {
        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    @Test
    public void testClientQueueSizeGetterSetter() {
        appender.setClientQueueSize(250);
        assertEquals(250, appender.getClientQueueSize());
    }

    /* --------------------------------------------------------------------- */
    /*  Lifecycle tests (start / stop)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartCreatesRunnerAndMarksStarted() throws Exception {
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getRunner());
        assertTrue(appender.getRunner().isRunning());
    }

    @Test
    public void testStartCalledTwiceDoesNotCreateSecondRunner() throws Exception {
        appender.start();
        ServerRunner<RemoteReceiverClient> firstRunner = appender.getRunner();
        appender.start(); // second call – should be a no‑op
        assertSame(firstRunner, appender.getRunner());
    }

    @Test
    public void testStopStopsRunnerAndClearsStartedFlag() throws Exception {
        appender.start();
        TestServerRunner runner = appender.getRunner();
        appender.stop();
        assertFalse(appender.isStarted());
        assertTrue(runner.isStopped());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // No start() call – just ensure no exception is thrown
        appender.stop();
        // nothing to assert; the test passes if no exception occurs
    }

    /* --------------------------------------------------------------------- */
    /*  Append behaviour tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendSendsEventToClient() {
        appender.start();
        String event = "test-event";
        appender.doAppend(event);
        assertEquals(1, appender.getDummyClient().getOfferedEvents().size());
        assertEquals(event, appender.getDummyClient().getOfferedEvents().get(0));
    }

    @Test
    public void testAppendWithNullEventDoesNothing() {
        appender.start();
        appender.doAppend(null);
        assertEquals(0, appender.getDummyClient().getOfferedEvents().size());
    }

    /* --------------------------------------------------------------------- */
    /*  InetAddress handling tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetInetAddressWhenAddressIsNullReturnsNull() throws Exception {
        // address not set → null
        assertNull(appender.invokeGetInetAddress());
    }

    @Test(expected = java.net.UnknownHostException.class)
    public void testGetInetAddressWithInvalidHostThrowsException() throws Exception {
        appender.setAddress("non.existent.host.that.cannot.resolve");
        appender.invokeGetInetAddress(); // should throw UnknownHostException
    }

    /* --------------------------------------------------------------------- */
    /*  Error handling in start (factory throws)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWhenFactoryThrowsExceptionDoesNotStart() {
        appender.setFactoryThatThrows(true);
        appender.start();
        assertFalse(appender.isStarted());
        // runner should stay null because creation never succeeded
        assertNull(appender.getRunner());
    }

    /* --------------------------------------------------------------------- */
    /*  Helper concrete subclass used for all tests                         */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * for testing purposes.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private TestServerRunner runner;
        private DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        private boolean factoryShouldThrow = false;

        /** expose the runner for assertions */
        TestServerRunner getRunner() {
            return runner;
        }

        /** expose the dummy client used by the runner */
        DummyRemoteReceiverClient getDummyClient() {
            return dummyClient;
        }

        /** allow the test to force the server‑socket factory to throw */
        void setFactoryThatThrows(boolean flag) {
            this.factoryShouldThrow = flag;
        }

        /** invoke the protected getInetAddress() via a public wrapper */
        InetAddress invokeGetInetAddress() throws Exception {
            return super.getInetAddress();
        }

        /* ----------------------------------------------------------------- */
        /*  Abstract method implementations                                   */
        /* ----------------------------------------------------------------- */

        @Override
        protected void postProcessEvent(String event) {
            // no post‑processing needed for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // identity transformer – String already implements Serializable
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event;
                }
            };
        }

        /* ----------------------------------------------------------------- */
        /*  Overridden factory / runner creation to avoid real networking   */
        /* ----------------------------------------------------------------- */

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            if (factoryShouldThrow) {
                throw new Exception("forced factory failure");
            }
            // simple factory that returns a ServerSocket bound to an arbitrary free port
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port) throws IOException {
                    return new ServerSocket(port);
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                    return new ServerSocket(port, backlog);
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress)
                        throws IOException {
                    return new ServerSocket(port, backlog, ifAddress);
                }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(
                ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // we ignore the supplied listener – the test runner works with a dummy client
            runner = new TestServerRunner(dummyClient);
            return runner;
        }
    }

    /**
     * Simple {@link ServerRunner} implementation used by the test appender.
     * It forwards the visitor to a single {@link DummyRemoteReceiverClient}.
     */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        private final RemoteReceiverClient client;
        private volatile boolean stopped = false;

        TestServerRunner(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            // the real runner would invoke the visitor for each connected client.
            // Here we have exactly one dummy client.
            visitor.visit(client);
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
        }

        @Override
        public boolean isRunning() {
            return !stopped;
        }

        public boolean isStopped() {
            return stopped;
        }

        @Override
        public void setContext(Context context) {
            // not needed for the tests
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void run() {
            // no background thread needed for the unit tests
        }
    }

    /**
     * Minimal {@link RemoteReceiverClient} implementation that records
     * offered events.
     */
    private static class DummyRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {

        private final List<Serializable> offered = new ArrayList<>();

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // not used in the tests
        }

        @Override
        public boolean offer(Serializable event) {
            return offered.add(event);
        }

        List<Serializable> getOfferedEvents() {
            return offered;
        }
    }
}
