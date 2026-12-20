package ch.qos.logback.core.net.server;
import ch.qos.logback.core.status.StatusManager;


import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.Closeable;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour</li>
 *   <li>Protected {@code configureClient} logic (exposed via a test‑specific subclass)</li>
 *   <li>Edge cases such as zero and negative queue sizes</li>
 *   <li>Null arguments to the constructor</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete stub implementations
 * of the library interfaces are created.
 */
public class RemoteReceiverServerRunnerTest {

    // -------------------------------------------------------------------------
    // Helper stub implementations
    // -------------------------------------------------------------------------

    /** Minimal {@link ServerListener} that returns a pre‑created client. */
    private static class StubServerListener implements ServerListener<RemoteReceiverClient> {
        private final RemoteReceiverClient clientToReturn;
        private boolean closed = false;

        StubServerListener(RemoteReceiverClient client) {
            this.clientToReturn = client;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (closed) {
                throw new IOException("Listener closed");
            }
            return clientToReturn;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /** Minimal {@link RemoteReceiverClient} that records the injected context and queue. */
    private static class StubRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;
        private boolean closed = false;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        public BlockingQueue<Serializable> getQueue() {
            return this.queue;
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
            // No‑op for the stub
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public void addStatus(Status status) {
            // No‑op for the stub
        }

        @Override
        public void addInfo(String msg) {
            // No‑op for the stub
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op for the stub
        }

        @Override
        public void addWarn(String msg) {
            // No‑op for the stub
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op for the stub
        }

        @Override
        public void addError(String msg) {
            // No‑op for the stub
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for the stub
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getDeclaredOrigin() {
            return null;
        }
    }

    /** Simple {@link Context} implementation used only for identity checks. */
    private static class StubContext implements Context {
        // All methods are no‑ops – we only need an instance.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaximumCallerDataDepth(int depth) {}
        @Override public int getMaximumCallerDataDepth() { return 0; }
    }

    /** Test‑specific subclass that makes the protected {@code configureClient} method public. */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {
        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                          Executor executor,
                                          int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        /** Expose the protected method for unit testing. */
        @Override
        public boolean configureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private Executor synchronousExecutor;

    @Before
    public void setUp() {
        // A simple executor that runs the runnable immediately – suitable for deterministic tests.
        synchronousExecutor = new Executor() {
            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
    }

    @After
    public void tearDown() {
        synchronousExecutor = null;
    }

    // -------------------------------------------------------------------------
    // 1. Public constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void constructor_assignsQueueSize_correctly() throws Exception {
        StubRemoteReceiverClient dummyClient = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(dummyClient);
        int expectedSize = 7;

        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, synchronousExecutor, expectedSize);

        // Use reflection to read the private final field 'clientQueueSize'
        Field sizeField = RemoteReceiverServerRunner.class.getDeclaredField("clientQueueSize");
        sizeField.setAccessible(true);
        int actualSize = (int) sizeField.get(runner);

        assertEquals("Queue size set via constructor should be stored", expectedSize, actualSize);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullListener_throwsNPE() {
        // The superclass does not guard against null, so a NPE is expected when we later invoke methods.
        new RemoteReceiverServerRunner(null, synchronousExecutor, 5);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullExecutor_throwsNPE() {
        StubRemoteReceiverClient dummyClient = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(dummyClient);
        new RemoteReceiverServerRunner(listener, null, 5);
    }

    // -------------------------------------------------------------------------
    // 2. configureClient basic functionality
    // -------------------------------------------------------------------------

    @Test
    public void configureClient_setsContextAndQueue() {
        int queueSize = 4;
        StubRemoteReceiverClient client = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(client);
        TestableRemoteReceiverServerRunner runner = new TestableRemoteReceiverServerRunner(listener, synchronousExecutor, queueSize);

        // Provide a stub context and verify it is transferred to the client
        StubContext stubContext = new StubContext();
        runner.setContext(stubContext); // method inherited from ContextAwareBase

        boolean result = runner.configureClient(client);

        assertTrue("configureClient should return true", result);
        assertSame("Client should receive the same Context instance", stubContext, client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("Client queue must be initialised", queue);
        assertThat(queue, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity must match the size supplied to the runner", queueSize, ((ArrayBlockingQueue<?>) queue).remainingCapacity() + queue.size());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case tests for queue size
    // -------------------------------------------------------------------------

    @Test
    public void configureClient_withZeroQueueSize_createsEmptyQueue() {
        int zeroSize = 0;
        StubRemoteReceiverClient client = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(client);
        TestableRemoteReceiverServerRunner runner = new TestableRemoteReceiverServerRunner(listener, synchronousExecutor, zeroSize);

        runner.setContext(new StubContext());

        boolean result = runner.configureClient(client);
        assertTrue(result);
        assertNotNull("Queue should be created even when size is zero", client.getQueue());
        assertEquals("Queue capacity must be zero", 0, client.getQueue().remainingCapacity());
    }

    @Test
    public void configureClient_withNegativeQueueSize_throwsIllegalArgumentException() {
        int negativeSize = -3;
        StubRemoteReceiverClient client = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(client);
        TestableRemoteReceiverServerRunner runner = new TestableRemoteReceiverServerRunner(listener, synchronousExecutor, negativeSize);

        runner.setContext(new StubContext());

        try {
            runner.configureClient(client);
            fail("Expected IllegalArgumentException when a negative queue size is used");
        } catch (IllegalArgumentException e) {
            // Expected outcome – ArrayBlockingQueue validates capacity > 0
            assertThat(e.getMessage(), containsString("capacity"));
        }
    }

    // -------------------------------------------------------------------------
    // 4. Inherited behaviour sanity checks (optional but lightweight)
    // -------------------------------------------------------------------------

    @Test
    public void isRunning_initiallyFalse() {
        StubRemoteReceiverClient dummyClient = new StubRemoteReceiverClient();
        ServerListener<RemoteReceiverClient> listener = new StubServerListener(dummyClient);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, synchronousExecutor, 1);
        assertFalse("A freshly created runner must not be running", runner.isRunning());
    }

    @Test
    public void stop_doesNotThrow_whenListenerIsClosed() throws Exception {
        StubRemoteReceiverClient dummyClient = new StubRemoteReceiverClient();
        StubServerListener listener = new StubServerListener(dummyClient);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, synchronousExecutor, 1);

        // Close the listener to simulate a shutdown scenario
        listener.close();

        // stop() may throw IOException per the contract; we assert that no exception propagates here.
        runner.stop();
    }
}
