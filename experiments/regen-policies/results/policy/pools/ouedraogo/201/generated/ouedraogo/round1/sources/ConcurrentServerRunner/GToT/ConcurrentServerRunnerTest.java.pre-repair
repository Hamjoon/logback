package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentServerRunner}.
 *
 * The suite covers:
 *   • public API (isRunning, stop, accept, run)
 *   • edge‑cases such as configuration failure, executor rejection,
 *     listener exceptions and visitor runtime exceptions
 *   • proper client tracking via the internal {@code ClientWrapper}
 */
public class ConcurrentServerRunnerTest {

    /* --------------------------------------------------------------------- */
    /* Helper test doubles                                                   */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Client} implementation that records its lifecycle. */
    private static class TestClient implements Client {
        final AtomicBoolean closed = new AtomicBoolean(false);
        final AtomicBoolean runCalled = new AtomicBoolean(false);
        final String name;

        TestClient(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            runCalled.set(true);
            // simulate some work – we just spin a little
            try {
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
            }
        }

        @Override
        public void close() {
            closed.set(true);
        }

        @Override
        public String toString() {
            return "TestClient[" + name + "]";
        }
    }

    /** {@link ServerListener} that can be programmed to return a sequence of
     *  clients or to throw exceptions. */
    private static class TestListener implements ServerListener<TestClient> {
        private final List<TestClient> clientsToReturn = new ArrayList<>();
        private final AtomicInteger callCount = new AtomicInteger(0);
        private volatile boolean closed = false;
        private volatile IOException ioExceptionToThrow = null;
        private volatile InterruptedException interruptExceptionToThrow = null;

        /** add a client that will be returned on the next {@code acceptClient()} call */
        void enqueueClient(TestClient client) {
            clientsToReturn.add(client);
        }

        /** cause the next {@code acceptClient()} to throw the given {@code IOException} */
        void setIOException(IOException ex) {
            this.ioExceptionToThrow = ex;
        }

        /** cause the next {@code acceptClient()} to throw the given {@code InterruptedException} */
        void setInterruptedException(InterruptedException ex) {
            this.interruptExceptionToThrow = ex;
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (ioExceptionToThrow != null) {
                IOException ex = ioExceptionToThrow;
                ioExceptionToThrow = null; // only once
                throw ex;
            }
            if (interruptExceptionToThrow != null) {
                InterruptedException ex = interruptExceptionToThrow;
                interruptExceptionToThrow = null;
                throw ex;
            }
            if (clientsToReturn.isEmpty()) {
                // block the thread – the runner will be interrupted in the test
                Thread.sleep(Long.MAX_VALUE);
                return null; // never reached
            }
            callCount.incrementAndGet();
            return clientsToReturn.remove(0);
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }

        int getCallCount() {
            return callCount.get();
        }
    }

    /** Simple {@link Executor} that can be toggled to reject tasks. */
    private static class TestExecutor implements Executor {
        private volatile boolean reject = false;
        private final List<Runnable> executed = new ArrayList<>();

        /** When {@code true} the next {@code execute} call throws {@link RejectedExecutionException}. */
        void setReject(boolean reject) {
            this.reject = reject;
        }

        List<Runnable> getExecuted() {
            return executed;
        }

        @Override
        public void execute(Runnable command) {
            if (reject) {
                reject = false; // reject only once per test configuration
                throw new RejectedExecutionException("forced rejection");
            }
            executed.add(command);
            command.run(); // run immediately – simplifies synchronization
        }
    }

    /** Concrete subclass of {@link ConcurrentServerRunner} used for testing.
     *
     *  It allows the test to control the outcome of {@code configureClient}
     *  and to capture error/info messages via overridden {@code addError}/{@code addInfo}. */
    private static class ConcreteRunner extends ConcurrentServerRunner<TestClient> {
        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();
        private volatile boolean configureResult = true; // default “successful”

        ConcreteRunner(ServerListener<TestClient> listener, Executor executor) {
            super(listener, executor);
        }

        /** let the test decide whether {@code configureClient} succeeds */
        void setConfigureResult(boolean result) {
            this.configureResult = result;
        }

        List<String> getErrors() {
            return errors;
        }

        List<String> getInfos() {
            return infos;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                          */
    /* --------------------------------------------------------------------- */

    private TestListener listener;
    private TestExecutor executor;
    private ConcreteRunner runner;
    private Thread runnerThread;

    @Before
    public void setUp() {
        listener = new TestListener();
        executor = new TestExecutor();
        runner = new ConcreteRunner(listener, executor);
    }

    @After
    public void tearDown() throws InterruptedException {
        // Ensure the runner thread is terminated after each test
        if (runnerThread != null && runnerThread.isAlive()) {
            runnerThread.interrupt();
            runnerThread.join(100);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public API: isRunning()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void isRunningReflectsLifecycle() throws Exception {
        // arrange – a listener that will block; we will interrupt it later
        // (no client needed for this test)
        runnerThread = new Thread(runner);
        runnerThread.start();

        // give the runner a little time to set the flag
        Thread.sleep(20);
        assertTrue("Runner should report running after thread start", runner.isRunning());

        // stop the runner
        runnerThread.interrupt();
        runnerThread.join(200);
        assertFalse("Runner should report not running after termination", runner.isRunning());
    }

    /* --------------------------------------------------------------------- */
    /* 2. stop() – normal shutdown                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void stopClosesListenerAndAllTrackedClients() throws Exception {
        // Prepare a client that will be accepted and then kept alive
        TestClient client = new TestClient("c1");
        listener.enqueueClient(client);

        // start the runner – it will accept the client, configure it (default true)
        // and execute it via the executor (which runs it immediately)
        runnerThread = new Thread(runner);
        runnerThread.start();

        // give the runner time to process the client
        Thread.sleep(50);
        assertTrue("Client.run() should have been called", client.runCalled.get());

        // now invoke stop – it should close the listener and the client (via accept)
        runner.stop();

        assertTrue("Listener must be closed by stop()", listener.isClosed());
        assertTrue("Client must be closed by stop()", client.closed.get());

        // runner should have shut down
        assertFalse("Runner should not be running after stop()", runner.isRunning());
    }

    /* --------------------------------------------------------------------- */
    /* 3. accept() – visitor runtime exception handling                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void acceptContinuesWhenVisitorThrowsRuntimeException() throws Exception {
        // two clients in the internal collection
        TestClient c1 = new TestClient("c1");
        TestClient c2 = new TestClient("c2");
        // we need them to be tracked – use the runner's private addClient via reflection
        // (allowed for testing private state)
        java.lang.reflect.Method addClient = ConcurrentServerRunner.class
                .getDeclaredMethod("addClient", Client.class);
        addClient.setAccessible(true);
        addClient.invoke(runner, c1);
        addClient.invoke(runner, c2);

        // visitor that throws on the first client
        ClientVisitor<TestClient> visitor = new ClientVisitor<TestClient>() {
            private boolean first = true;

            @Override
            public void visit(TestClient client) {
                if (first) {
                    first = false;
                    throw new RuntimeException("boom");
                }
                // second client – normal processing (no‑op)
            }
        };

        runner.accept(visitor);

        // verify that an error was recorded for the first client only
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("boom"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. run() – normal client handling                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void runAcceptsClientAndExecutesIt() throws Exception {
        TestClient client = new TestClient("c1");
        listener.enqueueClient(client);
        // after the first client we make the listener throw InterruptedException
        // to break the loop cleanly
        listener.setInterruptedException(new InterruptedException());

        runnerThread = new Thread(runner);
        runnerThread.start();

        // wait for the runner to finish
        runnerThread.join(200);

        // assertions
        assertTrue("Listener should have been closed at the end of run()", listener.isClosed());
        assertTrue("Client.run() must have been invoked", client.runCalled.get());
        assertFalse("Client must have been removed from tracking after run()", client.closed.get());
        // the info messages should contain the listening and shutting down texts
        assertTrue(runner.getInfos().stream().anyMatch(s -> s.contains("listening on")));
        assertTrue(runner.getInfos().stream().anyMatch(s -> s.contains("shutting down")));
    }

    /* --------------------------------------------------------------------- */
    /* 5. run() – configureClient returns false (connection dropped)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void runDropsClientWhenConfigurationFails() throws Exception {
        TestClient client = new TestClient("bad");
        listener.enqueueClient(client);
        listener.setInterruptedException(new InterruptedException()); // stop after first client

        runner.setConfigureResult(false); // force configureClient to fail

        runnerThread = new Thread(runner);
        runnerThread.start();
        runnerThread.join(200);

        // client should have been closed because configuration failed
        assertTrue("Client must be closed when configuration fails", client.closed.get());

        // an error message about the dropped connection should be logged
        assertTrue(runner.getErrors().stream()
                .anyMatch(msg -> msg.contains("connection dropped") && msg.contains(client.toString())));
    }

    /* --------------------------------------------------------------------- */
    /* 6. run() – executor rejects execution (RejectedExecutionException)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void runClosesClientWhenExecutorRejects() throws Exception {
        TestClient client = new TestClient("c1");
        listener.enqueueClient(client);
        listener.setInterruptedException(new InterruptedException());

        executor.setReject(true); // make the next execute() throw

        runnerThread = new Thread(runner);
        runnerThread.start();
        runnerThread.join(200);

        // client must be closed because the executor rejected it
        assertTrue("Client must be closed when executor rejects", client.closed.get());

        // error message about connection dropped must be present
        assertTrue(runner.getErrors().stream()
                .anyMatch(msg -> msg.contains("connection dropped") && msg.contains(client.toString())));
    }

    /* --------------------------------------------------------------------- */
    /* 7. run() – listener throws IOException (should be logged)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void runLogsErrorWhenListenerThrowsIOException() throws Exception {
        listener.setIOException(new IOException("listener I/O failure"));

        runnerThread = new Thread(runner);
        runnerThread.start();
        runnerThread.join(200);

        // verify that an error containing the exception message was recorded
        assertTrue(runner.getErrors().stream()
                .anyMatch(msg -> msg.contains("listener:") && msg.contains("listener I/O failure")));

        // runner must have shut down cleanly
        assertFalse(runner.isRunning());
        assertTrue(listener.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /* 8. stop() – when no clients are tracked, should still close listener   */
    /* --------------------------------------------------------------------- */

    @Test
    public void stopWithoutClientsJustClosesListener() throws Exception {
        // No client is ever added to the runner
        runner.stop();

        assertTrue("Listener must be closed even when no clients are present",
                listener.isClosed());
        assertTrue("No errors should be logged when stopping empty runner",
                runner.getErrors().isEmpty());
    }
}
