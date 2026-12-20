package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class ConcurrentServerRunnerTest {

    /* -------------------------------------------------------------
     * Helper implementations used by the tests
     * ------------------------------------------------------------- */

    /** Simple client that records its lifecycle events. */
    private static class TestClient implements Client {
        final AtomicBoolean runCalled = new AtomicBoolean(false);
        final AtomicBoolean closeCalled = new AtomicBoolean(false);
        final CountDownLatch runLatch = new CountDownLatch(1);

        @Override
        public void run() {
            runCalled.set(true);
            // simulate some work
            try {
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
            } finally {
                runLatch.countDown();
            }
        }

        @Override
        public void close() {
            closeCalled.set(true);
        }
    }

    /** Listener that returns a predefined sequence of clients and then
     *  throws an {@link InterruptedException} to terminate the server loop. */
    private static class SequenceListener implements ServerListener<TestClient> {
        private final Queue<TestClient> queue = new ArrayDeque<>();
        private final AtomicBoolean closed = new AtomicBoolean(false);

        SequenceListener(TestClient... clients) {
            Collections.addAll(queue, clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            TestClient client = queue.poll();
            if (client != null) {
                return client;
            }
            // No more clients – stop the loop
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closed.set(true);
        }

        boolean isClosed() {
            return closed.get();
        }
    }

    /** Executor that runs runnables synchronously (in the calling thread). */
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
            throw new RejectedExecutionException("rejected");
        }
    }

    /** Concrete runner used for the tests – it simply returns the value
     *  supplied at construction time from {@link #configureClient(Client)}. */
    private static class TestRunner extends ConcurrentServerRunner<TestClient> {
        private final boolean configureResult;

        TestRunner(ServerListener<TestClient> listener, Executor executor, boolean configureResult) {
            super(listener, executor);
            this.configureResult = configureResult;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }
    }

    /** Visitor that records visited clients and optionally throws an exception. */
    private static class RecordingVisitor implements ClientVisitor<TestClient> {
        final List<TestClient> visited = new ArrayList<>();
        final RuntimeException toThrow;

        RecordingVisitor() {
            this.toThrow = null;
        }

        RecordingVisitor(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public void visit(TestClient client) {
            visited.add(client);
            if (toThrow != null) {
                throw toThrow;
            }
        }
    }

    /* -------------------------------------------------------------
     * 1. isRunning() – basic lifecycle test
     * ------------------------------------------------------------- */
    @Test
    public void testIsRunningLifecycle() throws Exception {
        TestClient client = new TestClient();
        SequenceListener listener = new SequenceListener(client);
        TestRunner runner = new TestRunner(listener, new DirectExecutor(), true);

        // initially not running
        assertFalse(runner.isRunning());

        // run() will set running=true, process one client, then exit via
        // InterruptedException (no more clients)
        runner.run();

        // after normal termination running must be false again
        assertFalse(runner.isRunning());

        // the client must have been executed
        assertTrue(client.runCalled.get());
        // and closed by the wrapper's finally block
        assertTrue(client.closeCalled.get());
    }

    /* -------------------------------------------------------------
     * 2. accept(visitor) – normal visitation and error handling
     * ------------------------------------------------------------- */
    @Test
    public void testAcceptVisitorSuccessAndErrorHandling() throws Exception {
        // Two clients that will be tracked by the runner
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        // Listener that supplies both clients and then terminates
        SequenceListener listener = new SequenceListener(client1, client2);
        TestRunner runner = new TestRunner(listener, new DirectExecutor(), true);

        // Run the server – both clients will be added to the internal collection
        runner.run();

        // ---- successful visitation -------------------------------------------------
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertEquals(2, visitor.visited.size());
        assertTrue(visitor.visited.containsAll(Arrays.asList(client1, client2)));

        // ---- visitation that throws RuntimeException --------------------------------
        RuntimeException boom = new RuntimeException("boom");
        RecordingVisitor badVisitor = new RecordingVisitor(boom);
        // The error should be logged but not re‑thrown
        runner.accept(badVisitor);
        // verify that both clients were still visited before the exception broke the loop
        assertEquals(2, badVisitor.visited.size());

        // The error message should have been added to the runner's status manager
        List<Status> errors = new ArrayList<>();
        for (Status s : runner.getStatusManager().getCopyOfStatusList()) {
            if (s.getLevel() == Status.ERROR) {
                errors.add(s);
            }
        }
        // At least one error entry must exist containing the exception message
        boolean containsBoom = errors.stream()
                .anyMatch(st -> st.getMessage().contains("boom"));
        assertTrue("Expected an error status containing 'boom'", containsBoom);
    }

    /* -------------------------------------------------------------
     * 3. stop() – listener and client closure
     * ------------------------------------------------------------- */
    @Test
    public void testStopClosesListenerAndClients() throws Exception {
        TestClient client = new TestClient();
        SequenceListener listener = new SequenceListener(client);
        TestRunner runner = new TestRunner(listener, new DirectExecutor(), true);

        // Run the server in a separate thread so we can call stop while it is alive
        Thread serverThread = new Thread(runner);
        serverThread.start();

        // Wait until the client has been executed (runLatch will be counted down)
        client.runLatch.await(1, TimeUnit.SECONDS);
        // At this point the client has been added and removed – we add a second client
        // that will stay alive until stop() closes it.
        TestClient longRunningClient = new TestClient() {
            @Override
            public void run() {
                // block until close() is called
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                }
            }
        };
        // Replace the listener's queue with the long‑running client and then stop
        listener = new SequenceListener(longRunningClient);
        // Re‑create runner with the new listener (still using the same executor)
        runner = new TestRunner(listener, new DirectExecutor(), true);
        Thread t = new Thread(runner);
        t.start();

        // Give the server a moment to accept the client
        Thread.sleep(50);
        // Invoke stop – this should close the listener and the client
        runner.stop();

        // The listener must be marked as closed
        assertTrue(listener.isClosed());

        // The client must have been closed by stop()
        assertTrue(longRunningClient.closeCalled.get());

        // Server thread should terminate shortly after stop()
        t.join(1000);
        assertFalse(t.isAlive());
    }

    /* -------------------------------------------------------------
     * 4. run() – configuration failure path
     * ------------------------------------------------------------- */
    @Test
    public void testRunConfigurationFailureClosesClient() throws Exception {
        // Client that would be accepted
        TestClient client = new TestClient();

        // Listener that supplies the client then ends
        SequenceListener listener = new SequenceListener(client);
        // Runner that *rejects* every client configuration
        TestRunner runner = new TestRunner(listener, new DirectExecutor(), false);

        runner.run();

        // Because configureClient returned false, the client must be closed
        assertTrue(client.closeCalled.get());

        // No client should have been added to the tracking collection (accept()
        // visits nothing)
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertTrue(visitor.visited.isEmpty());
    }

    /* -------------------------------------------------------------
     * 5. run() – executor rejection path
     * ------------------------------------------------------------- */
    @Test
    public void testRunExecutorRejectionClosesClient() throws Exception {
        TestClient client = new TestClient();
        SequenceListener listener = new SequenceListener(client);
        // Executor that always rejects execution
        TestRunner runner = new TestRunner(listener, new RejectingExecutor(), true);

        runner.run();

        // The client must have been closed because execution was rejected
        assertTrue(client.closeCalled.get());

        // No client should remain tracked
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertTrue(visitor.visited.isEmpty());
    }

    /* -------------------------------------------------------------
     * 6. ClientWrapper – ensures add/remove tracking works
     * ------------------------------------------------------------- */
    @Test
    public void testClientWrapperAddsAndRemovesClient() throws Exception {
        TestClient client = new TestClient();
        SequenceListener listener = new SequenceListener(client);
        TestRunner runner = new TestRunner(listener, new DirectExecutor(), true);

        // Run the server – the wrapper will add then remove the client
        runner.run();

        // After the run finishes the internal collection must be empty
        RecordingVisitor visitor = new RecordingVisitor();
        runner.accept(visitor);
        assertTrue(visitor.visited.isEmpty());
    }
}
