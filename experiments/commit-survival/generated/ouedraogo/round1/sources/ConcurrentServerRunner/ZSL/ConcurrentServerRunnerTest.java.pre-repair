package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link ConcurrentServerRunner}.
 *
 * The tests use concrete implementations of {@link ServerListener} and {@link Client}
 * that are defined as inner classes. No external mocking frameworks are used for
 * library types – the tests instantiate real objects as required.
 */
public class ConcurrentServerRunnerTest {

    /** Simple client implementation that records its lifecycle events. */
    private static class TestClient implements Client {
        private volatile boolean runCalled = false;
        private volatile boolean closeCalled = false;
        private final String name;

        TestClient(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            runCalled = true;
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        boolean isRunCalled() {
            return runCalled;
        }

        boolean isCloseCalled() {
            return closeCalled;
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /** ServerListener that returns a predefined sequence of clients and then
     *  throws {@link InterruptedException} to stop the server loop. */
    private static class TestServerListener implements ServerListener<TestClient> {
        private final List<TestClient> clients;
        private int index = 0;
        private volatile boolean closed = false;

        TestServerListener(TestClient... clients) {
            this.clients = Arrays.asList(clients);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (index < clients.size()) {
                return clients.get(index++);
            }
            // Signal the server to exit its loop.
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
     * Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     * It records messages sent to {@code addError} / {@code addInfo} and provides
     * a configurable {@link #configureClient(Client)} behaviour.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<TestClient> {

        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> infoMessages = new ArrayList<>();
        private final boolean configureResult;

        /**
         * @param listener        the listener to use
         * @param executor        executor that runs client wrappers
         * @param configureResult value returned by {@link #configureClient(TestClient)}
         */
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

    /** Executor that runs tasks synchronously in the calling thread. */
    private static final Executor DIRECT_EXECUTOR = new Executor() {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    };

    /** Executor that always throws {@link RejectedExecutionException}. */
    private static final Executor REJECTING_EXECUTOR = new Executor() {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("reject");
        }
    };

    /** Helper to inject a client into the private {@code clients} collection via reflection. */
    private void injectClientIntoRunner(ConcurrentServerRunner<TestClient> runner, TestClient client) throws Exception {
        java.lang.reflect.Field field = ConcurrentServerRunner.class.getDeclaredField("clients");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> coll = (Collection<TestClient>) field.get(runner);
        coll.add(client);
    }

    /** Helper to retrieve the private lock (used only for reflection cleanup). */
    @SuppressWarnings("unused")
    private Lock getClientsLock(ConcurrentServerRunner<TestClient> runner) throws Exception {
        java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("clientsLock");
        f.setAccessible(true);
        return (Lock) f.get(runner);
    }

    @Test
    public void testRunSetsRunningFlagAndProcessesClient() throws Exception {
        TestClient client = new TestClient("c1");
        TestServerListener listener = new TestServerListener(client);
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, DIRECT_EXECUTOR, true);

        // Run the server loop – it will process one client and then receive an
        // InterruptedException, causing it to exit.
        runner.run();

        // Verify that the client was executed.
        assertTrue("client.run() should have been called", client.isRunCalled());

        // After the loop exits, the runner must no longer be marked as running.
        assertFalse("runner.isRunning() should be false after run() returns", runner.isRunning());

        // Verify informational logging.
        assertThat(runner.getInfoMessages(), hasItem(startsWith("listening on")));
        assertThat(runner.getInfoMessages(), hasItem("shutting down"));
    }

    @Test
    public void testConfigureClientRejectsConnection() throws Exception {
        TestClient client = new TestClient("rejectMe");
        TestServerListener listener = new TestServerListener(client);
        // configureResult = false forces a rejection.
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, DIRECT_EXECUTOR, false);

        runner.run();

        // The client should have been closed because configureClient returned false.
        assertTrue("client.close() should have been called on rejection", client.isCloseCalled());

        // An error message describing the dropped connection must be recorded.
        assertThat(runner.getErrorMessages(),
                hasItem(containsString("connection dropped")));
        assertThat(runner.getErrorMessages(),
                hasItem(containsString(client.toString())));
    }

    @Test
    public void testExecutorRejectsClientExecution() throws Exception {
        TestClient client = new TestClient("c2");
        TestServerListener listener = new TestServerListener(client);
        // configureResult = true, but executor will reject.
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, REJECTING_EXECUTOR, true);

        runner.run();

        // The client must be closed because the executor rejected execution.
        assertTrue("client.close() should have been called after RejectedExecutionException", client.isCloseCalled());

        // An appropriate error message must be logged.
        assertThat(runner.getErrorMessages(),
                hasItem(containsString("connection dropped")));
        assertThat(runner.getErrorMessages(),
                hasItem(containsString(client.toString())));
    }

    @Test
    public void testAcceptIteratesOverClientsAndHandlesVisitorException() throws Exception {
        // Prepare two clients and inject them directly into the runner's collection.
        TestClient clientA = new TestClient("A");
        TestClient clientB = new TestClient("B");
        TestServerListener listener = new TestServerListener(); // no clients needed for accept test
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, DIRECT_EXECUTOR, true);

        injectClientIntoRunner(runner, clientA);
        injectClientIntoRunner(runner, clientB);

        // Visitor that throws a RuntimeException for clientA.
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                if ("A".equals(client.name)) {
                    throw new RuntimeException("boom");
                }
                client.run(); // mark as visited
            }
        };

        runner.accept(visitor);

        // clientB should have been visited (run called), clientA should not.
        assertTrue("clientB.run() should be called by visitor", clientB.isRunCalled());
        assertFalse("clientA.run() should not be called due to exception", clientA.isRunCalled());

        // The runtime exception must have been captured as an error.
        assertThat(runner.getErrorMessages(),
                hasItem(containsString("boom")));
        assertThat(runner.getErrorMessages(),
                hasItem(containsString(clientA.toString())));
    }

    @Test
    public void testStopClosesListenerAndAllTrackedClients() throws Exception {
        TestClient client1 = new TestClient("c1");
        TestClient client2 = new TestClient("c2");
        TestServerListener listener = new TestServerListener(); // listener will not be used for accept

        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, DIRECT_EXECUTOR, true);

        // Manually add clients to the internal collection.
        injectClientIntoRunner(runner, client1);
        injectClientIntoRunner(runner, client2);

        // Invoke stop – it should close the listener and each client.
        runner.stop();

        assertTrue("listener should be closed after stop()", listener.isClosed());
        assertTrue("client1 should be closed after stop()", client1.isCloseCalled());
        assertTrue("client2 should be closed after stop()", client2.isCloseCalled());
    }

    @Test
    public void testIsRunningReflectsInternalState() throws Exception {
        TestServerListener listener = new TestServerListener(); // no client, will immediately interrupt
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listener, DIRECT_EXECUTOR, true);

        // Before run() – not running.
        assertFalse(runner.isRunning());

        // Run in a separate thread so we can inspect the flag while the loop is active.
        Thread serverThread = new Thread(() -> runner.run());
        serverThread.start();

        // Wait a tiny moment to let the thread set the flag.
        Thread.sleep(50);
        assertTrue("runner should report running while thread is alive", runner.isRunning());

        // Interrupt the thread to finish the loop.
        serverThread.interrupt();
        serverThread.join(1000);

        // After termination, flag must be false again.
        assertFalse("runner should report not running after termination", runner.isRunning());
    }
}
