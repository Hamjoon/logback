package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ConcurrentServerRunnerTest {

    /* -------------------------------------------------------------
     * Helper implementations used by the tests
     * ------------------------------------------------------------- */

    /** Simple {@link Client} implementation that records its lifecycle events. */
    private static class TestClient implements Client {
        private final CountDownLatch runLatch = new CountDownLatch(1);
        private final CountDownLatch closeLatch = new CountDownLatch(1);
        private volatile boolean runCalled = false;
        private volatile boolean closeCalled = false;

        @Override
        public void run() {
            runCalled = true;
            runLatch.countDown();          // signal that run() started
            try {
                // block until the test decides to let the client finish
                runLatch.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
        }

        @Override
        public void close() {
            closeCalled = true;
            closeLatch.countDown();
        }

        /** Wait until {@link #run()} has been entered. */
        void awaitRun() throws InterruptedException {
            runLatch.await(5, TimeUnit.SECONDS);
        }

        /** Wait until {@link #close()} has been invoked. */
        void awaitClose() throws InterruptedException {
            closeLatch.await(5, TimeUnit.SECONDS);
        }
    }

    /** Simple {@link ServerListener} that returns a predefined sequence of clients. */
    private static class SequenceServerListener implements ServerListener<TestClient> {
        private final List<TestClient> clients;
        private final CountDownLatch closeLatch = new CountDownLatch(1);
        private volatile boolean closed = false;
        private int index = 0;

        SequenceServerListener(List<TestClient> clients) {
            this.clients = new ArrayList<>(clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (index < clients.size()) {
                return clients.get(index++);
            }
            // Signal the runner to stop by throwing InterruptedException
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closed = true;
            closeLatch.countDown();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** Executor that runs tasks synchronously (in the calling thread). */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Executor that always rejects execution. */
    private static class RejectingExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("reject all");
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing. */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        private final boolean configureResult;

        TestConcurrentServerRunner(ServerListener<TestClient> listener,
                                   Executor executor,
                                   boolean configureResult) {
            super(listener, executor);
            this.configureResult = configureResult;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            // The test can control the outcome via the constructor flag.
            return configureResult;
        }
    }

    /** Visitor that records visited clients and optionally throws an exception. */
    private static class RecordingVisitor implements ClientVisitor<TestClient> {
        private final List<TestClient> visited = new ArrayList<>();
        private final RuntimeException toThrow;

        RecordingVisitor() {
            this.toThrow = null;
        }

        RecordingVisitor(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public void visit(TestClient client) {
            visited.add(client);
            if (toThrow != null && client == visited.get(0)) {
                throw toThrow;
            }
        }

        List<TestClient> getVisited() {
            return Collections.unmodifiableList(visited);
        }
    }

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    /** Verify normal lifecycle: client is added, run, then removed; runner stops correctly. */
    @Test
    public void testRunAddsAndRemovesClientSuccessfully() throws Exception {
        TestClient client = new TestClient();
        SequenceServerListener listener = new SequenceServerListener(
                Collections.singletonList(client));
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                listener, new DirectExecutor(), true);

        Thread t = new Thread(runner);
        t.start();

        // Wait until the client’s run() method has been entered.
        client.awaitRun();

        // At this point the client should be tracked by the runner.
        RecordingVisitor visitorDuringRun = new RecordingVisitor();
        runner.accept(visitorDuringRun);
        assertEquals(1, visitorDuringRun.getVisited().size());
        assertTrue(visitorDuringRun.getVisited().contains(client));

        // Allow the client to finish and then join the runner thread.
        client.runLatch.countDown(); // unblock client.run()
        t.join(2000);

        // After the thread has terminated the runner must report not running.
        assertFalse(runner.isRunning());

        // No client should remain tracked.
        RecordingVisitor visitorAfterShutdown = new RecordingVisitor();
        runner.accept(visitorAfterShutdown);
        assertTrue(visitorAfterShutdown.getVisited().isEmpty());

        // Listener must have been closed.
        assertTrue(listener.isClosed());
    }

    /** When {@code configureClient} returns false the client must be closed and never submitted to the executor. */
    @Test
    public void testConfigureClientRejectsClient() throws Exception {
        TestClient client = new TestClient();
        SequenceServerListener listener = new SequenceServerListener(
                Collections.singletonList(client));

        // Executor that would fail the test if it ever receives a task.
        Executor strictExecutor = command -> fail("Executor should not be invoked when configureClient returns false");

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                listener, strictExecutor, false);

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Client must have been closed because configuration failed.
        client.awaitClose();
        assertTrue(client.closeCalled);
        assertFalse(client.runCalled);

        // No client should be tracked.
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertTrue(visitor.getVisited().isEmpty());

        // Listener must be closed after the runner exits.
        assertTrue(listener.isClosed());
    }

    /** When the executor rejects execution the client must be closed and an error recorded. */
    @Test
    public void testExecutorRejectedExecutionDropsClient() throws Exception {
        TestClient client = new TestClient();
        SequenceServerListener listener = new SequenceServerListener(
                Collections.singletonList(client));

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                listener, new RejectingExecutor(), true);

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // The client should have been closed because the executor rejected it.
        client.awaitClose();
        assertTrue(client.closeCalled);
        assertFalse(client.runCalled);

        // No client should be left in the internal collection.
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertTrue(visitor.getVisited().isEmpty());

        // Listener must be closed.
        assertTrue(listener.isClosed());
    }

    /** {@code stop()} must close the listener and all tracked clients, even if they are still running. */
    @Test
    public void testStopClosesAllClients() throws Exception {
        // Two clients that block in run() until we call stop().
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        SequenceServerListener listener = new SequenceServerListener(
                java.util.Arrays.asList(client1, client2));

        // Executor that runs wrappers synchronously.
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                listener, new DirectExecutor(), true);

        Thread runnerThread = new Thread(runner);
        runnerThread.start();

        // Ensure both clients have entered their run() methods.
        client1.awaitRun();
        client2.awaitRun();

        // At this point both clients are tracked.
        RecordingVisitor beforeStop = new RecordingVisitor();
        runner.accept(beforeStop);
        assertEquals(2, beforeStop.getVisited().size());

        // Invoke stop() – this should close both clients and the listener.
        runner.stop();

        // Verify that both clients have been closed.
        client1.awaitClose();
        client2.awaitClose();
        assertTrue(client1.closeCalled);
        assertTrue(client2.closeCalled);

        // After stop, the runner should have no tracked clients.
        RecordingVisitor afterStop = new RecordingVisitor();
        runner.accept(afterStop);
        assertTrue(afterStop.getVisited().isEmpty());

        // The runner thread should exit shortly after stop().
        runnerThread.join(2000);
        assertFalse(runner.isRunning());

        // Listener must be closed.
        assertTrue(listener.isClosed());
    }

    /** {@code accept()} must continue visiting remaining clients even if a visitor throws. */
    @Test
    public void testAcceptVisitorHandlesRuntimeException() throws Exception {
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        SequenceServerListener listener = new SequenceServerListener(
                java.util.Arrays.asList(client1, client2));

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(
                listener, new DirectExecutor(), true);

        Thread t = new Thread(runner);
        t.start();

        // Wait until both clients are inside their run() methods.
        client1.awaitRun();
        client2.awaitRun();

        // Visitor that throws on the first client.
        RuntimeException boom = new RuntimeException("boom");
        RecordingVisitor visitor = new RecordingVisitor(boom);
        runner.accept(visitor);

        // The second client must still have been visited.
        assertEquals(2, visitor.getVisited().size());
        assertTrue(visitor.getVisited().contains(client2));

        // Clean up.
        runner.stop();
        t.join(2000);
    }
}
