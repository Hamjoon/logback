package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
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
 * The tests are written in the same package as the class under test
 * so that protected members can be accessed directly.
 */
public class RemoteReceiverServerRunnerTest {

    /** Simple {@link RemoteReceiverClient} implementation used for testing. */
    private static class TestRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;

        @Override
        public void setContext(Context ctx) {
            this.context = ctx;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void setQueue(BlockingQueue<Serializable> q) {
            this.queue = q;
        }

        public BlockingQueue<Serializable> getQueue() {
            return this.queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue != null && queue.offer(event);
        }

        // Client interface methods (no‑op implementations for the test)
        @Override public void run() {}
        @Override public void close() {}
    }

    /** Minimal {@link ServerListener} implementation – it is never used by the tests
     *  that focus on {@link RemoteReceiverServerRunner#configureClient}. */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        @Override public RemoteReceiverClient acceptClient() throws IOException, InterruptedException { return null; }
        @Override public void close() {}
    }

    private Executor executor;
    private ServerListener<RemoteReceiverClient> dummyListener;

    @Before
    public void setUp() {
        executor = Executors.newSingleThreadExecutor();
        dummyListener = new DummyServerListener();
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public API extraction (for documentation)                        */
    /* --------------------------------------------------------------------- */
    // The public (and protected) methods of RemoteReceiverServerRunner are:
    //   - RemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
    //                               Executor executor, int clientQueueSize)
    //   - boolean configureClient(RemoteReceiverClient client)   // protected
    //   - boolean isRunning()          (inherited from ConcurrentServerRunner)
    //   - void stop() throws IOException (inherited)
    //   - void accept(ClientVisitor<RemoteReceiverClient> visitor) (inherited)
    //   - void run() (inherited)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureClientReturnsTrueAndSetsQueueAndContext() {
        int queueSize = 5;
        RemoteReceiverServerRunner runner =
                new RemoteReceiverServerRunner(dummyListener, executor, queueSize);

        TestRemoteReceiverClient client = new TestRemoteReceiverClient();

        // By default the runner has no context (null). We keep that state for the test.
        assertNull(runner.getContext());

        boolean result = runner.configureClient(client);
        assertTrue("configureClient should return true", result);

        // Context should be propagated (null in this case)
        assertSame("Client context should be the same as runner context",
                runner.getContext(), client.getContext());

        // Queue must be created and have the requested capacity
        BlockingQueue<Serializable> q = client.getQueue();
        assertNotNull("Queue must be set on the client", q);
        assertTrue("Queue must be an ArrayBlockingQueue",
                q instanceof ArrayBlockingQueue);
        ArrayBlockingQueue<Serializable> abq = (ArrayBlockingQueue<Serializable>) q;
        assertEquals("Remaining capacity of an empty queue must equal the configured size",
                queueSize, abq.remainingCapacity());
    }

    @Test
    public void testIsRunningDefaultIsFalse() {
        RemoteReceiverServerRunner runner =
                new RemoteReceiverServerRunner(dummyListener, executor, 2);
        assertFalse("Runner should not be running immediately after construction", runner.isRunning());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case / exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConfigureClientWithZeroQueueSizeThrowsException() {
        RemoteReceiverServerRunner runner =
                new RemoteReceiverServerRunner(dummyListener, executor, 0);
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        // This call should trigger ArrayBlockingQueue constructor validation
        runner.configureClient(client);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConfigureClientWithNegativeQueueSizeThrowsException() {
        RemoteReceiverServerRunner runner =
                new RemoteReceiverServerRunner(dummyListener, executor, -3);
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        runner.configureClient(client);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureClientIdempotentForSameClient() {
        int queueSize = 3;
        RemoteReceiverServerRunner runner =
                new RemoteReceiverServerRunner(dummyListener, executor, queueSize);
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();

        // First configuration
        assertTrue(runner.configureClient(client));
        BlockingQueue<Serializable> firstQueue = client.getQueue();
        assertNotNull(firstQueue);
        assertEquals(queueSize, ((ArrayBlockingQueue<?>)firstQueue).remainingCapacity());

        // Second configuration – should replace the queue with a fresh one of same size
        assertTrue(runner.configureClient(client));
        BlockingQueue<Serializable> secondQueue = client.getQueue();
        assertNotNull(secondQueue);
        assertNotSame("A new queue instance should be created on each configureClient call",
                firstQueue, secondQueue);
        assertEquals(queueSize, ((ArrayBlockingQueue<?>)secondQueue).remainingCapacity());
    }
}
