package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /** -----------------------------------------------------------------------
     *  A tiny concrete implementation of AbstractServerSocketAppender used only for
     *  testing.  It works with {@code String} events, does no post‑processing and
     *  returns the event itself as the {@link Serializable} payload.
     *  --------------------------------------------------------------------- */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // a client that will receive events from the runner
        final TestClient testClient = new TestClient();

        // a runner that forwards every accept() call to the single test client
        final TestRunner testRunner = new TestRunner(testClient);

        // --------------------------------------------------------------------
        //  Abstract methods
        // --------------------------------------------------------------------
        @Override
        protected void postProcessEvent(String event) {
            // no post‑processing required for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    // the event itself is already Serializable
                    return event;
                }
            };
        }

        // --------------------------------------------------------------------
        //  Override factory methods so that no real network resources are created
        // --------------------------------------------------------------------
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // a dummy listener – its methods are never exercised in the current tests
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
                    return testClient;
                }

                @Override
                public void close() {
                    // nothing to close
                }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            // ignore the listener / executor – we return a pre‑configured runner
            return testRunner;
        }

        // --------------------------------------------------------------------
        //  Use a ServerSocketFactory that always creates an *unbound* socket.
        //  This prevents the test suite from binding to a real network port.
        // --------------------------------------------------------------------
        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port) throws IOException {
                    return new ServerSocket(0); // bind to an arbitrary free port
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                    return new ServerSocket(0, backlog);
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress)
                        throws IOException {
                    return new ServerSocket(0, backlog, ifAddress);
                }
            };
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal implementation of RemoteReceiverClient that records offered events.
     *  --------------------------------------------------------------------- */
    private static class TestClient extends ContextAwareBase implements RemoteReceiverClient {

        private final BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            // not used in the test – the internal queue is fixed
        }

        @Override
        public boolean offer(Serializable event) {
            return queue.offer(event);
        }

        /** Helper to retrieve all events that have been offered. */
        List<Serializable> drainEvents() {
            List<Serializable> list = new ArrayList<>();
            queue.drainTo(list);
            return list;
        }
    }

    /** -----------------------------------------------------------------------
     *  Simple ServerRunner that forwards every {@code accept()} call to a single
     *  client and records its running state.
     *  --------------------------------------------------------------------- */
    private static class TestRunner extends ContextAwareBase implements ServerRunner<RemoteReceiverClient>, Runnable {

        private final RemoteReceiverClient client;
        private volatile boolean running = true;

        TestRunner(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public void stop() throws IOException {
            running = false;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(client);
        }

        @Override
        public void run() {
            // No background work required for the unit tests
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // ContextBase is the standard concrete Context implementation used by Logback
        appender.setContext(new ContextBase());
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    // -------------------------------------------------------------------------
    //  Getter / Setter tests (port, backlog, address, clientQueueSize)
    // -------------------------------------------------------------------------
    @Test
    public void testPortBacklogAndClientQueueSizeAccessors() {
        appender.setPort(12345);
        appender.setBacklog(77);
        appender.setClientQueueSize(200);
        appender.setAddress("127.0.0.1");

        assertEquals(12345, appender.getPort());
        assertEquals(77, appender.getBacklog());
        assertEquals(200, appender.getClientQueueSize());
        assertEquals("127.0.0.1", appender.getAddress());
    }

    // -------------------------------------------------------------------------
    //  getInetAddress() – both the “null address” and a real address case
    // -------------------------------------------------------------------------
    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressResolvesCorrectly() throws Exception {
        appender.setAddress("localhost");
        InetAddress addr = appender.getInetAddress();
        assertNotNull(addr);
        // The host name should resolve to the loopback address on most JVMs
        assertTrue(addr.isLoopbackAddress() || addr.getHostName().equals("localhost"));
    }

    // -------------------------------------------------------------------------
    //  getServerSocketFactory() – ensure the default factory is returned
    // -------------------------------------------------------------------------
    @Test
    public void testGetServerSocketFactoryReturnsNonNull() throws Exception {
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory);
    }

    // -------------------------------------------------------------------------
    //  start() – verifies that the runner is created, set with a context and
    //  the appender becomes started.
    // -------------------------------------------------------------------------
    @Test
    public void testStartCreatesRunnerAndSetsRunningFlag() {
        assertFalse(appender.isStarted());
        appender.start();

        assertTrue(appender.isStarted());

        // The runner is the one we injected in the concrete test subclass
        assertTrue(appender.testRunner.isRunning());
        // The runner must have the same Context as the appender
        assertSame(appender.getContext(), appender.testRunner.getContext());
    }

    // -------------------------------------------------------------------------
    //  stop() – stops the runner and marks the appender as stopped
    // -------------------------------------------------------------------------
    @Test
    public void testStopStopsRunnerAndMarksAppenderStopped() throws Exception {
        appender.start();
        assertTrue(appender.isStarted());
        assertTrue(appender.testRunner.isRunning());

        appender.stop();

        assertFalse(appender.isStarted());
        assertFalse(appender.testRunner.isRunning());
    }

    // -------------------------------------------------------------------------
    //  append(event) – normal path: event is transformed and offered to the client
    // -------------------------------------------------------------------------
    @Test
    public void testAppendDeliversEventToClient() {
        appender.start(); // required because append() uses the runner
        String payload = "test-message";

        // use the public doAppend() which eventually calls the protected append()
        appender.doAppend(payload);

        List<Serializable> received = appender.testClient.drainEvents();
        assertEquals(1, received.size());
        assertEquals(payload, received.get(0));
    }

    // -------------------------------------------------------------------------
    //  append(null) – should be a no‑op and must not throw
    // -------------------------------------------------------------------------
    @Test
    public void testAppendIgnoresNullEvent() {
        appender.start();
        // nothing should happen, no exception must be thrown
        appender.doAppend(null);

        // client must not have received anything
        assertTrue(appender.testClient.drainEvents().isEmpty());
    }
}
