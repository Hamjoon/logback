package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentServerRunner}.
 *
 * The suite follows the “three‑expert” scenario: each public method of the
 * class is exercised by at least one test that reflects typical usage,
 * edge‑cases and error handling.  All test objects are concrete implementations
 * built from the APIs that appear in the source code – no external mocking of
 * library types is performed.
 */
public class ConcurrentServerRunnerTest {

    /** Simple {@link Client} implementation used in the tests. */
    private static class TestClient implements Client {
        volatile boolean runCalled = false;
        volatile boolean closed = false;
        final String name;

        TestClient(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            runCalled = true;
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /** Concrete {@link ServerListener} that can be scripted with a queue of clients. */
    private static class TestServerListener implements ServerListener<TestClient> {
        private final Queue<TestClient> queue = new ArrayDeque<>();
        volatile boolean closed = false;
        volatile boolean acceptCalled = false;

        /** Enqueue a client that will be returned by the next {@code acceptClient()} call. */
        void enqueue(TestClient client) {
            queue.offer(client);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            acceptCalled = true;
            TestClient client = queue.poll();
            if (client != null) {
                return client;
            }
            // No more clients – simulate shutdown by throwing InterruptedException.
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public String toString() {
            return "TestServerListener";
        }
    }

    /** Simple {@link Executor} that runs tasks synchronously. */
    private static class DirectExecutor implements Executor {
        final List<Runnable> executed = new ArrayList<>();

        @Override
        public void execute(Runnable command) {
            executed.add(command);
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

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing. */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        /** Determines the result of {@link #configureClient(TestClient)}. */
        private final AtomicBoolean configureResult = new AtomicBoolean(true);
        /** Captures the last client passed to {@code configureClient}. */
        volatile TestClient lastConfigured = null;

        TestConcurrentServerRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        /** Allows a test to control the outcome of client configuration. */
        void setConfigureResult(boolean result) {
            configureResult.set(result);
        }

        @Override
        protected boolean configureClient(TestClient client) {
            lastConfigured = client;
            return configureResult.get();
        }
    }

    private TestServerListener listener;
    private DirectExecutor directExecutor;
    private TestConcurrentServerRunner runner;
    private Thread runnerThread;

    @Before
    public void setUp() {
        listener = new TestServerListener();
        directExecutor = new DirectExecutor();
        runner = new TestConcurrentServerRunner(listener, directExecutor);
    }

    @After
    public void tearDown() throws InterruptedException {
        // Ensure the runner thread is not left alive.
        if (runnerThread != null && runnerThread.isAlive()) {
            runnerThread.interrupt();
            runnerThread.join(1000);
        }
    }

    /** Helper to start the runner in its own thread and wait until it becomes running. */
    private void startRunner() throws InterruptedException {
        runnerThread = new Thread(runner);
        runnerThread.start();
        // Busy‑wait until the runner reports it is running (or timeout after 1 s).
        long deadline = System.currentTimeMillis() + 1000;
        while (!runner.isRunning() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue("Runner should have entered running state", runner.isRunning());
    }

    /** --------------------------- isRunning() --------------------------- */

    @Test
    public void testIsRunningTransitions() throws Exception {
        // Initially not running.
        assertFalse(runner.isRunning());

        // Start the runner – it should become running.
        startRunner();

        // Stop it via interrupt; the run loop will exit.
        runnerThread.interrupt();
        runnerThread.join(1000);
        assertFalse("Runner should have cleared running flag after stop", runner.isRunning());
    }

    /** --------------------------- stop() --------------------------- */

    @Test
    public void testStopClosesListenerAndAllClients() throws Exception {
        // Prepare two clients that will be tracked by the runner.
        TestClient c1 = new TestClient("c1");
        TestClient c2 = new TestClient("c2");
        // Manually add them to the internal collection via the wrapper (simulating normal flow).
        runner.accept(new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) { /* no‑op */ }
        });
        // Use the private addClient/removeClient via the wrapper by invoking run once.
        // Enqueue a client so that run() will add it to the collection.
        listener.enqueue(c1);
        startRunner(); // this will accept c1, configure it (true), and execute it synchronously.

        // At this point c1 is in the collection and has been run.
        assertTrue(c1.runCalled);
        // Enqueue a second client but do NOT start the runner again; we add it directly.
        // Simulate that the runner is already tracking c2.
        // Use reflection to add c2 to the private collection (allowed for testing internal state).
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> clients = (Collection<TestClient>) clientsField.get(runner);
        java.lang.reflect.Method addClientMethod = ConcurrentServerRunner.class.getDeclaredMethod("addClient", Client.class);
        addClientMethod.setAccessible(true);
        addClientMethod.invoke(runner, c2);
        assertTrue("c2 should be present in internal collection", clients.contains(c2));

        // Invoke stop()
        runner.stop();

        // Verify listener closed.
        assertTrue("Listener should be closed after stop()", listener.closed);
        // Verify both clients closed.
        assertTrue("c1 should be closed after stop()", c1.closed);
        assertTrue("c2 should be closed after stop()", c2.closed);
    }

    /** --------------------------- accept(ClientVisitor) --------------------------- */

    @Test
    public void testAcceptInvokesVisitorOnCopyAndHandlesExceptions() throws Exception {
        // Prepare three clients and add them to the internal collection via reflection.
        TestClient a = new TestClient("A");
        TestClient b = new TestClient("B");
        TestClient c = new TestClient("C");

        java.lang.reflect.Method addClientMethod = ConcurrentServerRunner.class.getDeclaredMethod("addClient", Client.class);
        addClientMethod.setAccessible(true);
        addClientMethod.invoke(runner, a);
        addClientMethod.invoke(runner, b);
        addClientMethod.invoke(runner, c);

        // Visitor that throws on client B.
        List<TestClient> visited = new ArrayList<>();
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                visited.add(client);
                if ("B".equals(client.name)) {
                    throw new RuntimeException("boom");
                }
            }
        };

        // The accept method must not propagate the RuntimeException.
        runner.accept(visitor);

        // Verify that each client was visited exactly once.
        assertEquals("All three clients should have been visited", 3, visited.size());
        assertTrue(visited.containsAll(Arrays.asList(a, b, c)));

        // No assertion on logging – we only guarantee no exception escapes.
    }

