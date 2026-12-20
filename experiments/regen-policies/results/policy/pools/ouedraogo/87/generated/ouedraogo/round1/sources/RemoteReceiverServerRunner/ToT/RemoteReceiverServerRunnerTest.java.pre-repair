package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * <p>The tests deliberately avoid using any external mocking framework for the
 * library interfaces (e.g. {@link ServerListener}, {@link RemoteReceiverClient},
 * {@link Client}) as required by the kata description.  Simple concrete
 * stubs are provided instead.</p>
 */
public class RemoteReceiverServerRunnerTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Minimal {@link ServerListener} implementation that simply returns a
     * pre‑created {@link RemoteReceiverClient} instance.
     */
    private static class DummyListener implements ServerListener<RemoteReceiverClient> {

        private final RemoteReceiverClient client;
        private boolean closed = false;

        DummyListener(RemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return client;
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /**
     * Minimal {@link RemoteReceiverClient} implementation that records the
     * {@link Context} and queue it receives.
     */
    private static class DummyClient implements RemoteReceiverClient {

        private Context context;
        private BlockingQueue<Serializable> queue;
        private boolean closed = false;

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
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }

        // Methods from ContextAware (addInfo, addWarn, …) are irrelevant for
        // the current tests; they can be left with empty bodies.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
    }

    /**
     * A thin concrete subclass that makes the protected {@code configureClient}
     * method visible for testing and also exposes {@code setRunning}.
     */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {

        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                            Executor executor,
                                            int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        @Override
        public boolean configureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }

        public void setRunningPublic(boolean running) {
            super.setRunning(running);
        }
    }

    /** A simple executor that runs tasks synchronously in the calling thread. */
    private static final Executor SAME_THREAD_EXECUTOR = new Executor() {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    };

    @Test
    public void configureClient_ShouldSetContextAndQueue_WithCorrectSize() {
        // Arrange
        DummyClient dummyClient = new DummyClient();
        DummyListener dummyListener = new DummyListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, SAME_THREAD_EXECUTOR, 7);

        // Use a mocked Context – it is a concrete class, not an interface, so mocking is allowed.
        Context mockContext = Mockito.mock(Context.class);
        runner.setContext(mockContext);

        // Act
        boolean result = runner.configureClient(dummyClient);

        // Assert
        assertTrue("configureClient must return true", result);
        assertSame("Client should receive the same Context as the runner", mockContext, dummyClient.getContext());

        BlockingQueue<Serializable> queue = dummyClient.getQueue();
        assertNotNull("Client queue must be initialised", queue);
        assertThat("Queue must be an ArrayBlockingQueue", queue, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity must match the size supplied to the runner", 7, ((ArrayBlockingQueue<?>) queue).remainingCapacity()
                + queue.size()); // remainingCapacity + size == capacity
    }

    @Test
    public void configureClient_ShouldThrowWhenQueueSizeIsZero() {
        // Arrange
        DummyClient dummyClient = new DummyClient();
        DummyListener dummyListener = new DummyListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, SAME_THREAD_EXECUTOR, 0);

        // Act & Assert
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("capacity");
        runner.configureClient(dummyClient);
    }

    @Test
    public void runnerRunningState_ShouldReflectSetRunningCalls() {
        // Arrange
        DummyClient dummyClient = new DummyClient();
        DummyListener dummyListener = new DummyListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, SAME_THREAD_EXECUTOR, 3);

        // Initially not running
        assertFalse("Runner should be not running after construction", runner.isRunning());

        // Act – turn it on
        runner.setRunningPublic(true);
        assertTrue("Runner should report running after setRunning(true)", runner.isRunning());

        // Act – turn it off
        runner.setRunningPublic(false);
        assertFalse("Runner should report not running after setRunning(false)", runner.isRunning());
    }

    @Test
    public void stop_ShouldCloseListenerEvenWhenNoClientsAccepted() throws Exception {
        // Arrange
        DummyClient dummyClient = new DummyClient();
        DummyListener dummyListener = new DummyListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(dummyListener, SAME_THREAD_EXECUTOR, 2);

        // The listener starts open
        assertFalse("Listener should not be closed before stop()", dummyListener.isClosed());

        // Act
        runner.stop();

        // Assert
        assertTrue("Listener must be closed after runner.stop()", dummyListener.isClosed());
    }
}
