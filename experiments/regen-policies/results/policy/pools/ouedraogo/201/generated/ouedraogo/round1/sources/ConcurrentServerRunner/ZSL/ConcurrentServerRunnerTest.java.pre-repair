package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentServerRunnerTest {

    /**
     * Simple {@link Client} implementation that records lifecycle calls.
     */
    private static class TestClient implements Client {
        final String name;
        volatile boolean runCalled = false;
        volatile boolean closeCalled = false;
        private final CountDownLatch startLatch;
        private final CountDownLatch finishLatch;

        TestClient(String name) {
            this(name, null, null);
        }

        TestClient(String name, CountDownLatch startLatch, CountDownLatch finishLatch) {
            this.name = name;
            this.startLatch = startLatch;
            this.finishLatch = finishLatch;
        }

        @Override
        public void run() {
            runCalled = true;
            if (startLatch != null) {
                startLatch.countDown(); // signal that run has started
            }
            // optionally block until test releases
            if (finishLatch != null) {
                try {
                    finishLatch.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                }
            }
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /**
     * Simple {@link ServerListener} that returns a predefined sequence of
     * clients and then either throws an {@link InterruptedException} or an
     * {@link IOException}.
     */
    private static class TestListener implements ServerListener<TestClient> {
        private final Queue<Object> actions = new ArrayDeque<>();
        volatile boolean closed = false;

        /**
         * Queue a client to be returned by {@link #acceptClient()}.
         */
        void enqueueClient(TestClient client) {
            actions.add(client);
        }

        /**
         * Queue an exception to be thrown by {@link #acceptClient()}.
         */
        void enqueueException(Exception e) {
            actions.add(e);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            Object next = actions.poll();
            if (next == null) {
                // No more actions – simulate shutdown via interruption
                throw new InterruptedException("no more clients");
            }
            if (next instanceof TestClient) {
                return (TestClient) next;
            }
            if (next instanceof Exception) {
                Exception e = (Exception) next;
                if (e instanceof IOException) {
                    throw (IOException) e;
                } else if (e instanceof InterruptedException) {
                    throw (InterruptedException) e;
                } else {
                    throw new RuntimeException(e);
                }
            }
            throw new IllegalStateException("Unexpected queue element");
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /**
     * Executor that records submitted {@link Runnable}s and optionally
     * throws a {@link RejectedExecutionException}.
     */
    private static class RecordingExecutor implements Executor {
        private final List<Runnable> tasks = new ArrayList<>();
        private volatile boolean reject = false;

        void setReject(boolean reject) {
            this.reject = reject;
        }

        @Override
        public void execute(Runnable command) {
            if (reject) {
                throw new RejectedExecutionException("forced rejection");
            }
            tasks.add(command);
            // Run synchronously for deterministic tests
            command.run();
        }

        List<Runnable> getTasks() {
            return Collections.unmodifiableList(tasks);
        }
    }

    /**
     * Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     * It allows us to inject the result of {@link #configureClient(Client)} and
     * to capture logging messages.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {
        private final boolean configureResult;
        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> infoMessages = new ArrayList<>();

        TestConcurrentServerRunner(ServerListener<TestClient> listener,
                                   Executor executor,
                                   boolean configureResult) {
            super(listener, executor);
            this.configureResult = configureResult;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    private TestListener listener;
    private RecordingExecutor executor;
    private TestConcurrentServerRunner runner;

    @Before
    public void setUp() {
        listener = new TestListener();
        executor = new RecordingExecutor();
    }

    @After
    public void tearDown() throws IOException {
        if (runner != null && runner.isRunning()) {
            runner.stop();
        }
    }

    @Test
    public void testRunWithSuccessfulClient() throws Exception {
        // Arrange: one client that simply records its run
        TestClient client = new TestClient("c1");
        listener.enqueueClient(client);
        // After the first client we signal termination
        listener.enqueueException(new InterruptedException("stop"));

        runner = new TestConcurrentServerRunner(listener, executor, true);

        // Act
        Thread t = new Thread(runner);
        t.start();
        t.join(2000); // wait for termination

        // Assert
        assertFalse("Runner should have stopped", runner.isRunning());
        assertTrue("Client.run() should have been called", client.runCalled);
        assertTrue("Client should have been removed after run", runner.getInfoMessages().contains("shutting down"));
        assertTrue("Listener should have been closed", listener.closed);
        // No error messages expected
        assertThat(runner.getErrorMessages(), is(empty()));
    }

    @Test
    public void testConfigureClientRejectsConnection() throws Exception {
        // Arrange: configureClient will return false, client should be closed
        TestClient client = new TestClient("rejectMe");
        listener.enqueueClient(client);
        listener.enqueueException(new InterruptedException("stop"));

        runner = new TestConcurrentServerRunner(listener, executor, false);

        // Act
        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Assert
        assertThat("Client should have been closed due to configuration rejection", client.closeCalled, is(true));
        assertThat(runner.getErrorMessages(), hasItem(containsString("connection dropped")));
    }

    @Test
    public void testExecutorRejectsExecution() throws Exception {
        // Arrange: executor will reject execution
        executor.setReject(true);
        TestClient client = new TestClient("rejectedClient");
        listener.enqueueClient(client);
        listener.enqueueException(new InterruptedException("stop"));

        runner = new TestConcurrentServerRunner(listener, executor, true);

        // Act
        Thread t = new Thread(runner);
        t.start();
        t.join(2000);

        // Assert
        assertTrue("Client should have been closed after RejectedExecutionException", client.closeCalled);
        assertThat(runner.getErrorMessages(), hasItem(containsString("connection dropped")));
    }

    @Test
    public void testAcceptVisitorIteratesClientsAndHandlesRuntimeException() throws Exception {
        // Arrange: two clients, one will cause visitor to throw
        TestClient client1 = new TestClient("c1");
        TestClient client2 = new TestClient("c2");
        // Use latches so the client threads stay alive while we test accept()
        CountDownLatch startLatch = new CountDownLatch(2);
        CountDownLatch finishLatch = new CountDownLatch(1);
        client1 = new TestClient("c1", startLatch, finishLatch);
        client2 = new TestClient("c2", startLatch, finishLatch);

        listener.enqueueClient(client1);
        listener.enqueueClient(client2);
        listener.enqueueException(new InterruptedException("stop"));

        runner = new TestConcurrentServerRunner(listener, executor, true);

        Thread serverThread = new Thread(runner);
        serverThread.start();

        // Wait until both client run() methods have started (they block on finishLatch)
        assertTrue("Clients should have started", startLatch.await(2, TimeUnit.SECONDS));

        // Visitor that throws RuntimeException for client2
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                if ("c2".equals(client.name)) {
                    throw new RuntimeException("boom");
                }
            }
        };

        // Act
        runner.accept(visitor);

        // Release the clients so the server can shut down
        finishLatch.countDown();
        serverThread.join(2000);

        // Assert
        assertThat(runner.getErrorMessages(),
                hasItem(containsString("TestClient[c2]: java.lang.RuntimeException: boom")));
    }

    @Test
    public void testStopClosesAllClientsAndListener() throws Exception {
        // Arrange: three clients that will be running when stop() is invoked
        CountDownLatch startLatch = new CountDownLatch(3);
        CountDownLatch finishLatch = new CountDownLatch(1);
        TestClient c1 = new TestClient("c1", startLatch, finishLatch);
        TestClient c2 = new TestClient("c2", startLatch, finishLatch);
        TestClient c3 = new TestClient("c3", startLatch, finishLatch);

        listener.enqueueClient(c1);
        listener.enqueueClient(c2);
        listener.enqueueClient(c3);
        // After delivering three clients, block forever (simulate server staying alive)
        // We'll rely on stop() to interrupt the thread.
        // No further actions are queued.

        runner = new TestConcurrentServerRunner(listener, executor, true);
        Thread serverThread = new Thread(runner);
        serverThread.start();

        // Ensure all three client threads have started and are blocked
        assertTrue("All clients should have started", startLatch.await(2, TimeUnit.SECONDS));

        // Act: invoke stop()
        runner.stop();

        // Allow some time for the stop processing
        serverThread.join(2000);

        // Assert
        assertTrue("All clients should have been closed by stop()", c1.closeCalled);
        assertTrue("All clients should have been closed by stop()", c2.closeCalled);
        assertTrue("All clients should have been closed by stop()", c3.closeCalled);
        assertTrue("Listener should be closed by stop()", listener.closed);
        assertFalse("Runner should not be running after stop()", runner.isRunning());
    }

    @Test
    public void testIsRunningFlagReflectsLifecycle() throws Exception {
        // Arrange: listener will block until interrupted
        listener.enqueueException(new InterruptedException("immediate stop"));
        runner = new TestConcurrentServerRunner(listener, executor, true);

        // Act: run in a separate thread
        Thread t = new Thread(runner);
        t.start();
        // Give the thread a moment to set the flag
        Thread.sleep(100);
        boolean runningDuring = runner.isRunning();

        // Wait for termination
        t.join(2000);
        boolean runningAfter = runner.isRunning();

        // Assert
        assertTrue("Runner should be reported as running while thread is active", runningDuring);
        assertFalse("Runner should not be running after thread termination", runningAfter);
    }
}
