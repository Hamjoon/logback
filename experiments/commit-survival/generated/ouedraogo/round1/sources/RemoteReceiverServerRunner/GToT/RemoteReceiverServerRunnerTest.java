package ch.qos.logback.core.net.server;
import ch.qos.logback.core.status.StatusManager;


import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RemoteReceiverServerRunnerTest {

    /** Simple {@link ServerListener} that never returns a client – used only to satisfy the constructor. */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        @Override public RemoteReceiverClient acceptClient() throws IOException, InterruptedException { return null; }
        @Override public void close() {}
    }

    /** Minimal {@link RemoteReceiverClient} implementation that records the injected context and queue. */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }

        @Override public void setQueue(BlockingQueue<Serializable> queue) { this.queue = queue; }
        public BlockingQueue<Serializable> getQueue() { return this.queue; }

        @Override public boolean offer(Serializable event) { return queue.offer(event); }
        @Override public void run() {}
        @Override public void close() {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Dummy {@link Context} – no behaviour needed for the tests. */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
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
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void reset() {}
    }

    /** Helper to create a runner with a reasonable executor. */
    private RemoteReceiverServerRunner createRunner(int queueSize) {
        ServerListener<RemoteReceiverClient> listener = new DummyServerListener();
        Executor executor = Executors.newSingleThreadExecutor();
        return new RemoteReceiverServerRunner(listener, executor, queueSize);
    }

    // ----------------------------------------------------------------------
    //  Basic constructor / state tests
    // ----------------------------------------------------------------------

    @Test
    public void constructorCreatesInstance() {
        RemoteReceiverServerRunner runner = createRunner(5);
        assertNotNull(runner);
        // default running flag is false (inherited from ConcurrentServerRunner)
        assertFalse(runner.isRunning());
    }

    @Test
    public void setRunningAndIsRunningWork() {
        RemoteReceiverServerRunner runner = createRunner(5);
        // protected method is accessible because the test is in the same package
        runner.setRunning(true);
        assertTrue(runner.isRunning());
        runner.setRunning(false);
        assertFalse(runner.isRunning());
    }

    // ----------------------------------------------------------------------
    //  configureClient – normal behaviour
    // ----------------------------------------------------------------------

    @Test
    public void configureClientSetsContextAndQueueAndReturnsTrue() {
        RemoteReceiverServerRunner runner = createRunner(7);
        DummyContext ctx = new DummyContext();
        runner.setContext(ctx);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        boolean result = runner.configureClient(client);

        assertTrue("configureClient should return true", result);
        assertSame("client must receive the same Context as the runner", ctx, client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("queue must be set on the client", queue);
        assertThat(queue, instanceOf(ArrayBlockingQueue.class));

        // Verify the capacity of the queue – ArrayBlockingQueue does not expose capacity,
        // but we can try to add up to the expected size without blocking.
        for (int i = 0; i < 7; i++) {
            assertTrue(queue.offer("event-" + i));
        }
        // The next offer should fail because the queue is full.
        assertFalse(queue.offer("event-overflow"));
    }

    // ----------------------------------------------------------------------
    //  configureClient – edge cases for queue size
    // ----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void configureClientWithZeroQueueSizeThrowsException() {
        RemoteReceiverServerRunner runner = createRunner(0);
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        // The IllegalArgumentException is thrown by ArrayBlockingQueue when capacity <= 0
        runner.configureClient(client);
    }

    @Test(expected = IllegalArgumentException.class)
    public void configureClientWithNegativeQueueSizeThrowsException() {
        RemoteReceiverServerRunner runner = createRunner(-3);
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        runner.configureClient(client);
    }

    // ----------------------------------------------------------------------
    //  configureClient – null client handling
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void configureClientWithNullClientThrowsException() {
        RemoteReceiverServerRunner runner = createRunner(5);
        runner.configureClient(null);
    }

    // ----------------------------------------------------------------------
    //  Additional sanity test: ensure that the runner does not alter the queue
    // ----------------------------------------------------------------------

    @Test
    public void configureClientDoesNotShareQueueBetweenClients() {
        RemoteReceiverServerRunner runner = createRunner(4);
        DummyRemoteReceiverClient clientA = new DummyRemoteReceiverClient();
        DummyRemoteReceiverClient clientB = new DummyRemoteReceiverClient();

        runner.configureClient(clientA);
        runner.configureClient(clientB);

        // each client gets its own queue instance
        assertNotSame(clientA.getQueue(), clientB.getQueue());

        // fill clientA's queue; clientB's queue should remain empty
        for (int i = 0; i < 4; i++) {
            assertTrue(clientA.getQueue().offer("a-" + i));
        }
        assertFalse(clientA.getQueue().offer("overflow"));
        assertTrue(clientB.getQueue().isEmpty());
    }
}
