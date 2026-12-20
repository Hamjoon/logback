package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentServerRunner}.
 *
 * The suite follows the steps described in the task:
 *   1. List public methods.
 *   2. Provide basic tests for each method.
 *   3. Identify edge‑cases / exception scenarios.
 *   4. Add tests for those scenarios.
 *   5. Merge everything into a single test class.
 *
 * All test doubles (listener, client, executor) are real concrete
 * implementations – no mocking of library interfaces is performed.
 */
public class ConcurrentServerRunnerTest {

    /** -------------------------------------------------------------
     *  Public API of ConcurrentServerRunner (extracted from source)
     *  -------------------------------------------------------------
     *   boolean isRunning()
     *   void stop() throws IOException
     *   void accept(ClientVisitor<T> visitor)
     *   void run()
     */

    /* -----------------------------------------------------------------
     *  Helper concrete implementations used by the tests
     * ----------------------------------------------------------------- */

    /** Simple {@link Client} that can be instructed to block or to throw. */
    private static class TestClient implements Client {
        private final CountDownLatch startLatch = new CountDownLatch(1);
        private final CountDownLatch finishLatch = new CountDownLatch(1);
        private volatile boolean closed = false;
        private volatile boolean runInvoked = false;

        /** Makes the {@link #run()} method block until {@link #unblock()} is called. */
        public void blockUntilUnblocked() {
            startLatch.countDown();
            try {
                finishLatch.await(); // wait for test to unblock
            } catch (InterruptedException ignored) { }
        }

        /** Unblocks a previously blocked {@link #run()}. */
        public void unblock() {
            finishLatch.countDown();
        }

        /** Waits until {@link #run()} has entered the blocking state. */
        public void awaitRunStarted() throws InterruptedException {
            startLatch.await();
        }

        @Override
        public void run() {
            runInvoked = true;
            blockUntilUnblocked();
        }

        @Override
        public void close() {
            closed = true;
            // also unblock in case the client is waiting
            unblock();
        }

        public boolean isClosed() {
            return closed;
        }

        public boolean isRunInvoked() {
            return runInvoked;
        }
    }

    /** Simple {@link ServerListener} that yields a predefined sequence of clients
     *  and then throws an {@link InterruptedException} to terminate the server loop. */
    private static class SequenceServerListener implements ServerListener<TestClient> {
        private final List<TestClient> clients;
        private int index = 0;
        private volatile boolean closed = false;

