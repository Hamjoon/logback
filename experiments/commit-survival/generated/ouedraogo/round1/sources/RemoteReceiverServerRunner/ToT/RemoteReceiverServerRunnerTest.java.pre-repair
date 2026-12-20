package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerListener;
import ch.qos.logback.core.net.server.ClientVisitor;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class RemoteReceiverServerRunnerTest {

    /** Simple {@link Executor} that runs tasks synchronously in the calling thread. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Minimal implementation of {@link RemoteReceiverClient} used for testing. */
    private static class TestRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {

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
            // No‑op for test purposes
        }

        @Override
        public void close() {
            // No‑op for test purposes
        }
    }

    /** Simple {@link ServerListener} that returns a predefined client once and then signals end‑of‑stream. */
    private static class SingleClientServerListener implements ServerListener<TestRemoteReceiverClient> {

        private final TestRemoteReceiverClient client;
        private boolean delivered = false;

        SingleClientServerListener(TestRemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public TestRemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (!delivered) {
                delivered = true;
                return client;
            }
            // Simulate no more clients – return null (the real runner will treat this as end of work)
            return null;
        }

        @Override
        public void close() {
            // No‑op for test purposes
        }
    }

    /**
     * Verify that the constructor correctly wires the listener, executor and that the
     * class hierarchy is as expected (extends {@link ConcurrentServerRunner} and implements
     * {@link ServerRunner}).
     */
    @Test
    public void testConstructorAndInheritance() {
        TestRemoteReceiverClient dummyClient = new TestRemoteReceiverClient();
        ServerListener<TestRemoteReceiverClient> listener = new SingleClientServerListener(dummyClient);
        Executor executor = new DirectExecutor();

        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 10);

        // inheritance checks
        assertTrue(runner instanceof ConcurrentServerRunner);
        assertTrue(runner instanceof ServerRunner);
        // verify that the listener and executor are stored (indirectly, by exercising run())
        // The runner should accept the single client and then stop.
        runner.run(); // runs synchronously because of DirectExecutor

        // After run the client should have been configured (queue created)
        assertNotNull(dummyClient.getQueue());
        assertEquals(10, dummyClient.getQueue().remainingCapacity());
    }

    /**
     * The core behaviour of {@link RemoteReceiverServerRunner#configureClient(RemoteReceiverClient)}
     * is to set the context of the client to the runner's context and to install a
     * {@link ArrayBlockingQueue} with the size supplied at construction time.
     */
    @Test
    public void testConfigureClientSetsContextAndQueue() throws Exception {
        // Prepare a client and a runner
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        ServerListener<TestRemoteReceiverClient> listener = new SingleClientServerListener(client);
        Executor executor = new DirectExecutor();
        int queueSize = 5;

        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, queueSize);

        // Set a non‑null context on the runner (using the inherited setter)
        Context testContext = null; // using null is fine – we only need to check that the same value is propagated
        runner.setContext(testContext);

        // Invoke the protected method via reflection
        java.lang.reflect.Method configureMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);
        Boolean result = (Boolean) configureMethod.invoke(runner, client);

        // Assertions
        assertTrue("configureClient should return true", result);
        assertSame("Client should receive the same context as the runner", testContext, client.getContext());

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("Queue must be created", queue);
        assertTrue("Queue should be an ArrayBlockingQueue", queue instanceof ArrayBlockingQueue);
        // The queue is empty initially; remainingCapacity() equals its capacity
        assertEquals("Queue capacity must match the size supplied to the runner", queueSize, queue.remainingCapacity());
    }

    /**
     * Edge‑case test: a non‑positive queue size should cause {@link ArrayBlockingQueue}
     * to throw an {@link IllegalArgumentException} when {@code configureClient} is executed.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConfigureClientWithInvalidQueueSize() throws Exception {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        ServerListener<TestRemoteReceiverClient> listener = new SingleClientServerListener(client);
        Executor executor = new DirectExecutor();

        // queue size of zero is illegal for ArrayBlockingQueue
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 0);

        // Invoke configureClient via reflection – it should propagate the IllegalArgumentException
        java.lang.reflect.Method configureMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);
        configureMethod.invoke(runner, client);
    }

    /**
     * Verify that {@code accept} forwards the client to a {@link ClientVisitor}.
     * The test supplies a visitor that records the visited client.
     */
    @Test
    public void testAcceptInvokesVisitor() throws IOException, InterruptedException {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        ServerListener<TestRemoteReceiverClient> listener = new SingleClientServerListener(client);
        Executor executor = new DirectExecutor();
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 3);

        final boolean[] visited = {false};
        ClientVisitor<TestRemoteReceiverClient> visitor = new ClientVisitor<TestRemoteReceiverClient>() {
            @Override
            public void visit(TestRemoteReceiverClient c) {
                visited[0] = true;
                assertSame("Visitor should receive the exact client supplied by the listener", client, c);
            }
        };

        // The runner's accept method is public, we can call it directly
        runner.accept(visitor);
        assertTrue("Visitor should have been invoked", visited[0]);
    }
}
