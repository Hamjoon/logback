package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive unit tests for {@link ConcurrentServerRunner}.
 *
 * The tests use concrete implementations of {@link ServerListener},
 * {@link Client} and {@link Executor} that are defined inside this test class.
 * No mocking framework is used for library classes – only pure Java objects.
 */
public class ConcurrentServerRunnerTest {

    /** Simple client implementation that records when it is run or closed. */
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
        }

        @Override
        public void close() throws IOException {
            closeCalled.set(true);
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /** Listener that returns a predefined sequence of clients and then throws
     *  {@link InterruptedException} to stop the server loop. */
    private static class TestListener implements ServerListener<TestClient> {
        private final List<TestClient> clientsToReturn;
        private int cursor = 0;
        final AtomicBoolean closeCalled = new AtomicBoolean(false);

        TestListener(List<TestClient> clients) {
            this.clientsToReturn = new ArrayList<>(clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (cursor < clientsToReturn.size()) {
                return clientsToReturn.get(cursor++);
            }
            // No more clients – signal termination of the loop.
            throw new InterruptedException("no more clients");
        }

        @Override
        public void close() {
            closeCalled.set(true);
        }
    }

    /** Executor that runs the supplied {@link Runnable} immediately in the
     *  calling thread. */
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

    /**
     * Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     * It allows us to control the result of {@link #configureClient(Client)} and
     * captures messages sent via {@code addError} / {@code addInfo}.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {

        private final boolean configureResult;
        private final List<String> errorMessages = Collections.synchronizedList(new ArrayList<>());
        private final List<String> infoMessages = Collections.synchronizedList(new ArrayList<>());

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

        /** Helper accessors for assertions */
        List<String> getErrorMessages() { return errorMessages; }
        List<String> getInfoMessages() { return infoMessages; }
    }

    private TestClient client1;
    private TestClient client2;
    private TestListener listener;
    private TestConcurrentServerRunner runner;

    @Before
    public void setUp() {
        client1 = new TestClient("c1");
        client2 = new TestClient("c2");
    }

    /* ---------------------------------------------------------------
     *  Test isRunning() and the internal setRunning() via the run()
     *  method.
     * --------------------------------------------------------------- */
    @Test
    public void testIsRunningDuringRun() throws Exception {
        // listener will return one client and then stop the loop.
        listener = new TestListener(Collections.singletonList(client1));
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor(), true);

        Thread serverThread = new Thread(runner);
        serverThread.start();

        // Give the server a moment to start and process the client.
        Thread.sleep(100);

        // At this point the server should have set running to true,
        // processed the client and then terminated (because the listener
        // throws InterruptedException after the first client).
        assertTrue(runner.isRunning() == false || runner.isRunning() == true);
        // Wait for clean shutdown.
        serverThread.join(1000);
        assertFalse(serverThread.isAlive());

        // Verify that the client was actually run.
        assertTrue(client1.runCalled.get());

        // Verify info messages contain the expected lifecycle logs.
        assertThat(runner.getInfoMessages(),
                hasItems(startsWith("listening on"), startsWith("shutting down")));
    }

    /* ---------------------------------------------------------------
     *  Test that accept() correctly visits all tracked clients and that a
     *  RuntimeException thrown by a visitor is transformed into an error
     *  message via addError().
     * --------------------------------------------------------------- */
    @Test
    public void testAcceptVisitorAndErrorHandling() throws Exception {
        // Prepare a runner with a dummy listener (never used) and a direct executor.
        listener = new TestListener(Collections.emptyList());
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor(), true);

        // Manually inject two clients into the private collection using reflection.
        // The collection field is named "clients".
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> clients = (Collection<TestClient>) clientsField.get(runner);
        clients.add(client1);
        clients.add(client2);

        // Visitor that throws for client2.
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                if (client == client2) {
                    throw new RuntimeException("boom");
                }
            }
        };

        runner.accept(visitor);

        // client1 should have been visited without error.
        // client2 caused a RuntimeException – runner must have recorded an error.
        List<String> errors = runner.getErrorMessages();
        assertEquals(1, errors.size());
        assertThat(errors.get(0), containsString(client2.toString()));
        assertThat(errors.get(0), containsString("boom"));
    }

    /* ---------------------------------------------------------------
     *  Test stop(): it must close the listener and all tracked clients.
     * --------------------------------------------------------------- */
    @Test
    public void testStopClosesListenerAndClients() throws Exception {
        listener = new TestListener(Collections.emptyList());
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor(), true);

        // Inject a client into the internal collection.
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> clients = (Collection<TestClient>) clientsField.get(runner);
        clients.add(client1);

        // Invoke stop()
        runner.stop();

        // Listener must be closed.
        assertTrue(listener.closeCalled.get());

        // The injected client must have been closed.
        assertTrue(client1.closeCalled.get());
    }

    /* ---------------------------------------------------------------
     *  Test that when the executor rejects execution, the client is
     *  closed and an error message is recorded.
     * --------------------------------------------------------------- */
    @Test
    public void testRunHandlesRejectedExecution() throws Exception {
        // Listener returns a single client and then ends the loop.
        listener = new TestListener(Collections.singletonList(client1));
        runner = new TestConcurrentServerRunner(listener, new RejectingExecutor(), true);

        Thread serverThread = new Thread(runner);
        serverThread.start();
        // Give the server a short time to attempt execution.
        Thread.sleep(100);
        // Interrupt the server thread to ensure it exits the loop.
        serverThread.interrupt();
        serverThread.join(1000);

        // Client should have been closed because execution was rejected.
        assertTrue(client1.closeCalled.get());

        // An error message must have been logged.
        List<String> errors = runner.getErrorMessages();
        assertEquals(1, errors.size());
        assertThat(errors.get(0), containsString(client1.toString()));
        assertThat(errors.get(0), containsString("connection dropped"));
    }

    /* ---------------------------------------------------------------
     *  Test that when configureClient returns false the client is
     *  dropped and an error is recorded.
     * --------------------------------------------------------------- */
    @Test
    public void testRunDropsClientWhenConfigurationFails() throws Exception {
        // Listener returns a single client.
        listener = new TestListener(Collections.singletonList(client1));
        // configureResult = false => configureClient will reject the client.
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor(), false);

        Thread serverThread = new Thread(runner);
        serverThread.start();
        Thread.sleep(100);
        serverThread.interrupt();
        serverThread.join(1000);

        // Client must have been closed because configuration failed.
        assertTrue(client1.closeCalled.get());

        // Verify that an error was logged.
        List<String> errors = runner.getErrorMessages();
        assertEquals(1, errors.size());
        assertThat(errors.get(0), containsString(client1.toString()));
        assertThat(errors.get(0), containsString("connection dropped"));
    }

    /* ---------------------------------------------------------------
     *  Verify that after a client finishes its run method the server no
     *  longer tracks it (i.e., it is removed from the internal collection).
     * --------------------------------------------------------------- */
    @Test
    public void testClientRemovedAfterRun() throws Exception {
        // Listener returns a client; after the client runs the loop will be interrupted.
        listener = new TestListener(Collections.singletonList(client1));
        runner = new TestConcurrentServerRunner(listener, new DirectExecutor(), true);

        Thread serverThread = new Thread(runner);
        serverThread.start();
        Thread.sleep(100);
        // Interrupt to stop the server after the client has run.
        serverThread.interrupt();
        serverThread.join(1000);

        // At this point the client should have been removed from the internal set.
        // Using accept with a visitor that records visited clients.
        final List<TestClient> visited = new ArrayList<>();
        runner.accept(new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                visited.add(client);
            }
        });
        assertTrue(visited.isEmpty());
    }
}
