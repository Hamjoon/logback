package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /** Simple concrete implementation of the abstract class under test. */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        /** expose the runner created by the super‑class for assertions */
        TestServerRunner testRunner;

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    // simply return the string (String implements Serializable)
                    return event;
                }
            };
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // a dummy listener – the test runner never uses it
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
                    return null;
                }

                @Override
                public void close() {
                    // no‑op
                }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                       Executor executor) {
            testRunner = new TestServerRunner();
            testRunner.setContext(getContext());
            return testRunner;
        }
    }

    /** Minimal in‑memory implementation of ServerRunner used by the tests. */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        private volatile boolean stopped = false;
        private volatile ClientVisitor<RemoteReceiverClient> lastVisitor;
        private ContextBase context;

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // ContextBase is a concrete implementation of Context
            this.context = (ContextBase) context;
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return context;
        }

        @Override
        public void run() {
            // do nothing – the real runner would accept connections
        }

        @Override
        public boolean isRunning() {
            return !stopped;
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            this.lastVisitor = visitor;
        }

        /** Helper for the test to retrieve the visitor supplied by the appender. */
        ClientVisitor<RemoteReceiverClient> getLastVisitor() {
            return lastVisitor;
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /** Simple client that records the last offered event. */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {

        private volatile Serializable offeredEvent;
        private ContextBase context;

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // not needed for the test
        }

        @Override
        public boolean offer(Serializable event) {
            this.offeredEvent = event;
            return true;
        }

        Serializable getOfferedEvent() {
            return offeredEvent;
        }

        // ----- ContextAware methods -----
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            this.context = (ContextBase) context;
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return context;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
        // use a real ContextBase – its executor service runs tasks in a new thread,
        // which is fine because our TestServerRunner.run() does nothing.
        appender.setContext(new ContextBase());
    }

    @Test
    public void testGetterAndSetterPortBacklogAddressClientQueueSize() {
        appender.setPort(1234);
        assertEquals(1234, appender.getPort());

        appender.setBacklog(77);
        assertEquals(77, appender.getBacklog());

        appender.setAddress("localhost");
        assertEquals("localhost", appender.getAddress());

        appender.setClientQueueSize(256);
        assertEquals(256, appender.getClientQueueSize());
    }

    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressWhenAddressIsValid() throws Exception {
        appender.setAddress("127.0.0.1");
        InetAddress address = appender.getInetAddress();
        assertNotNull(address);
        assertEquals(InetAddress.getByName("127.0.0.1"), address);
    }

    @Test
    public void testAppendIgnoresNullEvent() {
        // start the appender so that runner is initialised
        appender.start();
        TestServerRunner runner = appender.testRunner;
        assertNotNull(runner);

        // call append with null – should not touch the runner
        appender.append(null);
        assertNull(runner.getLastVisitor());
    }

    @Test
    public void testAppendOffersEventToClientViaVisitor() {
        appender.start();
        TestServerRunner runner = appender.testRunner;
        assertNotNull(runner);

        String testMessage = "test‑event";
        appender.append(testMessage);

        // the appender should have called runner.accept(..)
        ClientVisitor<RemoteReceiverClient> visitor = runner.getLastVisitor();
        assertNotNull("Visitor must have been supplied to the runner", visitor);

        // simulate a client that receives the event
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        visitor.visit(client);

        // the client must have received the same String (which is Serializable)
        assertEquals(testMessage, client.getOfferedEvent());
    }

    @Test
    public void testStartCreatesRunnerAndMarksAppenderStarted() {
        assertFalse(appender.isStarted());

        appender.start();

        // after start the runner created by our overridden method must be present
        assertNotNull("Runner should have been created", appender.testRunner);
        // the runner's run() method is a no‑op, but the executor will have called it.
        // we can only assert that the appender is now started.
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartIsIdempotent() {
        appender.start();
        TestServerRunner firstRunner = appender.testRunner;
        assertTrue(appender.isStarted());

        // second call to start must not replace the runner
        appender.start();
        assertSame("Runner must stay the same after a second start()", firstRunner, appender.testRunner);
    }

    @Test
    public void testStopStopsRunnerAndMarksAppenderStopped() throws Exception {
        appender.start();
        assertTrue(appender.isStarted());
        TestServerRunner runner = appender.testRunner;
        assertNotNull(runner);
        assertFalse(runner.isStopped());

        appender.stop();

        assertTrue("Runner should have been stopped", runner.isStopped());
        assertFalse("Appender must no longer be started", appender.isStarted());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() throws Exception {
        // ensure appender is not started
        assertFalse(appender.isStarted());
        // calling stop should not throw and should leave state unchanged
        appender.stop();
        assertFalse(appender.isStarted());
    }
}
