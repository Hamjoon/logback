package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive JUnit‑4 tests for {@link ConcurrentServerRunner}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic life‑cycle (isRunning, start/stop)</li>
 *   <li>client tracking via the internal {@code ClientWrapper}</li>
 *   <li>behaviour when {@code configureClient} rejects a client</li>
 *   <li>error handling when the {@code Executor} rejects a task</li>
 *   <li>the {@code accept} method – normal visitation and visitor throwing a
 *       {@link RuntimeException}</li>
 * </ul>
 *
 * Real concrete implementations of {@link ServerListener} and {@link Client}
 * are used – no mocking of library classes, as required.
 */
public class ConcurrentServerRunnerTest {

    /** Simple synchronous executor that runs the task in the calling thread. */
    private static final Executor SYNC_EXECUTOR = new Executor() {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    };

    /** Test implementation of {@link Client}. */
    private static class TestClient implements Client {
        private final CountDownLatch runLatch = new CountDownLatch(1);
        private final AtomicBoolean closed = new AtomicBoolean(false);
        private final String name;

        TestClient(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            runLatch.countDown(); // signal that run() was entered
            // block until explicitly closed to simulate a long‑running client
            try {
                while (!closed.get()) {
                    Thread.sleep(10);
                }
            } catch (InterruptedException ignored) {
            }
        }

        @Override
        public void close() {
            closed.set(true);
        }

        boolean isClosed() {
            return closed.get();
        }

