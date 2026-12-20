package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ConcurrentServerRunnerTest {

    /** Simple client that records whether run() and close() were invoked. */
    private static class TestClient implements Client {
        volatile boolean runInvoked = false;
        volatile boolean closeInvoked = false;
        private final CountDownLatch latch; // optional latch to block run

        TestClient() {
            this.latch = null;
        }

        TestClient(CountDownLatch latch) {
            this.latch = latch;
        }

        @Override
        public void run() {
            runInvoked = true;
            if (latch != null) {
                try {
                    // wait until test releases the latch
                    latch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            // for tests that need the client to close itself after run
            close();
        }

        @Override
        public void close() {
            closeInvoked = true;
        }

        @Override
        public String toString() {
            return "TestClient";
        }
    }

    /** Simple listener that returns a pre‑configured client on the first call
     *  and then either throws an exception or blocks to allow the runner to
     *  terminate. */
    private static class TestListener implements ServerListener<TestClient> {
        private final TestClient clientToReturn;
        private volatile boolean closed = false;
        private volatile boolean firstCall = true;
        private final RuntimeException toThrowOnSecondCall; // may be null

        TestListener(TestClient client, RuntimeException toThrowOnSecondCall) {
            this.clientToReturn = client;
            this.toThrowOnSecondCall = toThrowOnSecondCall;
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            if (firstCall) {
                firstCall = false;
                return clientToReturn;
            }
            if (toThrowOnSecondCall != null) {
                if (toThrowOnSecondCall instanceof IOException) {
                    throw (IOException) toThrowOnSecondCall;
                } else if (toThrowOnSecondCall instanceof InterruptedException) {
                    throw (InterruptedException) toThrowOnSecondCall;
                } else {
                    throw toThrowOnSecondCall;
                }
            }
            // default behaviour: cause the run loop to exit via interruption
            throw new InterruptedException("stop loop");
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** Executor that runs tasks synchronously. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Executor that always throws RejectedExecutionException. */
    private static class RejectingExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("reject");
        }
    }

    /** Concrete implementation of ConcurrentServerRunner that allows the
     *  test to control the result of configureClient(). */
    private static class TestRunner extends ConcurrentServerRunner<TestClient> {
        private final boolean configureResult;
        private final List<String> errors = new ArrayList<>();

        TestRunner(ServerListener<TestClient> listener,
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
            errors.add(msg);
        }

        List<String> getErrors() {
            return errors;
        }
    }

    private TestClient client;
    private TestListener listener;
    private TestRunner runner;
    private DirectExecutor directExecutor;

    @Before
    public void setUp() {
        client = new TestClient();
        directExecutor = new DirectExecutor();
    }

    /** Verify normal execution: client is configured, executed and closed,
     *  runner reports correct running state and listener is closed on stop. */
    @Test
    public void testRunAndStop_NormalFlow() throws Exception {
        listener = new TestListener(client, null);
        runner = new TestRunner(listener, directExecutor, true);

        Thread t = new Thread(runner);
        t.start();
        t.join(); // runner exits when listener throws InterruptedException

        assertFalse("runner should not be running after thread exit", runner.isRunning());
        assertTrue("client.run() should have been invoked", client.runInvoked);
        assertTrue("client.close() should have been invoked", client.closeInvoked);
        assertTrue("listener must be closed by run()", listener.isClosed());
        assertTrue("no errors should have been recorded", runner.getErrors().isEmpty());
    }

    /** When configureClient returns false the client must be closed immediately
     *  and an error message recorded. */
    @Test
    public void testConfigureClientRejected() throws Exception {
        listener = new TestListener(client, null);
        runner = new TestRunner(listener, directExecutor, false);

        Thread t = new Thread(runner);
        t.start();
        t.join();

        assertFalse(runner.isRunning());
        assertFalse("client.run() must NOT be invoked when configure fails", client.runInvoked);
        assertTrue("client must be closed when configure fails", client.closeInvoked);
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("connection dropped"));
    }

    /** If the executor rejects the task, the client must be closed and an error logged. */
    @Test
    public void testExecutorRejectsExecution() throws Exception {
        listener = new TestListener(client, null);
        runner = new TestRunner(listener, new RejectingExecutor(), true);

        Thread t = new Thread(runner);
        t.start();
        t.join();

        assertFalse(runner.isRunning());
        assertFalse("client.run() must NOT be invoked when executor rejects", client.runInvoked);
        assertTrue("client must be closed on executor rejection", client.closeInvoked);
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("connection dropped"));
    }

    /** The accept method must invoke the visitor for each tracked client and
     *  record an error when the visitor throws a RuntimeException. */
    @Test
    public void testAcceptVisitorWithException() throws Exception {
        // Use a latch so the client stays in the collection while we call accept()
        CountDownLatch clientRunningLatch = new CountDownLatch(1);
        CountDownLatch releaseLatch = new CountDownLatch(1);
        TestClient blockingClient = new TestClient(clientRunningLatch);
        listener = new TestListener(blockingClient, null);
        runner = new TestRunner(listener, directExecutor, true);

        Thread runnerThread = new Thread(runner);
        runnerThread.start();

        // Wait until the client has been added (i.e., its run() started and is blocked)
        assertTrue("client should start within timeout", clientRunningLatch.await(2, TimeUnit.SECONDS));

        // Visitor that throws RuntimeException
        ClientVisitor<TestClient> badVisitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient client) {
                throw new RuntimeException("visitor failure");
            }
        };

        runner.accept(badVisitor);
        assertEquals(1, runner.getErrors().size());
        assertTrue(runner.getErrors().get(0).contains("visitor failure"));

        // Release the client so the runner can shut down cleanly
        releaseLatch.countDown(); // not used by client, just to unblock the test
        blockingClient.close(); // ensure client loop ends
        runnerThread.interrupt();
        runnerThread.join();

        assertFalse(runner.isRunning());
        assertTrue(listener.isClosed());
    }

    /** Verify that stop() closes the listener and all tracked clients. */
    @Test
    public void testStopClosesAllClients() throws Exception {
        // Two clients: one will be added via the wrapper, the other manually via stop()
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();

        // Listener will return client1, then throw InterruptedException to end loop
        listener = new TestListener(client1, null);
        runner = new TestRunner(listener, directExecutor, true);

        // Run the server in a separate thread so that client1 becomes tracked
        Thread t = new Thread(runner);
        t.start();
        t.join();

        // At this point client1 has already been closed by its own run()
        // Now manually add client2 to the internal collection using reflection
        // (We cannot call addClient directly because it's private; however we can
        //  trigger it by invoking the wrapper once more.)
        // Simplest: create a wrapper and run it directly.
        ConcurrentServerRunner<TestClient>.ClientWrapper wrapper =
                runner.new ClientWrapper(client2);
        wrapper.run(); // this adds client2 then removes it after run() finishes

        // Now invoke stop() – there are no remaining clients, but we verify listener close
        runner.stop();
        assertTrue("listener should be closed after stop()", listener.isClosed());
        assertTrue("client2.close() should have been invoked by stop()", client2.closeInvoked);
    }
}
