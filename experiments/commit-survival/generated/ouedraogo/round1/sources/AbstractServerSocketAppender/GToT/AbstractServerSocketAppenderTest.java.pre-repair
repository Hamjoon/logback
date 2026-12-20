package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementation of the abstract class under test.
     * --------------------------------------------------------------------- */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final TestServerRunner runner = new TestServerRunner();

        // simple transformer – returns the string itself (String implements Serializable)
        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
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

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            // we ignore the listener – the test runner works without it
            runner.setExecutor(executor);
            return runner;
        }

        // expose protected getInetAddress for testing
        InetAddress invokeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }

        // expose the runner for assertions
        TestServerRunner getTestRunner() {
            return runner;
        }
    }

    /* --------------------------------------------------------------------- *
     * Minimal dummy client used by the TestServerRunner.
     * --------------------------------------------------------------------- */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {

        final List<Serializable> received = new ArrayList<>();

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // no‑op – not needed for the test
        }

        @Override
        public boolean offer(Serializable event) {
            received.add(event);
            return true;
        }

        // ContextAware methods – simple no‑op implementations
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

    /* --------------------------------------------------------------------- *
     * Simple ServerRunner implementation that records accept calls.
     * --------------------------------------------------------------------- */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        private volatile boolean running = false;
        private Executor executor;
        private final TestRemoteReceiverClient client = new TestRemoteReceiverClient();

        void setExecutor(Executor executor) {
            this.executor = executor;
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
            // the runner forwards the visitor to a single test client
            visitor.visit(client);
        }

        @Override
        public void run() {
            running = true;
        }

        TestRemoteReceiverClient getClient() {
            return client;
        }
    }

    private TestAppender appender;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        // use a synchronous executor so that runner.run() is executed immediately
        ExecutorService exec = Executors.newSingleThreadExecutor();
        context.setExecutorService(exec);
        appender = new TestAppender();
        appender.setContext(context);
        // use an OS‑assigned free port (0) to avoid binding conflicts
        appender.setPort(0);
    }

    /* --------------------------------------------------------------------- *
     * 1. Simple getter / setter verification
     * --------------------------------------------------------------------- */
    @Test
    public void testPortGetterSetter() {
        appender.setPort(1234);
        assertEquals(1234, appender.getPort());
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

    /* --------------------------------------------------------------------- *
     * 2. start() – normal operation
     * --------------------------------------------------------------------- */
    @Test
    public void testStartCreatesRunnerAndExecutesIt() {
        assertFalse(appender.isStarted());
        appender.start();
        assertTrue(appender.isStarted());

        TestServerRunner runner = appender.getTestRunner();
        // the executor runs the runner, therefore it should be marked as running
        assertTrue(runner.isRunning());
    }

    /* --------------------------------------------------------------------- *
     * 3. start() when already started – should be a no‑op
     * --------------------------------------------------------------------- */
    @Test
    public void testStartWhenAlreadyStartedDoesNothing() {
        appender.start();
        assertTrue(appender.isStarted());

        // capture the runner reference before the second start
        TestServerRunner firstRunner = appender.getTestRunner();
        appender.start(); // second call
        assertSame(firstRunner, appender.getTestRunner());
    }

    /* --------------------------------------------------------------------- *
     * 4. stop() – normal operation
     * --------------------------------------------------------------------- */
    @Test
    public void testStopStopsRunner() throws IOException {
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());

        TestServerRunner runner = appender.getTestRunner();
        assertFalse(runner.isRunning());
    }

    /* --------------------------------------------------------------------- *
     * 5. stop() when not started – should be a no‑op and not throw
     * --------------------------------------------------------------------- */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        assertFalse(appender.isStarted());
        // should not throw
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     * 6. append() – normal flow (non‑null event)
     * --------------------------------------------------------------------- */
    @Test
    public void testAppendDeliversEventToClient() {
        appender.start();
        String testMsg = "hello-world";

        // use doAppend (public) which delegates to protected append()
        appender.doAppend(testMsg);

        TestRemoteReceiverClient client = appender.getTestRunner().getClient();
        assertEquals(1, client.received.size());
        assertEquals(testMsg, client.received.get(0));
    }

    /* --------------------------------------------------------------------- *
     * 7. append() – null event should be ignored
     * --------------------------------------------------------------------- */
    @Test
    public void testAppendIgnoresNullEvent() {
        appender.start();

        appender.doAppend(null); // should be a no‑op

        TestRemoteReceiverClient client = appender.getTestRunner().getClient();
        assertTrue(client.received.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 8. getInetAddress() – null address returns null
     * --------------------------------------------------------------------- */
    @Test
    public void testGetInetAddressWhenAddressIsNull() throws UnknownHostException {
        appender.setAddress(null);
        assertNull(appender.invokeGetInetAddress());
    }

    /* --------------------------------------------------------------------- *
     * 9. getInetAddress() – valid address resolves correctly
     * --------------------------------------------------------------------- */
    @Test
    public void testGetInetAddressResolvesValidAddress() throws UnknownHostException {
        appender.setAddress("127.0.0.1");
        InetAddress addr = appender.invokeGetInetAddress();
        assertNotNull(addr);
        assertEquals("127.0.0.1", addr.getHostAddress());
    }

    /* --------------------------------------------------------------------- *
     * 10. getInetAddress() – unknown host throws UnknownHostException
     * --------------------------------------------------------------------- */
    @Test(expected = UnknownHostException.class)
    public void testGetInetAddressThrowsOnInvalidHost() throws UnknownHostException {
        appender.setAddress("non.existent.host.invalid");
        appender.invokeGetInetAddress(); // should throw
    }

    /* --------------------------------------------------------------------- *
     * 11. start() with failing ServerSocketFactory – appender must stay stopped
     * --------------------------------------------------------------------- */
    private static class FailingFactoryAppender extends TestAppender {
        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            throw new Exception("simulated factory failure");
        }
    }

    @Test
    public void testStartHandlesServerSocketFactoryFailureGracefully() {
        FailingFactoryAppender failingAppender = new FailingFactoryAppender();
        failingAppender.setContext(context);
        failingAppender.setPort(0);
        failingAppender.start();
        // start should have caught the exception and NOT marked the appender as started
        assertFalse(failingAppender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     * 12. Verify that postProcessEvent is invoked (via a spy subclass)
     * --------------------------------------------------------------------- */
    private static class HookAppender extends AbstractServerSocketAppender<String> {

        boolean postProcessCalled = false;

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return event -> event;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            // simple runner that does nothing – we only care about postProcessEvent
            return new ServerRunner<RemoteReceiverClient>() {
                @Override public boolean isRunning() { return false; }
                @Override public void stop() {}
                @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {}
                @Override public void run() {}
            };
        }

        // expose for the test
        boolean wasPostProcessCalled() {
            return postProcessCalled;
        }
    }

    @Test
    public void testPostProcessEventIsInvokedDuringAppend() {
        HookAppender hookAppender = new HookAppender();
        hookAppender.setContext(context);
        hookAppender.start();

        hookAppender.doAppend("test-event");
        assertTrue("postProcessEvent should have been called", hookAppender.wasPostProcessCalled());
    }
}
