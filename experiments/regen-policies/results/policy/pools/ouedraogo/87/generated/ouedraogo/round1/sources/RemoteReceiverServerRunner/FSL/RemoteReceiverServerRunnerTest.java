package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * The tests focus on the protected {@code configureClient} method,
 * which is the only behaviour added by this concrete subclass.
 *
 * A minimal in‑test implementation of {@link RemoteReceiverClient} and
 * {@link ServerListener} is provided because the library does not expose
 * concrete implementations and the use of mocks is prohibited by the
 * exercise instructions.
 */
public class RemoteReceiverServerRunnerTest {

    /** Simple {@link RemoteReceiverClient} implementation that records the
     *  context and queue supplied by the runner. */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {

        private Context context;
        private BlockingQueue<Serializable> queue;

        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return this.context; }

        @Override public void setQueue(BlockingQueue<Serializable> q) { this.queue = q; }
        @Override public boolean offer(Serializable event) { return queue.offer(event); }

        // ----- Client interface -------------------------------------------------
        @Override public void run() { /* no‑op */ }
        @Override public void close() { /* no‑op */ }

        // ----- ContextAware interface -------------------------------------------
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        // Helpers for the tests
        BlockingQueue<Serializable> getQueue() { return this.queue; }
    }

    /** Minimal {@link ServerListener} that never returns a client – the
     *  listener is not exercised by the tests, it only satisfies the constructor
     *  contract. */
    private static class DummyServerListener implements ServerListener<DummyRemoteReceiverClient> {
        @Override public DummyRemoteReceiverClient acceptClient() throws IOException, InterruptedException { return null; }
        @Override public void close() { /* no‑op */ }
    }

    /**
     * Helper that uses reflection to invoke the protected {@code configureClient}
     * method of {@link RemoteReceiverServerRunner}.
     */
    private static boolean invokeConfigureClient(RemoteReceiverServerRunner runner,
                                                 RemoteReceiverClient client) throws Exception {
        Method m = RemoteReceiverServerRunner.class.getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        m.setAccessible(true);
        try {
            return (Boolean) m.invoke(runner, client);
        } catch (InvocationTargetException ite) {
            // Unwrap the target exception so the test can assert the original cause.
            throw (Exception) ite.getCause();
        }
    }

    @Test
    public void configureClient_setsContextAndCreatesQueue_ofSizeFive() throws Exception {
        Executor executor = Executors.newSingleThreadExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                executor,
                5); // queue size = 5

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        // invoke the protected method
        boolean result = invokeConfigureClient(runner, client);
        assertTrue("configureClient should return true", result);

        // The runner's context is null by default – the client should receive the same reference
        assertNull("Client context should be null when runner has no context", client.getContext());

        // Verify that a queue was created and that its capacity matches the requested size
        BlockingQueue<Serializable> q = client.getQueue();
        assertNotNull("Queue must be set on the client", q);
        assertTrue("Queue should be an ArrayBlockingQueue", q instanceof ArrayBlockingQueue);

        // The queue should accept exactly 5 elements
        for (int i = 0; i < 5; i++) {
            assertTrue("Queue should accept element " + i, q.offer("event-" + i));
        }
        // The 6th element must be rejected
        assertFalse("Queue should reject element when full", q.offer("event-overflow"));
    }

    @Test
    public void configureClient_withZeroQueueSize_createsEmptyQueue() throws Exception {
        Executor executor = Executors.newSingleThreadExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                executor,
                0); // zero‑length queue

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        boolean result = invokeConfigureClient(runner, client);
        assertTrue("configureClient should return true even for zero size", result);

        BlockingQueue<Serializable> q = client.getQueue();
        assertNotNull("Queue must be set even when size is zero", q);
        assertTrue("Queue should be an ArrayBlockingQueue", q instanceof ArrayBlockingQueue);
        // No element can be added
        assertFalse("Queue with capacity 0 must reject any offer", q.offer("any"));
    }

    @Test
    public void configureClient_withNegativeQueueSize_throwsIllegalArgumentException() throws Exception {
        Executor executor = Executors.newSingleThreadExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                executor,
                -1); // illegal size

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        try {
            invokeConfigureClient(runner, client);
            fail("Expected IllegalArgumentException due to negative queue size");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }

    @Test
    public void configureClient_returnsTrueEvenWhenContextIsExplicitlySet() throws Exception {
        Executor executor = Executors.newSingleThreadExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                executor,
                3);
        // set a dummy context on the runner
        Context dummyContext = new ContextBase(); // ContextBase is a concrete implementation in logback
        runner.setContext(dummyContext);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        boolean result = invokeConfigureClient(runner, client);
        assertTrue(result);
        assertSame("Client should receive the same context instance as the runner",
                dummyContext, client.getContext());
    }
}

/* Minimal concrete Context implementation required for the last test.
 * In the real Logback library ContextBase is the standard implementation,
 * but for the purpose of this isolated test we provide a tiny stub that
 * satisfies the abstract methods of Context (which are few). */
class ContextBase extends ch.qos.logback.core.spi.ContextAwareBase implements Context {
    // All required methods are inherited; the class exists only to allow
    // instantiation of a concrete Context.
}
