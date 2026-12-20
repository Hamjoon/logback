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
 * The tests exercise:
 * <ul>
 *   <li>public API: {@code isRunning()}, {@code stop()}, {@code accept(...)} and {@code run()}</li>
 *   <li>edge‑cases such as client configuration failure, executor rejection, visitor
 *       runtime exceptions and proper shutdown handling.</li>
 *   <li>internal client tracking via the {@code accept(...)} method.</li>
 * </ul>
 *
 * No external mocking frameworks are used; concrete test doubles are provided
 * for all required interfaces.
 */
public class ConcurrentServerRunnerTest {

    /* --------------------------------------------------------------------- *
     *  Test Doubles
     * --------------------------------------------------------------------- */

    /** Simple {@link Client} implementation that records its lifecycle events. */
    private static class TestClient implements Client {
        final String name;
        final AtomicBoolean runCalled = new AtomicBoolean(false);
        final AtomicBoolean closeCalled = new AtomicBoolean(false);

        TestClient(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            runCalled.set(true);
            // Simulate some work
            try { Thread.sleep(10); } catch (InterruptedException ignored) {}
        }

        @Override
        public void close() {
            closeCalled.set(true);
        }

        @Override public String toString() { return "TestClient[" + name + "]"; }
    }

    /** {@link ServerListener} that returns a predetermined sequence of clients. */
    private static class TestListener implements ServerListener<TestClient> {
        private final Queue<TestClient> clientQueue = new ArrayDeque<>();
        private final AtomicBoolean closed = new AtomicBoolean(false);
        private final AtomicBoolean interrupted = new AtomicBoolean(false);

        /** Enqueue a client that will be returned by {@code acceptClient()}. */
        void addClient(TestClient client) {
            clientQueue.offer(client);
        }

        /** Cause the next call to {@code acceptClient()} to throw {@link InterruptedException}. */
        void triggerInterrupt() {
            interrupted.set(true);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (closed.get()) {
                throw new IOException("Listener already closed");
            }
            if (interrupted.getAndSet(false)) {
                throw new InterruptedException("Simulated interrupt");
            }
            TestClient client = clientQueue.poll();
            if (client == null) {
                // No more clients – block until interrupted
                Thread.sleep(Long.MAX_VALUE);
                return null; // unreachable
            }
            return client;
        }

        @Override
        public void close() {
            closed.set(true);
        }

        boolean isClosed() { return closed.get(); }
    }

