package ch.qos.logback.core.net.server;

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
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractServerSocketAppender}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public getters / setters</li>
 *   <li>Normal start / stop lifecycle</li>
 *   <li>Edge cases: start when already started, stop when not started</li>
 *   <li>Exception handling in start() and stop()</li>
 *   <li>append() behaviour (null events, transformation, visitor interaction)</li>
 *   <li>getInetAddress() edge cases (null address, malformed address)</li>
 * </ul>
 *
 * A concrete test implementation {@code TestAppender} is provided that supplies
 * simple implementations for the abstract methods and overrides the socket‑factory
 * related methods so that no real network resources are used.
 */
public class AbstractServerSocketAppenderTest {

    /** Simple concrete subclass used for testing. */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        /** Flags used by the test to verify internal calls. */
        boolean postProcessCalled = false;
        boolean errorLogged = false;
        String errorMessage = null;
        Exception errorException = null;

        /** A deterministic PST – returns the original string as a Serializable. */
        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                return event;
            }
        };

        /** The stub runner that will be injected by the overridden factory methods. */
        StubServerRunner stubRunner = new StubServerRunner();

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** Override to supply a ServerSocketFactory that returns a stub ServerSocket. */
        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port) throws IOException {
                    return new StubServerSocket(port);
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                    return new StubServerSocket(port);
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                    return new StubServerSocket(port);
                }
            };
        }

        /** Override to use our stub listener (the listener itself is not used by the tests). */
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return new StubServerListener();
        }

        /** Override to use the stub runner that we control. */
        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                          Executor executor) {
            stubRunner.setListener(listener);
            stubRunner.setExecutor(executor);
            return stubRunner;
        }

        /** Capture errors instead of sending them to the real StatusManager. */
        @Override
        public void addError(String msg, Throwable ex) {
            errorLogged = true;
            errorMessage = msg;
            errorException = (ex instanceof Exception) ? (Exception) ex : null;
        }

        @Override
        public void addError(String msg) {
            errorLogged = true;
            errorMessage = msg;
        }
    }

    /** Minimal stub of {@link ServerSocket}. */
    private static class StubServerSocket extends ServerSocket {
        private final int port;

        StubServerSocket(int port) throws IOException {
            this.port = port;
        }

        @Override
        public int getLocalPort() {
            return port;
        }

        @Override
        public InetAddress getInetAddress() {
            return null; // not needed for the tests
        }
    }

    /** Minimal stub of {@link ServerListener}. */
    private static class StubServerListener implements ServerListener<RemoteReceiverClient> {
        @Override
        public RemoteReceiverClient acceptClient() {
            return null; // not exercised by the tests
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /** Minimal stub of {@link RemoteReceiverClient}. */
    private static class StubClient implements RemoteReceiverClient {
        final List<Serializable> received = new ArrayList<>();

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // no‑op for the test
        }

        @Override
        public boolean offer(Serializable event) {
            received.add(event);
            return true;
        }

        // ----- ContextAware methods (delegated to a dummy context) -----
        private final ContextBase dummyContext = new ContextBase();

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            dummyContext.setContext(context);
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return dummyContext;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            dummyContext.addStatus(status);
        }

        @Override
        public void addInfo(String msg) {
            dummyContext.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            dummyContext.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            dummyContext.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            dummyContext.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            dummyContext.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            dummyContext.addError(msg, ex);
        }
    }

    /** Stub implementation of {@link ServerRunner}. */
    private static class StubServerRunner implements ServerRunner<RemoteReceiverClient> {
        private ServerListener<RemoteReceiverClient> listener;
        private Executor executor;
        private volatile boolean running = false;
        private volatile boolean stopped = false;
        private ClientVisitor<RemoteReceiverClient> lastVisitor = null;

        void setListener(ServerListener<RemoteReceiverClient> listener) {
            this.listener = listener;
        }

        void setExecutor(Executor executor) {
            this.executor = executor;
        }

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
            running = false;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            // store the visitor so the test can invoke it later
            this.lastVisitor = visitor;
        }

        /** Helper used by the test to trigger the visitor against a stub client. */
        void invokeVisitor(StubClient client) {
            if (lastVisitor != null) {
                lastVisitor.visit(client);
            }
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op – not needed for the test
        }

        @Override
        public void run() {
            running = true;
            // the real runner would block waiting for clients; we do nothing.
        }
    }

    private TestAppender appender;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        // give the context a simple single‑thread executor (the default executor service)
        context.setExecutorService(Executors.newSingleThreadExecutor());
        appender = new TestAppender();
        appender.setContext(context);
    }

    /* --------------------------------------------------------------
     *  Public getter / setter tests
     * -------------------------------------------------------------- */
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

    /* --------------------------------------------------------------
     *  getInetAddress() edge cases
     * -------------------------------------------------------------- */
    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test(expected = java.net.UnknownHostException.class)
    public void testGetInetAddressWithInvalidHost() throws Exception {
        appender.setAddress("invalid.host.name");
        appender.getInetAddress(); // should throw UnknownHostException
    }

    /* --------------------------------------------------------------
     *  Lifecycle tests (start / stop)
     * -------------------------------------------------------------- */
    @Test
    public void testNormalStartAndStop() {
        // start
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Runner must have been created", appender.stubRunner);
        assertTrue("Runner must be running after start()", appender.stubRunner.isRunning());

        // stop
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
        assertTrue("Runner stop() must have been called", appender.stubRunner.stopped);
    }

    @Test
    public void testStartWhenAlreadyStartedDoesNothing() {
        appender.start();
        assertTrue(appender.isStarted());

        // reset flags to detect a second start
        appender.stubRunner.running = false;
        appender.start(); // second call – should be ignored
        // runner should still be the same instance and remain in the state set by the first start
        assertTrue(appender.stubRunner.isRunning());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        assertFalse(appender.isStarted());
        appender.stop(); // should be a no‑op, no exception
        assertFalse(appender.isStarted());
        // no error should have been logged
        assertFalse(appender.errorLogged);
    }

    @Test
    public void testStartHandlesExceptionFromFactory() throws Exception {
        // Create a subclass that throws from getServerSocketFactory()
        TestAppender broken = new TestAppender() {
            @Override
            protected ServerSocketFactory getServerSocketFactory() throws Exception {
                throw new RuntimeException("factory failure");
            }
        };
        broken.setContext(context);
        broken.start();

        assertFalse("Appender must not be started after factory failure", broken.isStarted());
        assertTrue("Error must have been logged", broken.errorLogged);
        assertThat(broken.errorMessage, Matchers.containsString("server startup error"));
        assertNotNull(broken.errorException);
    }

    @Test
    public void testStopHandlesIOExceptionFromRunner() throws Exception {
        // Make the runner throw when stop() is called
        StubServerRunner badRunner = new StubServerRunner() {
            @Override
            public void stop() throws IOException {
                throw new IOException("stop failure");
            }
        };
        TestAppender broken = new TestAppender() {
            @Override
            protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                          Executor executor) {
                badRunner.setListener(listener);
                badRunner.setExecutor(executor);
                return badRunner;
            }
        };
        broken.setContext(context);
        broken.start();
        assertTrue(broken.isStarted());

        broken.stop();

        // appender should have logged the shutdown error but still be marked as stopped
        assertFalse(broken.isStarted());
        assertTrue(broken.errorLogged);
        assertThat(broken.errorMessage, Matchers.containsString("server shutdown error"));
        assertNotNull(broken.errorException);
    }

    /* --------------------------------------------------------------
     *  append() behaviour
     * -------------------------------------------------------------- */
    @Test
    public void testAppendIgnoresNullEvent() {
        appender.start();
        // reset flag before invoking append
        appender.postProcessCalled = false;
        appender.append(null);
        assertFalse("postProcessEvent must not be called for null", appender.postProcessCalled);
        // the runner should not have received a visitor
        assertNull(appender.stubRunner.lastVisitor);
    }

    @Test
    public void testAppendProcessesEventAndOffersToClient() {
        appender.start();
        String testMsg = "test-message";

        // invoke append – this will store a visitor in the stub runner
        appender.append(testMsg);

        // verify that postProcessEvent was called
        assertTrue("postProcessEvent must be called for non‑null event", appender.postProcessCalled);

        // create a stub client and trigger the visitor
        StubClient client = new StubClient();
        appender.stubRunner.invokeVisitor(client);

        // the client must have received the transformed event (the original string)
        assertEquals(1, client.received.size());
        assertEquals(testMsg, client.received.get(0));
    }

    @Test
    public void testAppendDoesNotFailWhenRunnerIsNull() {
        // simulate a broken start where runner is not created
        TestAppender broken = new TestAppender() {
            @Override
            protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                          Executor executor) {
                return null; // force runner to be null
            }
        };
        broken.setContext(context);
        broken.start(); // start succeeds (runner is null but start does not use it yet)

        // now call append – it should simply return without NPE
        broken.append("msg");
        // No exception means the test passes
    }

    /* --------------------------------------------------------------
     *  Miscellaneous sanity checks
     * -------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrow() {
        // toString is inherited from Object/AppenderBase – just ensure it works
        assertNotNull(appender.toString());
    }
}
