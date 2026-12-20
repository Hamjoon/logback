package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/**
 * Test suite for {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunnerTest {

    /** Simple executor that runs tasks synchronously. */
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
            throw new RejectedExecutionException("reject");
        }
    }

    /** Minimal {@link Client} implementation used in tests. */
    private static class TestClient implements Client {
        volatile boolean runCalled = false;
        volatile boolean closed = false;

        @Override
        public void run() {
            runCalled = true;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /**
     * {@link ServerListener} that returns a predefined sequence of clients
     * and then throws {@link InterruptedException} to end the accept loop.
     */
    private static class SequenceListener implements ServerListener<TestClient> {
        private final Queue<TestClient> queue = new LinkedList<>();
        private volatile boolean closed = false;

        /** Adds a client that will be returned by the next {@code acceptClient()} call. */
        void addClient(TestClient client) {
            queue.add(client);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            TestClient client = queue.poll();
            if (client != null) {
                return client;
            }
            // No more clients – stop the server loop.
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Concrete implementation of {@link ConcurrentServerRunner} for testing.
     * It records messages passed to {@code addError} / {@code addInfo}
     * so that assertions can be made on logging behaviour.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        final List<String> errorMessages = new ArrayList<>();
        final List<String> infoMessages = new ArrayList<>();

        TestConcurrentServerRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(TestClient client) {
            // For most tests we accept every client.
            return true;
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        /** Helper to retrieve the captured error messages. */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        /** Helper to retrieve the captured info messages. */
        List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    private SequenceListener listener;
    private TestConcurrentServerRunner runner;

    @Before
    public void setUp() {
        listener = new SequenceListener();
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor());
    }

    /** 1. Verify the initial running state is false. */
    @Test
    public void testInitialRunningState() {
        assertFalse("Runner should not be running before start", runner.isRunning());
    }

    /** 2. Run the server loop once and verify that it stops correctly. */
    @Test
    public void testRunLifecycle() throws Exception {
        TestClient client = new TestClient();
        listener.addClient(client); // one client, after that the listener will end the loop

        Thread t = new Thread(runner);
        t.start();
        t.join(2000); // wait for termination (should be quick)

        assertFalse("Runner should have stopped after listener interruption", runner.isRunning());
        assertTrue("Client.run() must have been invoked", client.runCalled);
        // after the loop finishes the listener should be closed by the runner
        assertTrue("Listener must be closed after run finishes", listener.isClosed());
    }

    /** 3. Ensure that a client is added to the tracking collection while it runs
     *     and removed afterwards. The test checks that after the server finishes,
     *     an {@code accept} call visits no clients. */
    @Test
    public void testClientTrackingViaAccept() throws Exception {
        TestClient client = new TestClient();
        listener.addClient(client);

        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // After the server has stopped there should be no tracked clients.
        final List<TestClient> visited = new ArrayList<>();
        runner.accept(new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient c) {
                visited.add(c);
            }
        });
        assertTrue("No clients should be tracked after server termination", visited.isEmpty());
    }

    /** 4. Verify that {@code accept} continues processing other clients even if a
     *     visitor throws a {@link RuntimeException} for one of them. */
    @Test
    public void testAcceptVisitorExceptionHandling() {
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        // Manually add clients to the runner's internal collection via reflection
        // (since addClient is private). We simulate this by invoking the runner's
        // private wrapper through the public API: run() will add the client.
        // For simplicity we start the runner with both clients already queued.
        listener.addClient(client1);
        listener.addClient(client2);
        // Ensure the runner exits after the two clients.
        Thread t = new Thread(runner);
        t.start();
        try {
            t.join(2000);
        } catch (InterruptedException e) {
            fail("Thread join interrupted");
        }

        // Visitor that throws on the first client.
        final List<TestClient> visited = new ArrayList<>();
        runner.accept(new ClientVisitor<TestClient>() {
            private boolean first = true;
            @Override
            public void visit(TestClient c) {
                if (first) {
                    first = false;
                    throw new RuntimeException("boom");
                }
                visited.add(c);
            }
        });

        // The runner should have recorded an error message for the exception.
        assertFalse("Error messages should have been recorded", runner.getErrorMessages().isEmpty());
        // The second client must have been visited despite the exception on the first.
        assertEquals("Only the second client should have been visited", 1, visited.size());
        assertSame("Visited client should be the second one", client2, visited.get(0));
    }

    /** 5. Verify that {@code stop()} closes both the listener and all tracked clients. */
    @Test
    public void testStopClosesClientsAndListener() throws Exception {
        TestClient client = new TestClient();
        listener.addClient(client);

        // Start the server in a separate thread; it will block waiting for more clients.
        Thread t = new Thread(runner);
        t.start();

        // Give the runner a moment to accept the client.
        Thread.sleep(100);

        // Now invoke stop.
        runner.stop();

        // After stop, the client must be closed and the listener must be closed.
        assertTrue("Client must be closed after stop()", client.closed);
        assertTrue("Listener must be closed after stop()", listener.isClosed());

        // The runner thread should finish promptly.
        t.join(2000);
        assertFalse("Runner should no longer be running after stop()", runner.isRunning());
    }

    /** 6. Ensure that an {@link IOException} thrown by the listener's {@code close}
     *     propagates out of {@code stop()}. */
    @Test(expected = IOException.class)
    public void testStopPropagatesIOException() throws Exception {
        // Listener that throws IOException on close.
        ServerListener<TestClient> badListener = new ServerListener<TestClient>() {
            @Override
            public TestClient acceptClient() {
                return null; // never used
            }

            @Override
            public void close() throws IOException {
                throw new IOException("listener close failure");
            }
        };
        TestConcurrentServerRunner badRunner = new TestConcurrentServerRunner(badListener, new DirectExecutor());
        badRunner.stop(); // should throw IOException
    }

    /** 7. Verify that when the executor rejects execution, the client is closed
     *     and an error is recorded. */
    @Test
    public void testRejectedExecutionHandling() throws Exception {
        TestClient client = new TestClient();
        listener.addClient(client);

        // Runner using an executor that always rejects.
        TestConcurrentServerRunner rejectingRunner = new TestConcurrentServerRunner(listener, new RejectingExecutor());

        Thread t = new Thread(rejectingRunner);
        t.start();
        t.join(2000);

        // The client should have been closed because execution was rejected.
        assertTrue("Client must be closed after rejected execution", client.closed);
        // An error message about the dropped connection must have been recorded.
        assertFalse("Error messages should contain a rejection notice", rejectingRunner.getErrorMessages().isEmpty());
        boolean containsDrop = rejectingRunner.getErrorMessages().stream()
                .anyMatch(msg -> msg.contains("connection dropped"));
        assertTrue("Error message should mention connection dropped", containsDrop);
    }

    /** 8. Verify that {@code configureClient} returning false causes the client to be dropped. */
    @Test
    public void testConfigureClientRejectsClient() throws Exception {
        // Subclass that rejects every client.
        TestConcurrentServerRunner rejectingConfigRunner = new TestConcurrentServerRunner(listener, new DirectExecutor()) {
            @Override
            protected boolean configureClient(TestClient client) {
                return false; // reject
            }
        };

        TestClient client = new TestClient();
        listener.addClient(client);

        Thread t = new Thread(rejectingConfigRunner);
        t.start();
        t.join(2000);

        // Client should have been closed because configuration failed.
        assertTrue("Client must be closed when configureClient returns false", client.closed);
        // An error message about the dropped connection must have been recorded.
        assertFalse("Error messages should contain a configuration drop notice", rejectingConfigRunner.getErrorMessages().isEmpty());
        boolean containsDrop = rejectingConfigRunner.getErrorMessages().stream()
                .anyMatch(msg -> msg.contains("connection dropped"));
        assertTrue("Error message should mention connection dropped", containsDrop);
    }
}