    /** {@link Executor} that always throws {@link RejectedExecutionException}. */
    private static class RejectingExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("Executor rejected task");
        }
    }

    /** {@link Executor} that runs tasks synchronously in the calling thread. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing. */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        /** Clients for which {@code configureClient} must return {@code false}. */
        private final Set<TestClient> rejectSet = Collections.newSetFromMap(new IdentityHashMap<>());
        /** Recorded error and info messages. */
        final List<String> errors = new ArrayList<>();
        final List<String> infos  = new ArrayList<>();

        TestConcurrentServerRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        /** Mark a client to be rejected by {@code configureClient}. */
        void rejectClient(TestClient client) {
            rejectSet.add(client);
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return !rejectSet.contains(client);
        }

        /* Capture logging for assertions */
        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test Fixtures
     * --------------------------------------------------------------------- */

    private TestListener listener;
    private TestConcurrentServerRunner runner;
    private ExecutorService executor;

    @Before
    public void setUp() {
        listener = new TestListener();
        executor = Executors.newSingleThreadExecutor();
        runner = new TestConcurrentServerRunner(listener, executor);
    }

    @After
    public void tearDown() throws IOException {
        // Ensure clean shutdown even if a test failed
        if (runner.isRunning()) {
            runner.stop();
        }
        executor.shutdownNow();
    }

    /* --------------------------------------------------------------------- *
     *  1. Public method signatures (extracted for documentation)
     * --------------------------------------------------------------------- *
     *
     * boolean isRunning()
     * void stop() throws IOException
     * void accept(ClientVisitor<TestClient> visitor)
     * void run()
     *
     * --------------------------------------------------------------------- */

    /** Basic sanity check – runner is not running before {@code run()} is invoked. */
    @Test
    public void testInitialRunningState() {
        assertFalse("Runner should not be running before start", runner.isRunning());
    }

    /** Verify that {@code run()} sets the running flag, processes a client,
     *  and clears the flag after the thread is interrupted. */
    @Test
    public void testRunLifecycleAndInterrupt() throws Exception {
        TestClient client = new TestClient("c1");
        listener.addClient(client);
        listener.triggerInterrupt(); // cause loop to exit after first client

        Thread t = new Thread(runner);
        t.start();

        // Give the runner a moment to start and process the client
        Thread.sleep(100);

        assertTrue("Runner should be running while thread is alive", runner.isRunning());
        assertTrue("Client.run() should have been invoked", client.runCalled.get());

        // Interrupt the thread to stop the loop
        t.interrupt();
        t.join(500);

        assertFalse("Runner should have cleared running flag after stop", runner.isRunning());
        assertTrue("Client.close() should be called during shutdown", client.closeCalled.get());
        assertTrue("Listener should be closed by runner", listener.isClosed());

        // Verify informational messages
        assertTrue(runner.infos.stream().anyMatch(s -> s.contains("listening on")));
        assertTrue(runner.infos.stream().anyMatch(s -> s.contains("shutting down")));
    }

    /** {@code accept(...)} should visit each currently tracked client.
     *  After shutdown there must be no tracked clients. */
    @Test
    public void testAcceptVisitsTrackedClients() throws Exception {
        TestClient client1 = new TestClient("c1");
        TestClient client2 = new TestClient("c2");
        listener.addClient(client1);
        listener.addClient(client2);
        listener.triggerInterrupt(); // stop after two clients

        Thread t = new Thread(runner);
        t.start();
        Thread.sleep(200);
        t.interrupt();
        t.join();

        // At this point both clients have been processed and should have been removed.
        final List<TestClient> visited = new ArrayList<>();
        runner.accept(new ClientVisitor<TestClient>() {
            @Override public void visit(TestClient client) {
                visited.add(client);
            }
        });
        assertTrue("No clients should be tracked after shutdown", visited.isEmpty());
    }

    /** If {@code configureClient} returns {@code false}, the client must be dropped
     *  and closed without being added to the tracked collection. */
    @Test
    public void testConfigureClientFailureDropsConnection() throws Exception {
        TestClient badClient = new TestClient("bad");
        listener.addClient(badClient);
        runner.rejectClient(badClient); // force configureClient to return false
        listener.triggerInterrupt();    // stop after first client

        Thread t = new Thread(runner);
        t.start();
        t.join(500);

        assertTrue("Bad client should be closed due to configuration failure", badClient.closeCalled.get());
        // Ensure the client was never added (accept should see zero clients)
        final List<TestClient> visited = new ArrayList<>();
        runner.accept(visited::add);
        assertTrue("Bad client must not be tracked", visited.isEmpty());
        assertTrue(runner.errors.stream().anyMatch(m -> m.contains("connection dropped")));
    }

    /** When the executor rejects execution, the client must be closed and an error logged. */
    @Test
    public void testExecutorRejectionDropsConnection() throws Exception {
        // Use a rejecting executor
        TestConcurrentServerRunner rejectingRunner =
                new TestConcurrentServerRunner(listener, new RejectingExecutor());

        TestClient client = new TestClient("c1");
        listener.addClient(client);
        listener.triggerInterrupt(); // stop after first client

        Thread t = new Thread(rejectingRunner);
        t.start();
        t.join(500);

        assertTrue("Client must be closed when executor rejects", client.closeCalled.get());
        assertTrue(rejectingRunner.errors.stream()
                .anyMatch(m -> m.contains("connection dropped")));
    }

    /** {@code accept(...)} must handle a {@link RuntimeException} thrown by the visitor
     *  and log the error without propagating the exception. */
    @Test
    public void testAcceptVisitorRuntimeExceptionHandled() throws Exception {
        TestClient client = new TestClient("c1");
        listener.addClient(client);
        listener.triggerInterrupt(); // stop after first client

        Thread t = new Thread(runner);
        t.start();
        t.join(500);

        runner.accept(new ClientVisitor<TestClient>() {
            @Override public void visit(TestClient c) {
                throw new RuntimeException("visitor failure");
            }
        });

        assertTrue("Error from visitor should be recorded", runner.errors.stream()
                .anyMatch(msg -> msg.contains("visitor failure")));
    }

    /** {@code stop()} must close the listener and all tracked clients. */
    @Test
    public void testStopClosesListenerAndClients() throws Exception {
        TestClient client = new TestClient("c1");
        listener.addClient(client);
        listener.triggerInterrupt(); // after first client stop loop

        Thread t = new Thread(runner);
        t.start();
        Thread.sleep(100);
        runner.stop(); // explicit stop

        assertTrue("Listener must be closed by stop()", listener.isClosed());
        assertTrue("Client must be closed by stop()", client.closeCalled.get());

        // After stop, runner should not be running
        assertFalse(runner.isRunning());
    }
}
