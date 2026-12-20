package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class RemoteReceiverServerRunnerTest {

    /**
     * Minimal {@link ServerListener} implementation that always returns the
     * pre‑configured {@link RemoteReceiverClient} instance.
     */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        private final RemoteReceiverClient client;

        DummyServerListener(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return client;
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    /**
     * Minimal {@link RemoteReceiverClient} implementation that records the
     * context and the queue supplied by {@link RemoteReceiverServerRunner}.
     */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        public BlockingQueue<Serializable> getQueue() {
            return queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue.offer(event);
        }

        // ----- Client contract -----
        @Override
        public void run() {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }

        // ----- ContextAware contract (no‑op implementations) -----
        @Override
        public void addStatus(Status status) {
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

    /**
     * Exposes the protected {@code configureClient} method so that it can be
     * exercised directly from the test code.
     */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {
        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                           Executor executor,
                                           int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        public boolean configure(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    @Test
    public void configureClient_ShouldSetContextAndQueue_WithCorrectCapacity() {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener dummyListener = new DummyServerListener(dummyClient);
        Executor directExecutor = Runnable::run; // runs tasks synchronously
        int queueSize = 3;

        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, directExecutor, queueSize);
        runner.setContext(mockContext);

        // Act
        boolean result = runner.configure(dummyClient);

        // Assert
        assertTrue("configureClient must return true", result);
        assertSame("Client must receive the same Context that the runner holds",
                mockContext, dummyClient.getContext());

        BlockingQueue<Serializable> queue = dummyClient.getQueue();
        assertNotNull("Queue must be initialised", queue);
        assertTrue("Queue implementation must be ArrayBlockingQueue",
                queue instanceof ArrayBlockingQueue);

        // Verify the capacity of the ArrayBlockingQueue is exactly the requested size
        ArrayBlockingQueue<Serializable> abq = (ArrayBlockingQueue<Serializable>) queue;
        assertEquals("ArrayBlockingQueue capacity must match the configured size",
                queueSize, abq.remainingCapacity() + abq.size());

        // Offer exactly {@code queueSize} elements – all must succeed
        for (int i = 0; i < queueSize; i++) {
            assertTrue("Queue should accept element #" + i, dummyClient.offer("event-" + i));
        }
        // The next offer must fail because the queue is full
        assertFalse("Queue must reject element when full", dummyClient.offer("overflow"));
    }

    @Test
    public void runner_ShouldBeNotRunningImmediatelyAfterConstruction() {
        // Arrange
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener dummyListener = new DummyServerListener(dummyClient);
        Executor directExecutor = Runnable::run;
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(dummyListener, directExecutor, 1) {
            // anonymous subclass only to allow instantiation (no extra behaviour)
        };

        // Act & Assert
        assertFalse("A freshly constructed runner must not be running", runner.isRunning());
    }

    @Test
    public void configureClient_ShouldReturnTrueEvenWhenQueueSizeIsZero() {
        // Arrange
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener dummyListener = new DummyServerListener(dummyClient);
        Executor directExecutor = Runnable::run;
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, directExecutor, 0);
        runner.setContext(Mockito.mock(Context.class));

        // Act
        boolean result = runner.configure(dummyClient);

        // Assert
        assertTrue("configureClient must still return true for zero‑size queue", result);
        assertNotNull("Queue must be created even when size is zero", dummyClient.getQueue());
        assertEquals("Queue capacity must be zero", 0,
                ((ArrayBlockingQueue<?>) dummyClient.getQueue()).remainingCapacity()
                        + dummyClient.getQueue().size());
    }
}
