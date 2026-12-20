package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /* --------------------------------------------------------------
     * Helper classes used only by the tests
     * ------------------------------------------------------------ */

    /** A very small {@link ExecutorService} that runs every task in the calling thread. */
    private static class DirectExecutorService extends AbstractExecutorService {
        @Override
        public void shutdown() { }

        @Override
        public List<Runnable> shutdownNow() {
            return Collections.emptyList();
        }

        @Override
        public boolean isShutdown() {
            return false;
        }

        @Override
        public boolean isTerminated() {
            return false;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return true;
        }

        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Minimal {@link Context} implementation – only the methods needed by the
     *  AppenderBase hierarchy are provided. All other methods are no‑ops. */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = new DirectExecutorService();

        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public void removeObject(String key) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return false; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(Object o) { }
        @Override public void deregister(Object o) { }
        @Override public boolean isRegistered(Object o) { return false; }
    }

    /** Dummy {@link RemoteReceiverClient} that records the last offered object. */
    private static class DummyRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {
        private Serializable lastOffered;

        @Override public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) { }

        @Override public boolean offer(Serializable event) {
            lastOffered = event;
            return true;
        }

        public Serializable getLastOffered() {
            return lastOffered;
        }
    }

    /** Minimal {@link ServerListener} – its methods are never used in the tests. */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        @Override public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return null;
        }
        @Override public void close() { }
    }

    /** Test {@link ServerRunner} that immediately invokes the visitor with a dummy client. */
    private static class TestServerRunner extends ContextAwareBase implements ServerRunner<RemoteReceiverClient> {
        private final Executor executor;
        private volatile boolean stopped = false;
        private final DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();

        TestServerRunner(Executor executor) {
            this.executor = executor;
        }

        @Override public void run() {
            // No background work needed for the tests.
        }

        @Override public boolean isRunning() {
            return !stopped;
        }

        @Override public void stop() throws IOException {
            stopped = true;
        }

        @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            // The real implementation would enqueue the visitor; for the test we invoke it directly.
            visitor.visit(dummyClient);
        }

        public DummyRemoteReceiverClient getDummyClient() {
            return dummyClient;
        }
    }

    /** Concrete subclass of {@link AbstractServerSocketAppender} used for testing. */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private boolean postProcessed = false;
        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override public Serializable transform(String event) {
                return event; // String already implements Serializable
            }
        };

        @Override protected void postProcessEvent(String event) {
            postProcessed = true;
        }

        @Override protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        public boolean isPostProcessed() {
            return postProcessed;
        }

        @Override protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Use a dummy listener – the socket is never used in the tests.
            return new DummyServerListener();
        }

        @Override protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                                 Executor executor) {
            // Return our test runner so we can inspect interactions.
            return new TestServerRunner(executor);
        }

        public TestServerRunner getTestRunner() {
            // The runner field in the super‑class is private; we retrieve it via reflection.
            try {
                java.lang.reflect.Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
                f.setAccessible(true);
                return (TestServerRunner) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------
     * Actual test cases
     * ------------------------------------------------------------ */

    @Test
    public void testGetterAndSetterBehaviour() {
        TestAppender appender = new TestAppender();

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());

        appender.setClientQueueSize(777);
        assertEquals(777, appender.getClientQueueSize());

        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    @Test
    public void testInetAddressResolution() throws UnknownHostException {
        TestAppender appender = new TestAppender();

        // When address is null the method should return null
        assertNull(appender.getInetAddress());

        // When a valid address is supplied we should get the corresponding InetAddress
        appender.setAddress("127.0.0.1");
        InetAddress addr = appender.getInetAddress();
        assertNotNull(addr);
        assertEquals("127.0.0.1", addr.getHostAddress());
    }

    @Test
    public void testStartAndStopLifecycle() {
        TestAppender appender = new TestAppender();
        appender.setContext(new SimpleContext());

        // start should initialise the runner and mark the appender as started
        appender.start();
        assertTrue(appender.isStarted());

        TestServerRunner runner = appender.getTestRunner();
        assertNotNull(runner);
        assertTrue(runner.isRunning());

        // invoking start a second time must be a no‑op (runner should stay the same)
        TestServerRunner runnerBefore = runner;
        appender.start();
        assertSame(runnerBefore, appender.getTestRunner());

        // stop should shut the runner down and clear the started flag
        appender.stop();
        assertFalse(appender.isStarted());
        assertFalse(runner.isRunning());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        TestAppender appender = new TestAppender();
        appender.setContext(new SimpleContext());

        // calling stop before start must not throw an exception
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testAppendIgnoresNullEvent() {
        TestAppender appender = new TestAppender();
        appender.setContext(new SimpleContext());
        appender.start();

        TestServerRunner runner = appender.getTestRunner();
        DummyRemoteReceiverClient client = runner.getDummyClient();

        // No event – nothing should be offered to the client
        appender.append(null);
        assertNull(client.getLastOffered());
        assertFalse(appender.isPostProcessed());
    }

    @Test
    public void testAppendProcessesEventAndDeliversToClient() {
        TestAppender appender = new TestAppender();
        appender.setContext(new SimpleContext());
        appender.start();

        TestServerRunner runner = appender.getTestRunner();
        DummyRemoteReceiverClient client = runner.getDummyClient();

        String testMessage = "test-event";

        appender.append(testMessage);

        // postProcessEvent should have been called
        assertTrue(appender.isPostProcessed());

        // The client must have received the same string (as a Serializable)
        assertEquals(testMessage, client.getLastOffered());
    }
}
