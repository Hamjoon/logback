package ch.qos.logback.core.net.server;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class RemoteReceiverServerRunnerTest {

    /** Simple in‑memory implementation of {@link RemoteReceiverClient} used only for testing. */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;
        private volatile boolean closed = false;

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

        BlockingQueue<Serializable> getQueue() {
            return queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue != null && queue.offer(event);
        }

        @Override
        public void run() {
            // no‑op for this test
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }

        // The ContextAware methods not needed for the tests are delegated to a dummy base
        private final ContextAwareBase dummyBase = new ContextAwareBase();

        @Override
        public void addInfo(String msg) {
            dummyBase.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            dummyBase.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            dummyBase.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            dummyBase.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            dummyBase.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            dummyBase.addError(msg, ex);
        }

        @Override
        public void addStatus(Status status) {
            dummyBase.addStatus(status);
        }

        @Override
        public Context getContext() {
            return dummyBase.getContext();
        }

        @Override
        public void setContext(Context context) {
            dummyBase.setContext(context);
        }

        @Override
        public StatusManager getStatusManager() {
            return dummyBase.getStatusManager();
        }
    }

    /** Simple {@link ServerListener} that returns a pre‑created client instance. */
    private static class TestServerListener implements ServerListener<RemoteReceiverClient> {
        private final RemoteReceiverClient clientToReturn;
        private boolean closed = false;

        TestServerListener(RemoteReceiverClient clientToReturn) {
            this.clientToReturn = clientToReturn;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return clientToReturn;
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Helper that invokes the protected {@code configureClient} method via reflection.
     */
    private boolean invokeConfigureClient(RemoteReceiverServerRunner runner,
                                          RemoteReceiverClient client) throws Exception {
        Method m = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(runner, client);
    }

    /**
     * Helper that invokes the protected {@code setRunning} method via reflection.
     */
    private void invokeSetRunning(RemoteReceiverServerRunner runner, boolean running) throws Exception {
        Method m = ConcurrentServerRunner.class
                .getDeclaredMethod("setRunning", boolean.class);
        m.setAccessible(true);
        m.invoke(runner, running);
    }

    @Test
    public void configureClientSetsContextAndQueue_WithPositiveQueueSize() throws Exception {
        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        Executor directExecutor = Runnable::run; // runs tasks in the calling thread
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, directExecutor, 7);

        Context mockContext = Mockito.mock(Context.class);
        runner.setContext(mockContext);

        // Act
        boolean result = invokeConfigureClient(runner, client);

        // Assert
        assertTrue("configureClient should return true", result);
        assertSame("Client should receive the same Context as the runner", mockContext, client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("Queue must be initialised", queue);
        assertTrue("Queue must be an ArrayBlockingQueue", queue instanceof ArrayBlockingQueue);
        assertEquals("Queue capacity must match the size supplied to the runner",
                7, ((ArrayBlockingQueue<?>) queue).remainingCapacity() + queue.size());
    }

    @Test
    public void configureClientCreatesZeroLengthQueue_WhenQueueSizeZero() throws Exception {
        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, Runnable::run, 0);
        runner.setContext(Mockito.mock(Context.class));

        // Act
        boolean result = invokeConfigureClient(runner, client);

        // Assert
        assertTrue(result);
        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull(queue);
        assertTrue(queue instanceof ArrayBlockingQueue);
        assertEquals(0, ((ArrayBlockingQueue<?>) queue).remainingCapacity() + queue.size());
    }

    @Test
    public void configureClientCreatesQueue_WithSingleElementCapacity() throws Exception {
        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new TestServerListener(client), Runnable::run, 1);
        runner.setContext(Mockito.mock(Context.class));

        // Act
        boolean result = invokeConfigureClient(runner, client);

        // Assert
        assertTrue(result);
        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull(queue);
        assertTrue(queue instanceof ArrayBlockingQueue);
        assertEquals(1, ((ArrayBlockingQueue<?>) queue).remainingCapacity() + queue.size());
    }

    @Test
    public void runnerIsNotRunningByDefault_AndSetRunningChangesState() throws Exception {
        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new TestServerListener(client), Runnable::run, 5);

        // Act & Assert
        assertFalse("Runner should not be running after construction", runner.isRunning());

        invokeSetRunning(runner, true);
        assertTrue("Runner should report running after setRunning(true)", runner.isRunning());

        invokeSetRunning(runner, false);
        assertFalse("Runner should report not running after setRunning(false)", runner.isRunning());
    }

    @Test
    public void stopClosesUnderlyingListener() throws Exception {
        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, Runnable::run, 3);
        runner.setContext(Mockito.mock(Context.class));

        // Act
        runner.stop();

        // Assert
        assertTrue("Calling stop() must close the ServerListener", listener.isClosed());
    }

    @Test
    public void acceptInvokesVisitorOnClient() throws Exception {
        // This test verifies that the public accept method forwards the client to the visitor.
        // We use a simple visitor that records the received client.

        // Arrange
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, Runnable::run, 4);
        runner.setContext(Mockito.mock(Context.class));

        // Visitor that captures the client it receives
        class CapturingVisitor implements ClientVisitor<RemoteReceiverClient> {
            RemoteReceiverClient received = null;

            @Override
            public void visit(RemoteReceiverClient client) {
                this.received = client;
            }
        }
        CapturingVisitor visitor = new CapturingVisitor();

        // Act
        runner.accept(visitor);

        // Assert
        assertSame("Visitor should receive the exact client returned by the listener",
                client, visitor.received);
    }
}
