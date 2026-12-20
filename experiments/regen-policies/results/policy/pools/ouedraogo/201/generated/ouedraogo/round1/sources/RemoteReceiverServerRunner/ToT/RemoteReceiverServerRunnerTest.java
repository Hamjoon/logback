package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * <p>These tests focus on the behaviour that can be exercised without
 * relying on the internal implementation of {@link ConcurrentServerRunner}
 * (which is part of the library under test).  The tests therefore use concrete
 * test doubles for the {@link ServerListener} and {@link RemoteReceiverClient}
 * interfaces instead of mocks, as mandated by the exercise description.</p>
 *
 * <p>The suite covers:</p>
 * <ul>
 *   <li>Correct construction and propagation of the {@code clientQueueSize}
 *       parameter to the queue created for each client.</li>
 *   <li>Propagation of the runner's {@link Context} to the client.</li>
 *   <li>Handling of edge‑cases such as a zero‑capacity queue and a {@code null}
 *       client argument.</li>
 *   <li>Visibility of the running flag via the protected {@code setRunning}
 *       method.</li>
 * </ul>
 */
public class RemoteReceiverServerRunnerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * The real Logback {@code Context} interface contains many methods;
     * for the purpose of these tests only the ability to be instantiated
     * and passed around is needed, so all methods are no‑ops.
     */
    private static class DummyContext implements Context {
        // No‑op implementations; the interface has many methods, but they are
        // not used by the code under test.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.status.Status> getStatusManager() { return null; }
        @Override public ch.qos.logback.core.spi.PropertyContainer getPropertyContainer() { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setFrameworkPackages(String packages) {}
        @Override public String getFrameworkPackages() { return null; }
        @Override public void setName(String name) {}
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
    }

    /**
     * Simple {@link RemoteReceiverClient} implementation that records the
     * context and the queue that are injected by {@link RemoteReceiverServerRunner}.
     */
    private static class DummyRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {

        private BlockingQueue<Serializable> queue;

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        public BlockingQueue<Serializable> getQueue() {
            return queue;
        }

        @Override
        public boolean offer(Serializable event) {
            if (queue == null) {
                return false;
            }
            return queue.offer(event);
        }

        @Override
        public void run() {
            // No‑op for the test
        }

        @Override
        public void close() {
            // No‑op for the test
        }
    }

    /**
     * Minimal {@link ServerListener} that supplies a pre‑created client
     * instance when {@code acceptClient()} is invoked.
     */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {

        private final RemoteReceiverClient clientToReturn;
        private boolean closed = false;

        DummyServerListener(RemoteReceiverClient client) {
            this.clientToReturn = client;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return clientToReturn;
        }

        @Override
        public void close() {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /**
     * Subclass of {@link RemoteReceiverServerRunner} that exposes the protected
     * {@code configureClient} and {@code setRunning} methods for testing.
     */
    private static class TestableRemoteReceiverServerRunner
            extends RemoteReceiverServerRunner {

        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                           Executor executor,
                                           int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        @Override
        public boolean configureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }

        public void exposeSetRunning(boolean running) {
            setRunning(running);
        }
    }

    // -------------------------------------------------------------------------
    // Helper to create a runner with a dummy listener and a single‑thread executor.
    // -------------------------------------------------------------------------
    private TestableRemoteReceiverServerRunner createRunner(int queueSize,
                                                            DummyRemoteReceiverClient client) {
        ServerListener<RemoteReceiverClient> listener = new DummyServerListener(client);
        Executor executor = Executors.newSingleThreadExecutor();
        return new TestableRemoteReceiverServerRunner(listener, executor, queueSize);
    }

    // -------------------------------------------------------------------------
    // Test: normal configuration of a client
    // -------------------------------------------------------------------------
    @Test
    public void configureClient_setsContextAndCreatesQueueWithCorrectCapacity() {
        // Arrange
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        TestableRemoteReceiverServerRunner runner = createRunner(7, client);
        DummyContext ctx = new DummyContext();
        runner.setContext(ctx); // ContextAwareBase method

        // Act
        boolean result = runner.configureClient(client);

        // Assert
        assertTrue("configureClient should return true", result);
        assertSame("Client should receive the same Context as the runner", ctx, client.getContext());
        assertNotNull("Client queue must not be null", client.getQueue());
        assertTrue("Queue must be an ArrayBlockingQueue",
                client.getQueue() instanceof ArrayBlockingQueue);
        // Verify the capacity – ArrayBlockingQueue does not expose capacity directly,
        // but we can infer it by trying to add elements up to the expected size.
        BlockingQueue<Serializable> q = client.getQueue();
        for (int i = 0; i < 7; i++) {
            assertTrue("Queue should accept element " + i, q.offer("event-" + i));
        }
        // The 8th element must be rejected because the capacity is 7.
        assertFalse("Queue should be full after 7 elements", q.offer("overflow"));
    }

    // -------------------------------------------------------------------------
    // Test: zero‑capacity queue should cause IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void configureClient_withZeroQueueSize_throwsException() {
        // Arrange
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        TestableRemoteReceiverServerRunner runner = createRunner(0, client);

        // Act
        runner.configureClient(client);

        // Exception is expected
    }

    // -------------------------------------------------------------------------
    // Test: null client argument results in NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void configureClient_withNullClient_throwsNullPointerException() {
        // Arrange
        TestableRemoteReceiverServerRunner runner = createRunner(5, null);

        // Act
        runner.configureClient(null);
    }

    // -------------------------------------------------------------------------
    // Test: running flag visibility through protected setRunning()
    // -------------------------------------------------------------------------
    @Test
    public void runningFlag_canBeToggledViaProtectedMethod() {
        // Arrange
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        TestableRemoteReceiverServerRunner runner = createRunner(3, client);

        // Initially not running
        assertFalse("Runner should be initially not running", runner.isRunning());

        // Act – turn on
        runner.exposeSetRunning(true);
        assertTrue("Runner should report running after setRunning(true)", runner.isRunning());

        // Act – turn off
        runner.exposeSetRunning(false);
        assertFalse("Runner should report not running after setRunning(false)", runner.isRunning());
    }

    // -------------------------------------------------------------------------
    // Test: ensure that the ServerListener is closed when the runner is stopped.
    // -------------------------------------------------------------------------
    @Test
    public void stop_closesListener() throws IOException {
        // Arrange
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(client);
        Executor executor = Executors.newSingleThreadExecutor();
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 4);

        // Act
        runner.stop();

        // Assert
        assertTrue("Listener should be closed after runner.stop()", listener.isClosed());
    }
}
