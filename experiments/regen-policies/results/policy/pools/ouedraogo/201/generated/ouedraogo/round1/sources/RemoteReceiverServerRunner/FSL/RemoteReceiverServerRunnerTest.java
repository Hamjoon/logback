package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAwareBase;


import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.BlockingQueue;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * The tests verify:
 * <ul>
 *   <li>that {@code configureClient} correctly sets the context and creates a queue
 *       with the expected capacity.</li>
 *   <li>that {@code configureClient} returns {@code true} (the contract of the
 *       overridden method).</li>
 *   <li>the protected {@code setRunning} / {@code isRunning} behaviour inherited
 *       from {@link ConcurrentServerRunner}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; simple concrete stubs are provided for
 * the library interfaces that are required to instantiate a {@code RemoteReceiverServerRunner}.
 */
public class RemoteReceiverServerRunnerTest {

    /* -------------------------------------------------------------
     * Minimal concrete implementations of the library interfaces
     * ------------------------------------------------------------- */

    /**
     * Simple {@link RemoteReceiverClient} implementation that records the
     * context and the queue that are injected by the runner.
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
            return queue != null && queue.offer(event);
        }

        // ----- Client contract -----
        @Override
        public void run() {
            // no‑op for the purpose of the test
        }

        @Override
        public void close() {
            // no‑op for the purpose of the test
        }
    }

    /**
     * Simple {@link ServerListener} that can be pre‑loaded with a client
     * instance to be returned by {@code acceptClient()}.
     */
    private static class DummyServerListener implements ServerListener<DummyRemoteReceiverClient> {

        private DummyRemoteReceiverClient nextClient;

        public void setNextClient(DummyRemoteReceiverClient client) {
            this.nextClient = client;
        }

        @Override
        public DummyRemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (nextClient == null) {
                throw new IOException("no client available");
            }
            DummyRemoteReceiverClient client = nextClient;
            nextClient = null;   // simulate one‑time acceptance
            return client;
        }

        @Override
        public void close() {
            // no‑op for the purpose of the test
        }
    }

    /**
     * A thin wrapper around {@link RemoteReceiverServerRunner} that makes the
     * protected {@code setRunning} method publicly accessible for testing.
     */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {

        public TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                  Executor executor,
                                                  int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        public void setRunningPublic(boolean running) {
            super.setRunning(running);
        }
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    @Test
    public void configureClientShouldSetContextAndCreateQueueWithCorrectCapacity() throws Exception {
        // Arrange
        DummyServerListener listener = new DummyServerListener();
        Executor executor = Executors.newSingleThreadExecutor();
        int queueSize = 7;
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, queueSize);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        // Act
        boolean result = runner.configureClient(client);

        // Assert
        assertTrue("configureClient must return true", result);
        assertSame("The client must receive the same Context instance as the runner",
                runner.getContext(), client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("Queue must be created and injected into the client", queue);
        assertTrue("Queue must be an instance of ArrayBlockingQueue",
                queue instanceof ArrayBlockingQueue);

        // The queue is empty, therefore its remaining capacity must equal the size
        // we passed to the runner constructor.
        assertEquals("Queue capacity must match the value supplied to the runner",
                queueSize, queue.remainingCapacity());
    }

    @Test
    public void configureClientShouldNeverReturnFalse() throws Exception {
        DummyServerListener listener = new DummyServerListener();
        Executor executor = Executors.newSingleThreadExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 1);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        assertTrue("configureClient is expected to always succeed", runner.configureClient(client));
    }

    @Test
    public void protectedSetRunningAndPublicIsRunningBehaviour() {
        // Arrange
        DummyServerListener listener = new DummyServerListener();
        Executor executor = Executors.newSingleThreadExecutor();
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 3);

        // Initially the runner is not running
        assertFalse("Runner should start in a non‑running state", runner.isRunning());

        // Act – turn it on
        runner.setRunningPublic(true);
        assertTrue("isRunning must reflect the value set via setRunning", runner.isRunning());

        // Act – turn it off
        runner.setRunningPublic(false);
        assertFalse("isRunning must reflect the value set via setRunning", runner.isRunning());
    }
}
