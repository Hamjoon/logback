package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;

import java.io.Closeable;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RemoteReceiverServerRunnerTest {

    /** Simple stub implementation of {@link RemoteReceiverClient}. */
    private static class TestRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient, Runnable, Closeable {
        private BlockingQueue<Serializable> queue;

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        public BlockingQueue<Serializable> getQueue() {
            return this.queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue != null && queue.offer(event);
        }

        @Override
        public void run() {
            // no‑op for test
        }

        @Override
        public void close() {
            // no‑op for test
        }
    }

    /** Simple stub {@link ServerListener} that returns a single client and then fails. */
    private static class OneShotServerListener implements ServerListener<TestRemoteReceiverClient> {
        private final TestRemoteReceiverClient client;
        private boolean alreadyReturned = false;

        OneShotServerListener(TestRemoteReceiverClient client) {
            this.client = client;
        }

        @Override
        public TestRemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (alreadyReturned) {
                throw new IOException("No more clients");
            }
            alreadyReturned = true;
            return client;
        }

        @Override
        public void close() {
            // no‑op for test
        }
    }

    /** Simple {@link ClientVisitor} implementation that records the visited client. */
    private static class RecordingVisitor implements ClientVisitor<TestRemoteReceiverClient> {
        private TestRemoteReceiverClient visitedClient = null;

        @Override
        public void visit(TestRemoteReceiverClient client) {
            this.visitedClient = client;
        }

        public TestRemoteReceiverClient getVisitedClient() {
            return visitedClient;
        }
    }

    /** Exposes the protected {@code configureClient} method for testing. */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {
        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                          Executor executor,
                                          int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        /** Public wrapper around the protected method. */
        public boolean invokeConfigureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    private TestRemoteReceiverClient client;
    private TestableRemoteReceiverServerRunner runner;
    private Executor directExecutor;

    @Before
    public void setUp() {
        client = new TestRemoteReceiverClient();
        // a direct executor that runs the runnable immediately
        directExecutor = new Executor() {
            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
        // we use a dummy listener – the listener is not used in configureClient tests
        ServerListener<RemoteReceiverClient> dummyListener = new ServerListener<RemoteReceiverClient>() {
            @Override
            public RemoteReceiverClient acceptClient() {
                return null;
            }

            @Override
            public void close() {
            }
        };
        runner = new TestableRemoteReceiverServerRunner(dummyListener, directExecutor, 7);
    }

    @Test
    public void configureClient_setsContextAndQueueWithCorrectSize() {
        // pre‑condition: client has no context and no queue
        assertNull(client.getContext());
        assertNull(client.getQueue());

        // invoke the protected configureClient via the testable subclass
        boolean result = runner.invokeConfigureClient(client);
        assertTrue("configureClient should return true", result);

        // the client should now hold the same (null) context as the runner
        assertSame("Context should be propagated from runner to client",
                runner.getContext(), client.getContext());

        // the queue must be an ArrayBlockingQueue with the size supplied to the runner (7)
        BlockingQueue<Serializable> q = client.getQueue();
        assertNotNull("Queue must be initialised", q);
        assertThat(q, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity must match the configured size", 7,
                ((ArrayBlockingQueue<?>) q).remainingCapacity() + q.size());
    }

    @Test
    public void accept_visitsClientAndConfiguresIt() throws Exception {
        // Build a runner that uses a listener returning our test client
        OneShotServerListener listener = new OneShotServerListener(client);
        TestableRemoteReceiverServerRunner runnerWithListener =
                new TestableRemoteReceiverServerRunner(listener, directExecutor, 4);

        RecordingVisitor visitor = new RecordingVisitor();

        // The accept method should retrieve the client, configure it and hand it to the visitor
        runnerWithListener.accept(visitor);

        // Verify that the visitor saw exactly the client we supplied
        assertSame("Visitor should receive the client returned by the listener",
                client, visitor.getVisitedClient());

        // After accept, the client must be configured (queue size = 4)
        BlockingQueue<Serializable> configuredQueue = client.getQueue();
        assertNotNull("Queue must be configured during accept", configuredQueue);
        assertEquals("Queue capacity must match the size given to the runner",
                4, ((ArrayBlockingQueue<?>) configuredQueue).remainingCapacity() + configuredQueue.size());
    }

    @Test
    public void runner_isRunningFlagCanBeToggledViaProtectedSetter() throws Exception {
        // The runner starts in the non‑running state
        assertFalse("Runner should not be running initially", runner.isRunning());

        // Use reflection to invoke the protected setRunning method
        java.lang.reflect.Method setRunning = ConcurrentServerRunner.class
                .getDeclaredMethod("setRunning", boolean.class);
        setRunning.setAccessible(true);
        setRunning.invoke(runner, true);

        assertTrue("Runner should report running after setRunning(true)", runner.isRunning());

        // Switch back to false
        setRunning.invoke(runner, false);
        assertFalse("Runner should report not running after setRunning(false)", runner.isRunning());
    }
}