        public SequenceServerListener(TestClient... clients) {
            this.clients = new ArrayList<>();
            Collections.addAll(this.clients, clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (index < clients.size()) {
                return clients.get(index++);
            }
            // Signal end of work – the server loop will exit on InterruptedException
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /** Executor that runs tasks synchronously, but can be configured to throw
     *  {@link RejectedExecutionException} for the next task. */
    private static class ConfigurableExecutor implements Executor {
        private volatile boolean rejectNext = false;
        private final List<Runnable> executed = new ArrayList<>();

        public void rejectNext() {
            rejectNext = true;
        }

        public List<Runnable> getExecuted() {
            return executed;
        }

        @Override
        public void execute(Runnable command) {
            if (rejectNext) {
                rejectNext = false;
                throw new RejectedExecutionException("forced rejection");
            }
            executed.add(command);
            command.run(); // synchronous execution
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     *  It records calls to {@code addError}/{@code addInfo} so that assertions can be made
     *  about logging behaviour. */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();
        private final boolean alwaysConfigure;

        /** @param alwaysConfigure if {@code true} {@link #configureClient} always returns {@code true};
         *                         otherwise it returns {@code false} (used to test the drop‑connection path). */
        public TestConcurrentServerRunner(ServerListener<TestClient> listener,
                                          Executor executor,
                                          boolean alwaysConfigure) {
            super(listener, executor);
            this.alwaysConfigure = alwaysConfigure;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return alwaysConfigure;
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /* -----------------------------------------------------------------
     *  BASIC TESTS – one per public method
     * ----------------------------------------------------------------- */

    @Test
    public void testIsRunning_initiallyFalse() {
        ServerListener<TestClient> dummyListener = new SequenceServerListener();
        Executor dummyExecutor = command -> { };
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(dummyListener, dummyExecutor, true);
        assertFalse("Runner should not be running before start", runner.isRunning());
    }

    @Test
    public void testRun_setsRunningFlagAndStopsOnInterrupt() throws Exception {
        // Listener that immediately throws InterruptedException – this forces the loop to exit.
        ServerListener<TestClient> listener = new SequenceServerListener();
        Executor executor = command -> { }; // no-op executor
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, executor, true);

        Thread t = new Thread(runner);
        t.start();

        // give the thread a moment to enter run()
        Thread.sleep(50);
        assertTrue("Runner should have set running flag to true", runner.isRunning());

        // interrupt to break the loop
        t.interrupt();
        t.join(2000);

        assertFalse("Runner should have cleared running flag after termination", runner.isRunning());
        // verify that shutdown messages were logged
        assertTrue(runner.getInfos().contains("shutting down"));
    }

    @Test
    public void testAccept_visitsAllClients_andHandlesVisitorException() {
        // Prepare two clients
        TestClient c1 = new TestClient();
        TestClient c2 = new TestClient();

        // Listener will not be used – we insert clients directly into the internal collection
        ServerListener<TestClient> listener = new SequenceServerListener();
        ConfigurableExecutor exec = new ConfigurableExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, exec, true);

        // Manually add clients via the private wrapper (by invoking run on a wrapper)
        // The wrapper adds the client to the tracking collection.
        runner.run(); // will immediately exit because listener throws InterruptedException
        // At this point no clients are tracked – we need to simulate tracking:
        // Use reflection to access the private addClient method.
        try {
            java.lang.reflect.Method addClient = ConcurrentServerRunner.class
                    .getDeclaredMethod("addClient", Client.class);
            addClient.setAccessible(true);
            addClient.invoke(runner, c1);
            addClient.invoke(runner, c2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Visitor that throws on the first client
        ClientVisitor<TestClient> visitor = client -> {
            if (client == c1) {
                throw new RuntimeException("boom");
            }
        };

        runner.accept(visitor);

        // Expect an error entry for the exception on c1
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("boom"));
        // No error for c2 – visitation succeeded
    }

    @Test
    public void testStop_closesListenerAndAllClients() throws Exception {
        // Create a client that will block inside run()
        TestClient client = new TestClient();

        // Listener will return exactly this client and then block on InterruptedException
        SequenceServerListener listener = new SequenceServerListener(client);
        ConfigurableExecutor executor = new ConfigurableExecutor();

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, executor, true);

        Thread serverThread = new Thread(runner);
        serverThread.start();

        // Wait until the client has entered its run() method (and therefore is tracked)
        client.awaitRunStarted();

        // At this point the client is tracked; now invoke stop()
        runner.stop();

        // Listener must be closed
        assertTrue("Listener should be closed by stop()", listener.isClosed());

        // Client must be closed even though it was still running
        assertTrue("Client should be closed by stop()", client.isClosed());

        // After stop, the server thread should exit
        serverThread.join(2000);
        assertFalse("Server thread should have terminated", serverThread.isAlive());
    }

    /* -----------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     * ----------------------------------------------------------------- */

    @Test
    public void testConfigureClientReturnsFalse_dropsConnection() throws Exception {
        TestClient client = new TestClient();

        // Listener returns the client once
        SequenceServerListener listener = new SequenceServerListener(client);
        ConfigurableExecutor executor = new ConfigurableExecutor();

        // Runner with configureClient returning false
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, executor, false);

        Thread t = new Thread(runner);
        t.start();

        // Let the server accept the client and then terminate (InterruptedException)
        t.join(2000);

        // Client must have been closed because configuration failed
        assertTrue("Client should be closed when configureClient returns false", client.isClosed());

        // An error message about the dropped connection must be logged
        assertFalse(runner.getErrors().isEmpty());
        assertTrue(runner.getErrors().get(0).contains("connection dropped"));
    }

    @Test
    public void testExecutorRejectsTask_dropsConnection() throws Exception {
        TestClient client = new TestClient();

        // Listener returns the client once
        SequenceServerListener listener = new SequenceServerListener(client);
        ConfigurableExecutor executor = new ConfigurableExecutor();
        executor.rejectNext(); // make the next execute() throw RejectedExecutionException

        // Runner with configureClient returning true
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, executor, true);

        Thread t = new Thread(runner);
        t.start();

        // Let the server accept the client and then terminate (InterruptedException)
        t.join(2000);

        // Because the executor rejected the task, the client must be closed
        assertTrue("Client should be closed when executor rejects the task", client.isClosed());

        // An error about the dropped connection must be logged
        assertFalse(runner.getErrors().isEmpty());
        assertTrue(runner.getErrors().get(0).contains("connection dropped"));
    }

    @Test
    public void testListenerThrowsIOException_logsErrorAndContinues() throws Exception {
        // Listener that throws IOException on first call, then returns a client, then throws InterruptedException
        ServerListener<TestClient> flakyListener = new ServerListener<TestClient>() {
            private int call = 0;
            private final TestClient client = new TestClient();
            private volatile boolean closed = false;

            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                call++;
                if (call == 1) {
                    throw new IOException("simulated IO failure");
                } else if (call == 2) {
                    return client;
                } else {
                    throw new InterruptedException("end");
                }
            }

            @Override
            public void close() {
                closed = true;
            }

            public boolean isClosed() {
                return closed;
            }
        };

        ConfigurableExecutor executor = new ConfigurableExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(flakyListener, executor, true);

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // The IOException should have been logged as an error
        assertFalse(runner.getErrors().isEmpty());
        assertTrue(runner.getErrors().stream().anyMatch(msg -> msg.contains("listener:")));

        // The client from the second call should have been processed (run invoked)
        // Since the executor runs synchronously, the client will have been closed after run finishes.
        // We can verify that no client remains tracked (no explicit API, but we know no errors about drop)
        assertTrue(runner.getInfos().contains("shutting down"));
    }

    @Test
    public void testAccept_withVisitorThrowingRuntimeException_continuesProcessing() {
        // Two clients
        TestClient c1 = new TestClient();
        TestClient c2 = new TestClient();

        // Listener not used – we inject clients directly via reflection
        ServerListener<TestClient> listener = new SequenceServerListener();
        ConfigurableExecutor executor = new ConfigurableExecutor();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, executor, true);

        // Add clients to internal collection via reflection
        try {
            java.lang.reflect.Method addClient = ConcurrentServerRunner.class
                    .getDeclaredMethod("addClient", Client.class);
            addClient.setAccessible(true);
            addClient.invoke(runner, c1);
            addClient.invoke(runner, c2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Visitor that throws on the first client
        ClientVisitor<TestClient> visitor = client -> {
            if (client == c1) {
                throw new RuntimeException("visitor failure");
            }
        };

        runner.accept(visitor);

        // Verify that an error entry was added for the exception but processing continued
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("visitor failure"));
    }
}
