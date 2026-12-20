package ch.qos.logback.core.net.server;
import ch.qos.logback.core.AppenderBase;


import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /* -------------------------------------------------------
     * Helper / test concrete implementation
     * -----------------------------------------------------*/

    /** A minimal concrete implementation of the abstract class. */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                // simply return the string itself – it is already Serializable
                return event;
            }
        };

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** expose the protected append method for testing */
        void doAppend(String event) {
            super.append(event);
        }

        /* -----------------------------------------------------------------
         * The following two methods are overridden so that the test does not try
         * to create real network resources.  They return simple stub objects.
         * -----------------------------------------------------------------*/

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
                    return null;
                }

                @Override
                public void close() { }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                         Executor executor) {
            // The actual runner will be injected by the test via reflection,
            // so this method will never be called in the current test suite.
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            // Return a factory that creates a ServerSocket bound to an
            // automatically‑assigned (ephemeral) port – no external resources needed.
            return new ServerSocketFactory() {
                @Override
                public ServerSocket createServerSocket(int port, int backlog, InetAddress bindAddr) throws IOException {
                    return new ServerSocket(0); // port 0 => any free port
                }
            };
        }
    }

    /** Simple client implementation that records offered events. */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {
        private final List<Serializable> received = new ArrayList<>();

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            // not needed for the test
        }

        @Override
        public boolean offer(Serializable event) {
            received.add(event);
            return true;
        }

        List<Serializable> getReceived() {
            return received;
        }

        /* ----- ContextAware contract (no‑op) ----- */
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Simple runner that forwards the visitor to a pre‑configured client. */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {
        private final RemoteReceiverClient client;
        private boolean stopped = false;

        TestServerRunner(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public void run() {
            // not used in the current tests
        }

        @Override
        public boolean isRunning() {
            return false;
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(client);
        }

        boolean isStopped() {
            return stopped;
        }

        /* ----- ContextAware contract (no‑op) ----- */
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /* -------------------------------------------------------
     * 1.  Public getters / setters
     * -----------------------------------------------------*/

    @Test
    public void testPortGetterSetter() {
        TestAppender appender = new TestAppender();
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testBacklogGetterSetter() {
        TestAppender appender = new TestAppender();
        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());
    }

    @Test
    public void testAddressGetterSetter() {
        TestAppender appender = new TestAppender();
        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    @Test
    public void testClientQueueSizeGetterSetter() {
        TestAppender appender = new TestAppender();
        appender.setClientQueueSize(250);
        assertEquals(250, appender.getClientQueueSize());
    }

    /* -------------------------------------------------------
     * 2.  getInetAddress edge cases
     * -----------------------------------------------------*/

    @Test
    public void testGetInetAddressWhenAddressIsNullReturnsNull() throws UnknownHostException {
        TestAppender appender = new TestAppender();
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressValidHost() throws UnknownHostException {
        TestAppender appender = new TestAppender();
        appender.setAddress("localhost");
        InetAddress ia = appender.getInetAddress();
        assertNotNull(ia);
        // The exact address may vary (IPv4 vs IPv6) – we only check that a result is returned.
    }

    @Test(expected = UnknownHostException.class)
    public void testGetInetAddressInvalidHostThrows() throws UnknownHostException {
        TestAppender appender = new TestAppender();
        appender.setAddress("non.existing.host.invalid");
        appender.getInetAddress(); // should throw
    }

    /* -------------------------------------------------------
     * 3.  append(..) behaviour
     * -----------------------------------------------------*/

    @Test
    public void testAppendNullEventIsIgnored() throws Exception {
        TestAppender appender = new TestAppender();

        // inject a runner with a client that records offers
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerRunner runner = new TestServerRunner(client);
        injectRunner(appender, runner);

        // invoke append with a null event
        appender.doAppend(null);

        // client must not have received anything
        assertTrue(client.getReceived().isEmpty());
    }

    @Test
    public void testAppendValidEventIsOfferedToClient() throws Exception {
        TestAppender appender = new TestAppender();

        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerRunner runner = new TestServerRunner(client);
        injectRunner(appender, runner);

        String message = "test-message";
        appender.doAppend(message);

        List<Serializable> received = client.getReceived();
        assertEquals(1, received.size());
        assertEquals(message, received.get(0));
    }

    /* -------------------------------------------------------
     * 4.  stop() error handling (runner throws IOException)
     * -----------------------------------------------------*/

    @Test
    public void testStopHandlesIOExceptionFromRunner() throws Exception {
        TestAppender appender = new TestAppender();

        // a runner whose stop() throws IOException
        ServerRunner<RemoteReceiverClient> faultyRunner = new ServerRunner<RemoteReceiverClient>() {
            @Override public void run() {}
            @Override public boolean isRunning() { return false; }
            @Override public void stop() throws IOException { throw new IOException("forced"); }
            @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {}
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        // force the appender to believe it has been started
        forceStart(appender);
        injectRunner(appender, faultyRunner);

        // calling stop() must not propagate the IOException
        appender.stop(); // if an exception bubbles up the test would fail
        // No further assertions – the absence of an exception is the success criterion.
    }

    /* -------------------------------------------------------
     * Helper reflection utilities
     * -----------------------------------------------------*/

    /** Inject a ServerRunner into the private field of AbstractServerSocketAppender. */
    private static void injectRunner(AbstractServerSocketAppender<?> appender,
                                     ServerRunner<RemoteReceiverClient> runner) throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        f.set(appender, runner);
    }

    /** Force the internal 'started' flag of AppenderBase to true via reflection. */
    private static void forceStart(AppenderBase<?> appender) throws Exception {
        Field f = AppenderBase.class.getDeclaredField("started");
        f.setAccessible(true);
        f.setBoolean(appender, true);
    }
}