    /** --------------------------- run() – normal client handling --------------------------- */

    @Test
    public void testRunAcceptsClientConfiguresAndExecutes() throws Exception {
        // Enqueue a client that will be accepted.
        TestClient client = new TestClient("client1");
        listener.enqueue(client);

        // Start the runner in a separate thread.
        startRunner();

        // Wait a little to let the client be processed.
        Thread.sleep(100);

        // Verify that configureClient was called and returned true.
        assertSame("configureClient should receive the accepted client",
                client, runner.lastConfigured);

        // Verify that the client was executed (run() called) via the DirectExecutor.
        assertTrue("Client.run() should have been invoked", client.runCalled);

        // Verify that the client was removed from the internal collection after execution.
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> clients = (Collection<TestClient>) clientsField.get(runner);
        assertFalse("Client should have been removed after execution", clients.contains(client));

        // Shut down the runner.
        runnerThread.interrupt();
        runnerThread.join(1000);
        assertFalse(runner.isRunning());
    }

    /** --------------------------- run() – client configuration fails --------------------------- */

    @Test
    public void testRunDropsClientWhenConfigureFails() throws Exception {
        // Force configureClient to return false.
        runner.setConfigureResult(false);

        TestClient client = new TestClient("badClient");
        listener.enqueue(client);

        startRunner();

        Thread.sleep(100);

        // Since configuration failed, client.run() must NOT have been called.
        assertFalse("Client.run() must not be called when configuration fails", client.runCalled);
        // Client must have been closed.
        assertTrue("Client must be closed when configuration fails", client.closed);

        // No task should have been submitted to the executor.
        assertTrue("Executor should have no executed tasks", directExecutor.executed.isEmpty());

        // Clean up.
        runnerThread.interrupt();
        runnerThread.join(1000);
    }

    /** --------------------------- run() – executor rejects client --------------------------- */

    @Test
    public void testRunHandlesRejectedExecutionException() throws Exception {
        // Use a rejecting executor.
        RejectingExecutor rejectingExecutor = new RejectingExecutor();
        TestConcurrentServerRunner rejectingRunner = new TestConcurrentServerRunner(listener, rejectingExecutor);

        TestClient client = new TestClient("rejectedClient");
        listener.enqueue(client);

        // Start the runner.
        Thread runnerThread2 = new Thread(rejectingRunner);
        runnerThread2.start();
        // Wait until running.
        long deadline = System.currentTimeMillis() + 1000;
        while (!rejectingRunner.isRunning() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue(rejectingRunner.isRunning());

        // Allow some time for the accept loop to hit the reject.
        Thread.sleep(100);

        // The client should have been closed because execution was rejected.
        assertTrue("Client must be closed when executor rejects it", client.closed);

        // Shut down.
        runnerThread2.interrupt();
        runnerThread2.join(1000);
    }

    /** --------------------------- run() – interruption handling --------------------------- */

    @Test
    public void testRunExitsOnInterruptedExceptionFromListener() throws Exception {
        // Listener will immediately throw InterruptedException (no clients).
        // No need to enqueue anything.

        startRunner();

        // The runner thread should already have exited because acceptClient threw.
        runnerThread.join(1000);
        assertFalse("Runner thread should have terminated", runnerThread.isAlive());
        assertFalse("Running flag must be false after termination", runner.isRunning());
        // Listener must be closed (run() calls listener.close() in finally block).
        assertTrue("Listener should be closed after run finishes", listener.closed);
    }

    /** --------------------------- copyClients (indirect) --------------------------- */

    @Test
    public void testCopyClientsProvidesSnapshot() throws Exception {
        // Add two clients via reflection.
        TestClient x = new TestClient("X");
        TestClient y = new TestClient("Y");
        java.lang.reflect.Method addClientMethod = ConcurrentServerRunner.class.getDeclaredMethod("addClient", Client.class);
        addClientMethod.setAccessible(true);
        addClientMethod.invoke(runner, x);
        addClientMethod.invoke(runner, y);

        // Capture snapshot.
        java.lang.reflect.Method copyClientsMethod = ConcurrentServerRunner.class.getDeclaredMethod("copyClients");
        copyClientsMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> snapshot = (Collection<TestClient>) copyClientsMethod.invoke(runner);

        // Modify original collection: remove X.
        java.lang.reflect.Method removeClientMethod = ConcurrentServerRunner.class.getDeclaredMethod("removeClient", Client.class);
        removeClientMethod.setAccessible(true);
        removeClientMethod.invoke(runner, x);

        // Snapshot must still contain both X and Y.
        assertTrue(snapshot.contains(x));
        assertTrue(snapshot.contains(y));
        assertEquals(2, snapshot.size());
    }
}