        boolean hasRun() {
            return runLatch.getCount() == 0;
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /** Test implementation of {@link ServerListener}. */
    private static class TestListener implements ServerListener<TestClient> {
        private final Queue<TestClient> clients = new ArrayDeque<>();
        private final AtomicBoolean closed = new AtomicBoolean(false);
        private final CountDownLatch acceptLatch = new CountDownLatch(1);

        /** Enqueue a client that will be returned by the next {@code acceptClient()} call. */
        void enqueue(TestClient client) {
            clients.add(client);
        }

        /** Signal that the next call to {@code acceptClient()} should stop by throwing
         *  {@link InterruptedException}. */
        void stopAccepting() {
            acceptLatch.countDown();
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            // If the latch is released we stop the server loop.
            if (acceptLatch.getCount() == 0) {
                throw new InterruptedException("stop");
            }
            TestClient client = clients.poll();
            if (client == null) {
                // No client ready – wait a little and then retry.
                Thread.sleep(5);
                return acceptClient();
            }
            return client;
        }

        @Override
        public void close() {
            closed.set(true);
        }

        boolean isClosed() {
            return closed.get();
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} that records info/error
     *  messages and allows us to control {@code configureClient}. */
    private static class TestServerRunner extends ConcurrentServerRunner<TestClient> {
        private final List<String> infoMessages = Collections.synchronizedList(new ArrayList<>());
        private final List<String> errorMessages = Collections.synchronizedList(new ArrayList<>());
        private final boolean acceptAllClients;
        private final TestClient clientToReject; // may be null

        TestServerRunner(ServerListener<TestClient> listener,
                         Executor executor,
                         boolean acceptAllClients,
                         TestClient clientToReject) {
            super(listener, executor);
            this.acceptAllClients = acceptAllClients;
            this.clientToReject = clientToReject;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            // Simulate a rejection for a specific client if requested.
            if (!acceptAllClients && client == clientToReject) {
                return false;
            }
            return true;
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Utility to start a runner in its own thread and wait until it finishes. */
    private static Thread startRunner(Runnable runner) {
        Thread t = new Thread(runner, "ConcurrentServerRunnerTest-Thread");
        t.start();
        return t;
    }

    /** --------------------------------------------------------------------- **/
    /** 1. Basic life‑cycle: start, isRunning, stop, and client shutdown. */
    /** --------------------------------------------------------------------- **/
    @Test
    public void testRunnerLifecycleAndClientShutdown() throws Exception {
        TestListener listener = new TestListener();
        TestClient client = new TestClient("c1");
        listener.enqueue(client);
        // after the first client we ask the listener to stop accepting further clients
        listener.stopAccepting();

        TestServerRunner runner = new TestServerRunner(listener, SYNC_EXECUTOR, true, null);

        Thread runnerThread = startRunner(runner);
        // give the runner a moment to pick up the client
        Thread.sleep(50);

        assertTrue("Runner should report running while thread alive", runner.isRunning());
        assertTrue("Client.run() should have been entered", client.hasRun());

        // ask the runner to stop – this will close the listener and the client
        runner.stop();

        // wait for the runner thread to exit
        runnerThread.join(1000);
        assertFalse("Runner thread should have terminated", runnerThread.isAlive());

        assertFalse("After stop() runner must not be running", runner.isRunning());
        assertTrue("Listener must be closed by stop()", listener.isClosed());
        assertTrue("Client must be closed by stop()", client.isClosed());
    }

    /** --------------------------------------------------------------------- **/
    /** 2. configureClient returning false causes the client to be dropped. */
    /** --------------------------------------------------------------------- **/
    @Test
    public void testConfigureClientRejection() throws Exception {
        TestListener listener = new TestListener();
        TestClient badClient = new TestClient("bad");
        listener.enqueue(badClient);
        listener.stopAccepting();

        // configureClient will reject the specific badClient
        TestServerRunner runner = new TestServerRunner(listener, SYNC_EXECUTOR, false, badClient);

        Thread t = startRunner(runner);
        t.join(1000);

        // The runner should have logged an error about the dropped connection
        List<String> errors = runner.getErrorMessages();
        assertThat(errors, hasItem(containsString(badClient.toString())));

        // The client must have been closed immediately
        assertTrue("Rejected client must be closed", badClient.isClosed());
    }

    /** --------------------------------------------------------------------- **/
    /** 3. Executor rejection handling – client is closed and error logged. */
    /** --------------------------------------------------------------------- **/
    @Test
    public void testExecutorRejectionClosesClientAndLogsError() throws Exception {
        TestListener listener = new TestListener();
        TestClient client = new TestClient("c2");
        listener.enqueue(client);
        listener.stopAccepting();

        // Executor that always throws RejectedExecutionException
        Executor rejectingExecutor = new Executor() {
            @Override
            public void execute(Runnable command) {
                throw new java.util.concurrent.RejectedExecutionException("reject");
            }
        };

        TestServerRunner runner = new TestServerRunner(listener, rejectingExecutor, true, null);

        Thread t = startRunner(runner);
        t.join(1000);

        // Verify that an error containing the client description was recorded
        List<String> errors = runner.getErrorMessages();
        assertThat(errors, hasItem(containsString(client.toString())));

        // The client must have been closed because the task could not be scheduled
        assertTrue("Client must be closed after executor rejection", client.isClosed());
    }

    /** --------------------------------------------------------------------- **/
    /** 4. accept() iterates over a snapshot of the client collection and
     *    gracefully handles visitor RuntimeExceptions. */
    /** --------------------------------------------------------------------- **/
    @Test
    public void testAcceptVisitsAllClientsAndHandlesVisitorException() throws Exception {
        // Prepare a runner with two live clients.
        TestListener listener = new TestListener();
        TestClient clientA = new TestClient("A");
        TestClient clientB = new TestClient("B");
        // The clients will stay alive (they are not closed) until the test finishes.
        listener.enqueue(clientA);
        listener.enqueue(clientB);
        // we stop accepting after the two clients have been handed out
        listener.stopAccepting();

        TestServerRunner runner = new TestServerRunner(listener, SYNC_EXECUTOR, true, null);
        Thread t = startRunner(runner);
        // give the runner time to add the two clients to its internal collection
        Thread.sleep(100);

        // Use reflection to obtain the private 'clients' field and verify it contains both clients.
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> internalClients = (Collection<TestClient>) clientsField.get(runner);
        assertThat(internalClients, containsInAnyOrder(clientA, clientB));

        // Visitor that throws for the first client but succeeds for the second.
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            private boolean first = true;
            @Override
            public void visit(TestClient client) {
                if (first) {
                    first = false;
                    throw new RuntimeException("boom");
                }
                // second client – no exception
            }
        };

        // Execute accept – it should not propagate the exception.
        runner.accept(visitor);

        // The runner must have logged an error for the client that threw.
        List<String> errors = runner.getErrorMessages();
        assertThat(errors, hasItem(containsString(clientA.toString())));

        // Clean up
        runner.stop();
        t.join(1000);
    }

    /** --------------------------------------------------------------------- **/
    /** 5. Ensure that the internal ClientWrapper adds/removes the client correctly. */
    /** --------------------------------------------------------------------- **/
    @Test
    public void testClientWrapperAddsAndRemovesClient() throws Exception {
        TestListener listener = new TestListener();
        TestClient client = new TestClient("wrapped");
        listener.enqueue(client);
        listener.stopAccepting();

        TestServerRunner runner = new TestServerRunner(listener, SYNC_EXECUTOR, true, null);
        Thread t = startRunner(runner);
        Thread.sleep(50); // let the client be handed to the wrapper

        // At this point the client should be inside the runner's collection.
        java.lang.reflect.Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<TestClient> internalClients = (Collection<TestClient>) clientsField.get(runner);
        assertTrue("Client must be tracked while running", internalClients.contains(client));

        // Now stop the runner – the wrapper will finally remove the client.
        runner.stop();
        t.join(1000);
        assertFalse("After shutdown the client must have been removed from tracking",
                internalClients.contains(client));
    }
}
