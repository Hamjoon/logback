package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/**
 * Unit tests for {@link ConcurrentServerRunner}.
 *
 * The tests use concrete implementations of the library interfaces
 * (ServerListener, Client, Executor) instead of mocks, as required.
 */
public class ConcurrentServerRunnerTest {

    /* --------------------------------------------------------------------- */
    /* Helper test classes                                                  */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Client} implementation that records lifecycle calls. */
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

    /** {@link ServerListener} that returns a pre‑programmed sequence of clients. */
    private static class SequenceServerListener implements ServerListener<TestClient> {
        private final List<TestClient> clients;
        private int index = 0;
        volatile boolean closeCalled = false;

        SequenceServerListener(TestClient... clients) {
            this.clients = new ArrayList<>();
            Collections.addAll(this.clients, clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (index >= clients.size()) {
                // Signal the runner to stop by throwing InterruptedException
                throw new InterruptedException("no more clients");
            }
            return clients.get(index++);
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "SequenceServerListener";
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
            throw new RejectedExecutionException("rejected");
        }
    }

    /**
     * Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     * The {@code configureClient} behaviour can be toggled via the
     * {@code configureResult} field.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {

        /** Determines what {@link #configureClient} returns. */
        boolean configureResult = true;

        /** Captured error messages from {@code addError}. */
        final List<String> errorMessages = new ArrayList<>();

        TestConcurrentServerRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }

        @Override
        public void addError(String msg) {
            // keep a copy for assertions while still delegating to the base impl
            errorMessages.add(msg);
            super.addError(msg);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                         */
    /* --------------------------------------------------------------------- */

    private TestClient client;
    private SequenceServerListener listener;
    private TestConcurrentServerRunner runner;
    private DirectExecutor directExecutor;

    @Before
    public void setUp() {
        client = new TestClient();
        listener = new SequenceServerListener(client);
        directExecutor = new DirectExecutor();
        runner = new TestConcurrentServerRunner(listener, directExecutor);
    }

    @After
    public void tearDown() {
        // Ensure the runner is stopped after each test to avoid stray threads.
        try {
            runner.stop();
        } catch (IOException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public method extraction (informative – not a test case)           */
    /* --------------------------------------------------------------------- */

    /**
     * The public API of {@code ConcurrentServerRunner} consists of:
     *
     * <ul>
     *   <li>{@code public ConcurrentServerRunner(ServerListener<T> listener, Executor executor)}</li>
     *   <li>{@code public boolean isRunning()}</li>
     *   <li>{@code public void stop() throws IOException}</li>
     *   <li>{@code public void accept(ClientVisitor<T> visitor)}</li>
     *   <li>{@code public void run()}</li>
     * </ul>
     */

    /* --------------------------------------------------------------------- */
    /* 2. Basic functional tests                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsRunningInitiallyFalse() {
        assertFalse(runner.isRunning());
    }

    @Test
    public void testRunSetsRunningFlagAndStopsWhenInterrupted() throws Exception {
        Thread t = new Thread(runner);
        t.start();

        // Wait for the runner thread to finish (it will stop after the listener throws InterruptedException)
        t.join(2000);

        assertFalse(runner.isRunning());
        assertTrue("client.run() should have been invoked", client.runCalled);
    }

    @Test
    public void testStopClosesListenerAndConnectedClients() throws Exception {
        // Start the runner so the client gets added to the internal collection
        Thread t = new Thread(runner);
        t.start();
        t.join(2000); // let it process the single client and exit

        // At this point the client has been added and then removed by the wrapper.
        // To verify that stop() still attempts to close any client that might be present,
        // we manually add a client via a second run iteration.
        TestClient secondClient = new TestClient();
        SequenceServerListener secondListener = new SequenceServerListener(secondClient) {
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                // Return the client once, then throw InterruptedException to end the loop.
                if (!closeCalled) {
                    return secondClient;
                }
                throw new InterruptedException();
            }
        };
        runner = new TestConcurrentServerRunner(secondListener, directExecutor);
        Thread t2 = new Thread(runner);
        t2.start();
        // Give the runner a moment to accept the client
        Thread.sleep(100);
        // Now invoke stop – it should close the listener and the client
        runner.stop();

        assertTrue("listener.close() should have been called", secondListener.closeCalled);
        assertTrue("client.close() should have been called by stop()", secondClient.closeCalled);
        t2.join(2000);
    }

    @Test
    public void testAcceptInvokesVisitorForAllTrackedClients() throws Exception {
        // Run the server once so that the client is tracked during execution
        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Visitor that records visited clients
        final List<TestClient> visited = new ArrayList<>();
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient c) {
                visited.add(c);
            }
        };

        runner.accept(visitor);
        // The client was added and then removed by the wrapper, but accept works on a snapshot.
        // Since the runner has already completed, the snapshot is empty.
        // To test the visitor logic we need a runner that still has a client in its collection.
        // We'll simulate that by starting a second runner and invoking accept while it is running.

        TestClient liveClient = new TestClient();
        SequenceServerListener liveListener = new SequenceServerListener(liveClient) {
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                // Return the client once, then block until interrupted.
                if (!closeCalled) {
                    return liveClient;
                }
                throw new InterruptedException();
            }
        };
        runner = new TestConcurrentServerRunner(liveListener, directExecutor);
        Thread liveThread = new Thread(runner);
        liveThread.start();

        // Give the runner a moment to accept the client (client will be added to the internal set)
        Thread.sleep(100);
        runner.accept(visitor);
        assertEquals("Visitor should have seen exactly one client", 1, visited.size());
        assertSame(liveClient, visited.get(0));

        // Clean up
        runner.stop();
        liveThread.join(2000);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case and exception handling tests                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigureClientReturnsFalseDropsClient() throws Exception {
        // Force configureClient to return false
        runner.configureResult = false;

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Client should have been closed because configuration failed
        assertTrue("client.close() should be called when configureClient returns false",
                client.closeCalled);
        // The client should NOT have been submitted to the executor (run flag stays false)
        assertFalse("client.run() must not be called when configuration fails", client.runCalled);
    }

    @Test
    public void testExecutorRejectsExecutionClientIsClosed() throws Exception {
        // Use an executor that always rejects
        runner = new TestConcurrentServerRunner(listener, new RejectingExecutor());

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        assertTrue("client.close() must be called when executor rejects", client.closeCalled);
        assertFalse("client.run() must not be called when executor rejects", client.runCalled);
        assertEquals(1, runner.errorMessages.size());
        assertThat(runner.errorMessages.get(0), Matchers.containsString("connection dropped"));
    }

    @Test
    public void testAcceptContinuesWhenVisitorThrowsRuntimeException() throws Exception {
        // Run the server so that the internal client collection contains one client
        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Visitor that throws for the first client but records that it was invoked
        final List<TestClient> visited = new ArrayList<>();
        ClientVisitor<TestClient> badVisitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient c) {
                visited.add(c);
                throw new RuntimeException("visitor failure");
            }
        };

        runner.accept(badVisitor);
        // The exception must be caught inside accept; the test should continue.
        assertEquals(1, visited.size());
        // Verify that an error message was recorded via addError
        assertEquals(1, runner.errorMessages.size());
        assertThat(runner.errorMessages.get(0), Matchers.containsString("visitor failure"));
    }

    @Test
    public void testRunHandlesListenerIOExceptionGracefully() throws Exception {
        // Listener that throws IOException on first accept
        ServerListener<TestClient> throwingListener = new ServerListener<TestClient>() {
            volatile boolean closed = false;
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                throw new IOException("simulated I/O error");
            }

            @Override
            public void close() {
                closed = true;
            }
        };

        runner = new TestConcurrentServerRunner(throwingListener, directExecutor);
        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // The runner should have logged an error and then shut down.
        assertFalse(runner.isRunning());
        assertEquals(1, runner.errorMessages.size());
        assertThat(runner.errorMessages.get(0), Matchers.containsString("listener:"));
        assertTrue(((ServerListener<?>) throwingListener).closeCalled);
    }

    @Test
    public void testRunStopsWhenThreadInterrupted() throws Exception {
        // Listener that blocks until interrupted
        ServerListener<TestClient> blockingListener = new ServerListener<TestClient>() {
            volatile boolean closed = false;
            @Override
            public TestClient acceptClient() throws IOException, InterruptedException {
                Thread.sleep(5000); // long sleep to simulate blocking accept
                return null; // never reached
            }

            @Override
            public void close() {
                closed = true;
            }
        };

        runner = new TestConcurrentServerRunner(blockingListener, directExecutor);
        Thread t = new Thread(runner);
        t.start();

        // Give the thread a moment to start and block in acceptClient()
        Thread.sleep(200);
        // Interrupt the thread – the run() method catches InterruptedException and exits.
        t.interrupt();
        t.join(2000);

        assertFalse(runner.isRunning());
        assertTrue(((ServerListener<?>) blockingListener).closeCalled);
    }
}
