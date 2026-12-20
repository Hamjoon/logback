package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * The tests focus on the behaviour introduced by {@code RemoteReceiverServerRunner}
 * itself (constructor handling of the queue size and the overridden
 * {@code configureClient} method).  The inherited API is also exercised
 * (e.g. {@code isRunning()}, {@code setRunning(...)} via reflection and
 * {@code stop()}), but without relying on the internal implementation of
 * {@link ConcurrentServerRunner}.
 *
 * All test classes are placed in the same package as the class‑under‑test
 * so that protected members are directly accessible without reflection.
 */
public class RemoteReceiverServerRunnerTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Executor} that runs tasks synchronously. */
    private static class SynchronousExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Minimal {@link ServerListener} that supplies a fresh dummy client
     *  each time {@code acceptClient()} is called. */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            return new DummyRemoteReceiverClient();
        }

        @Override
        public void close() {
            // No resources to release.
        }
    }

    /** Minimal implementation of {@link RemoteReceiverClient}. */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {

        private Context context;
        private BlockingQueue<Serializable> queue;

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

        /* Client contract */
        @Override
        public void run() {
            // No‑op for the test.
        }

        @Override
        public void close() {
            // No‑op for the test.
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorStoresQueueSize() {
        int expectedQueueSize = 7;
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                expectedQueueSize);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        // Directly invoke the protected method (same package → accessible)
        boolean configured = runner.configureClient(client);

        assertTrue("configureClient should return true", configured);
        assertNotNull("Queue must be initialised", client.getQueue());
        assertThat(client.getQueue(), instanceOf(ArrayBlockingQueue.class));

        // Verify the queue capacity matches the constructor argument.
        assertEquals("Queue capacity must equal the supplied clientQueueSize",
                expectedQueueSize, client.getQueue().remainingCapacity());
    }

    @Test
    public void testConfigureClientSetsContextAndQueue() {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                3);

        // Explicitly set a (null) context – the default is null anyway.
        // The test asserts that the client receives exactly the same reference.
        runner.setContext(null);

        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        boolean result = runner.configureClient(client);

        assertTrue(result);
        assertSame("Client context must be the same as runner's context (null here)",
                runner.getContext(), client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull(queue);
        assertThat(queue, instanceOf(ArrayBlockingQueue.class));
        assertEquals(3, queue.remainingCapacity());
    }

    @Test
    public void testIsRunningDefaultIsFalse() {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                2);

        assertFalse("Runner should not be running immediately after construction", runner.isRunning());
    }

    @Test
    public void testSetRunningChangesState() throws Exception {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                2);

        // Use reflection to invoke the protected setRunning(boolean) method.
        java.lang.reflect.Method setRunning = ConcurrentServerRunner.class
                .getDeclaredMethod("setRunning", boolean.class);
        setRunning.setAccessible(true);
        setRunning.invoke(runner, true);

        assertTrue("After invoking setRunning(true) the runner must report running", runner.isRunning());

        // Reset to false
        setRunning.invoke(runner, false);
        assertFalse("After invoking setRunning(false) the runner must report not running", runner.isRunning());
    }

    @Test
    public void testStopDoesNotThrowWhenListenerIsNoOp() {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                1);

        // No exception should propagate from stop()
        try {
            runner.stop();
        } catch (IOException e) {
            fail("stop() should not throw IOException for a no‑op listener");
        }
    }

    @Test
    public void testRunnerImplementsExpectedInterfaces() {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new DummyServerListener(),
                new SynchronousExecutor(),
                4);

        assertTrue("RemoteReceiverServerRunner must be an instance of ServerRunner",
                runner instanceof ServerRunner);
        assertTrue("RemoteReceiverServerRunner must be Runnable",
                runner instanceof Runnable);
    }
}
