package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/**
 * Unit tests for {@link ConcurrentServerRunner}.
 * The tests use concrete implementations of the {@link ServerListener},
 * {@link Client} and {@link Executor} interfaces that are defined inside this
 * test class – no mocking frameworks are used as required.
 */
public class ConcurrentServerRunnerTest {

    /* -------------------------------------------------------------
     * Helper concrete classes used by the tests
     * ------------------------------------------------------------- */

    /** Simple {@link Client} implementation that records its life‑cycle. */
    private static class TestClient implements Client {
        volatile boolean runCalled = false;
        volatile boolean closeCalled = false;

        @Override
        public void run() {
            runCalled = true;
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "TestClient";
        }
    }

    /** Simple {@link ServerListener} that returns a predefined sequence of
     * clients and then throws {@link InterruptedException} to terminate the
     * server loop. */
    private static class TestListener implements ServerListener<TestClient> {
        private final Queue<TestClient> queue = new ArrayDeque<>();
        volatile boolean closeCalled = false;

        /** Enqueue a client that will be returned by the next {@code acceptClient()} call. */
        void enqueue(TestClient client) {
            queue.offer(client);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            TestClient c = queue.poll();
            if (c != null) {
                return c;
            }
            // No more clients – simulate end of work.
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "TestListener";
        }
    }

    /** Executor that runs the task synchronously in the calling thread. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Executor that always throws {@link RejectedExecutionException}. */
    private static class RejectingExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("rejected");
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     *  The behaviour of {@code configureClient} can be controlled via the
     *  {@code configureResult} field. */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {

        /** Determines the return value of {@link #configureClient(TestClient)}. */
        volatile boolean configureResult = true;

        TestConcurrentServerRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }

        /** Exposes the protected {@code setRunning} method for testing. */
        void exposeSetRunning(boolean r) {
            setRunning(r);
        }
    }

    /* -------------------------------------------------------------
     * 1. List of public methods (extracted from the source)
     * -------------------------------------------------------------
     *
     * boolean isRunning()
     * void stop() throws IOException
     * void accept(ClientVisitor<T> visitor)
     * void run()
     *
     * (Constructor) ConcurrentServerRunner(ServerListener<T> listener,
     *                                     Executor executor)
     *
     * -------------------------------------------------------------
     */

    /* -------------------------------------------------------------
     * Basic test cases for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testIsRunningInitiallyFalse() {
        TestListener listener = new TestListener();
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);
        assertFalse("Runner should not be running before start", runner.isRunning());
    }

    @Test
    public void testSetRunningChangesState() {
        TestListener listener = new TestListener();
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);
        runner.exposeSetRunning(true);
        assertTrue(runner.isRunning());
        runner.exposeSetRunning(false);
        assertFalse(runner.isRunning());
    }

    @Test
    public void testStopClosesListener() throws IOException {
        TestListener listener = new TestListener();
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);
        // No clients are registered – we only check that listener.close() is invoked.
        runner.stop();
        assertTrue("Listener close() should have been called", listener.closeCalled);
    }

    @Test(expected = IOException.class)
    public void testStopPropagatesIOExceptionFromListener() throws IOException {
        ServerListener<TestClient> badListener = new ServerListener<TestClient>() {
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                return null; // not used
            }

            @Override
            public void close() throws IOException {
                throw new IOException("listener failed to close");
            }
        };
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(badListener, exec);
        runner.stop(); // should re‑throw IOException
    }

    @Test
    public void testAcceptVisitsAllClientsAndHandlesRuntimeException() throws Exception {
        TestListener listener = new TestListener();
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);

        // Use reflection to inject two clients into the private collection.
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Collection<TestClient> clients = (java.util.Collection<TestClient>) clientsField.get(runner);
        clients.add(client1);
        clients.add(client2);

        // Visitor that throws for the first client.
        final java.util.List<TestClient> visited = new java.util.ArrayList<>();
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                visited.add(client);
                if (client == client1) {
                    throw new RuntimeException("simulated failure");
                }
            }
        };

        runner.accept(visitor);

        // Both clients must have been visited; the exception from the first one must not stop the second.
        assertThat(visited, containsInAnyOrder(client1, client2));
    }

    @Test
    public void testRunSetsRunningFlagAndExecutesClient() {
        TestListener listener = new TestListener();
        TestClient client = new TestClient();
        listener.enqueue(client); // one client, then the listener will throw InterruptedException
        Executor exec = new DirectExecutor();

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);
        runner.run(); // runs synchronously until listener throws InterruptedException

        // After run() returns the runner must have cleared the running flag.
        assertFalse("Runner should not be running after run() completes", runner.isRunning());

        // The client must have been executed (run() called) and not closed by the runner.
        assertTrue("Client.run() should have been invoked", client.runCalled);
        assertFalse("Client.close() should NOT have been invoked by the runner", client.closeCalled);
    }

    /* -------------------------------------------------------------
     * Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testConfigureClientReturnsFalseDropsConnection() {
        TestListener listener = new TestListener();
        TestClient client = new TestClient();
        listener.enqueue(client);
        Executor exec = new DirectExecutor();

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);
        runner.configureResult = false; // force configureClient to return false

        runner.run(); // should handle the false return value and close the client

        assertTrue("Client.close() must be called when configureClient returns false", client.closeCalled);
        assertFalse("Client.run() must NOT be called when configureClient returns false", client.runCalled);
    }

    @Test
    public void testExecutorRejectedExecutionExceptionClosesClient() {
        TestListener listener = new TestListener();
        TestClient client = new TestClient();
        listener.enqueue(client);
        Executor rejectingExec = new RejectingExecutor();

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, rejectingExec);
        runner.configureResult = true; // configuration succeeds

        runner.run(); // executor will reject the task

        assertTrue("Client.close() must be called when executor rejects the task", client.closeCalled);
        assertFalse("Client.run() must NOT be called when executor rejects the task", client.runCalled);
    }

    @Test
    public void testRunHandlesInterruptedExceptionFromListenerGracefully() {
        // Listener that throws InterruptedException immediately.
        ServerListener<TestClient> listener = new ServerListener<TestClient>() {
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                throw new InterruptedException("interrupt");
            }

            @Override
            public void close() {
                // no‑op
            }
        };
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);

        // Execute run() – it should swallow the InterruptedException and terminate.
        runner.run();

        // After termination the running flag must be false.
        assertFalse(runner.isRunning());
    }

    @Test
    public void testRunHandlesUnexpectedExceptionFromListener() {
        // Listener that throws a generic RuntimeException.
        ServerListener<TestClient> listener = new ServerListener<TestClient>() {
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                throw new RuntimeException("unexpected");
            }

            @Override
            public void close() {
                // no‑op
            }
        };
        Executor exec = new DirectExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec);

        // The run method catches the exception and continues to shutdown.
        runner.run();

        // Verify that the runner is no longer running.
        assertFalse(runner.isRunning());
    }
}
