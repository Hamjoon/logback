package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ConcurrentServerRunnerTest {

    /** Simple client that records run/close calls and can be made to block. */
    private static class TestClient implements Client {
        volatile boolean runCalled = false;
        volatile boolean closeCalled = false;
        private final CountDownLatch blockLatch; // null => no blocking

        TestClient() {
            this(null);
        }

        TestClient(CountDownLatch blockLatch) {
            this.blockLatch = blockLatch;
        }

        @Override
        public void run() {
            runCalled = true;
            if (blockLatch != null) {
                try {
                    // wait until the latch is counted down or the thread is interrupted
                    blockLatch.await();
                } catch (InterruptedException ignored) {
                    // ignore – the test will interrupt the thread
                }
            }
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "TestClient@" + Integer.toHexString(hashCode());
        }
    }

    /** Listener that returns a pre‑programmed sequence of clients. */
    private static class TestListener implements ServerListener<TestClient> {
        private final Queue<TestClient> queue = new ArrayDeque<>();
        volatile boolean closeCalled = false;

        /** Enqueue a client that will be returned by the next acceptClient() call. */
        void enqueue(TestClient client) {
            queue.add(client);
        }

        @Override
        public TestClient acceptClient() throws IOException, InterruptedException {
            TestClient client = queue.poll();
            if (client != null) {
                return client;
            }
            // No more clients – block until the thread is interrupted
            while (true) {
                Thread.sleep(10);
            }
        }

        @Override
        public void close() {
            closeCalled = true;
        }

        @Override
        public String toString() {
            return "TestListener";
        }
    }

    /** Executor that runs tasks synchronously in the calling thread. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /** Executor that always rejects the submitted task. */
    private static class RejectingExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            throw new RejectedExecutionException("reject");
        }
    }

    /** Concrete subclass of ConcurrentServerRunner used for testing. */
    private static class ConcreteRunner extends ConcurrentServerRunner<TestClient> {
        private final boolean configureResult;

        ConcreteRunner(ServerListener<TestClient> listener,
                       Executor executor,
                       boolean configureResult) {
            super(listener, executor);
            this.configureResult = configureResult;
        }

        @Override
        protected boolean configureClient(TestClient client) {
            return configureResult;
        }
    }

    /** Utility to read the private `clients` collection via reflection. */
    @SuppressWarnings("unchecked")
    private static int getClientCount(ConcurrentServerRunner<?> runner) throws Exception {
        java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
        f.setAccessible(true);
        java.util.Collection<?> coll = (java.util.Collection<?>) f.get(runner);
        return coll.size();
    }

    /** Utility to read the private `running` flag via reflection (for extra safety). */
    private static boolean getRunningFlag(ConcurrentServerRunner<?> runner) throws Exception {
        java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("running");
        f.setAccessible(true);
        return f.getBoolean(runner);
    }

    /** --------------------------------------------------------------------- */
    /** 1. Verify that `run()` sets the running flag and clears it on exit.   */
    /** --------------------------------------------------------------------- */
    @Test
    public void testRunSetsRunningFlagAndStopsOnInterrupt() throws Exception {
        TestListener listener = new TestListener();
        // client that blocks so the loop stays alive until we interrupt the thread
        CountDownLatch blockLatch = new CountDownLatch(1);
        TestClient client = new TestClient(blockLatch);
        listener.enqueue(client);

        ConcreteRunner runner = new ConcreteRunner(listener, new DirectExecutor(), true);
        Thread t = new Thread(runner);
        t.start();

        // give the runner a little time to start and enter the loop
        Thread.sleep(50);
        assertTrue("Runner should be marked as running", runner.isRunning());
        assertTrue("Internal running flag should be true", getRunningFlag(runner));

        // interrupt the thread – the loop should break and the runner should stop
        t.interrupt();
        t.join(1000);

        assertFalse("Runner should have cleared the running flag", runner.isRunning());
        assertFalse("Internal running flag should be false", getRunningFlag(runner));
        assertTrue("Listener must have been closed", listener.closeCalled);
        // client was blocked, therefore close() should have been invoked during shutdown
        assertTrue("Client must have been closed on shutdown", client.closeCalled);
    }

    /** --------------------------------------------------------------------- */
    /** 2. When `configureClient` returns false the client is closed and an   */
    /**    error is logged.                                                    */
    /** --------------------------------------------------------------------- */
    @Test
    public void testConfigureClientRejectsClient() throws Exception {
        TestListener listener = new TestListener();
        TestClient client = new TestClient(); // non‑blocking
        listener.enqueue(client);

        // configureClient will return false
        ConcreteRunner runner = new ConcreteRunner(listener, new DirectExecutor(), false);
        Thread t = new Thread(runner);
        t.start();

        // give it a moment to process the single client
        Thread.sleep(50);
        t.interrupt(); // stop the loop
        t.join(1000);

        assertTrue("Client should have been closed because configureClient returned false",
                client.closeCalled);
        // No client should remain in the internal collection
        assertEquals(0, getClientCount(runner));
    }

    /** --------------------------------------------------------------------- */
    /** 3. When the executor rejects the task the client is closed.          */
    /** --------------------------------------------------------------------- */
    @Test
    public void testExecutorRejectsClient() throws Exception {
        TestListener listener = new TestListener();
        TestClient client = new TestClient(); // non‑blocking
        listener.enqueue(client);

        ConcreteRunner runner = new ConcreteRunner(listener, new RejectingExecutor(), true);
        Thread t = new Thread(runner);
        t.start();

        // give it a moment to attempt execution
        Thread.sleep(50);
        t.interrupt();
        t.join(1000);

        assertTrue("Client must have been closed because executor rejected it",
                client.closeCalled);
        assertEquals(0, getClientCount(runner));
    }

    /** --------------------------------------------------------------------- */
    /** 4. `stop()` closes the listener and all tracked clients.            */
    /** --------------------------------------------------------------------- */
    @Test
    public void testStopClosesListenerAndClients() throws Exception {
        TestListener listener = new TestListener();

        // two clients that will be added to the tracking collection
        TestClient client1 = new TestClient();
        TestClient client2 = new TestClient();
        listener.enqueue(client1);
        listener.enqueue(client2);

        // runner that accepts clients and runs them directly (so they are added/removed)
        ConcreteRunner runner = new ConcreteRunner(listener, new DirectExecutor(), true);
        Thread t = new Thread(runner);
        t.start();

        // allow both clients to be accepted and executed
        Thread.sleep(100);

        // at this point both clients have run and should have been removed,
        // but we force them into the collection again to test stop().
        // Use reflection to insert them.
        java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
        f.setAccessible(true);
        java.util.Collection<TestClient> coll = (java.util.Collection<TestClient>) f.get(runner);
        coll.add(client1);
        coll.add(client2);

        // now invoke stop()
        runner.stop();

        assertTrue("Listener must be closed after stop()", listener.closeCalled);
        assertTrue("Client1 must be closed by stop()", client1.closeCalled);
        assertTrue("Client2 must be closed by stop()", client2.closeCalled);
        assertEquals("All clients must be removed after stop()", 0, coll.size());
    }

    /** --------------------------------------------------------------------- */
    /** 5. `accept()` tolerates a visitor that throws a RuntimeException.   */
    /** --------------------------------------------------------------------- */
    @Test
    public void testAcceptVisitorExceptionIsHandled() throws Exception {
        TestListener listener = new TestListener();
        ConcreteRunner runner = new ConcreteRunner(listener, new DirectExecutor(), true);

        // add a dummy client to the internal collection via reflection
        TestClient client = new TestClient();
        java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
        f.setAccessible(true);
        java.util.Collection<TestClient> coll = (java.util.Collection<TestClient>) f.get(runner);
        coll.add(client);
        assertEquals(1, coll.size());

        // Visitor that throws a RuntimeException for any client
        ClientVisitor<TestClient> badVisitor = new ClientVisitor<TestClient>() {
            @Override
            public void visit(TestClient c) {
                throw new RuntimeException("boom");
            }
        };

        // Should not propagate the exception
        runner.accept(badVisitor);

        // Collection must still contain the original client (visitor failure does not remove it)
        assertEquals(1, coll.size());
    }

    /** --------------------------------------------------------------------- */
    /** 6. Verify that `ClientWrapper` adds and removes the client correctly. */
    /** --------------------------------------------------------------------- */
    @Test
    public void testClientWrapperAddsAndRemovesClient() throws Exception {
        TestListener listener = new TestListener();
        CountDownLatch clientLatch = new CountDownLatch(1);
        TestClient client = new TestClient(clientLatch);
        listener.enqueue(client);

        ConcreteRunner runner = new ConcreteRunner(listener, new DirectExecutor(), true);
        Thread t = new Thread(runner);
        t.start();

        // give the runner time to accept the client and enter the wrapper run()
        Thread.sleep(50);
        // at this point the client should have been added to the collection
        assertEquals(1, getClientCount(runner));

        // release the client so it can finish
        clientLatch.countDown();

        // wait for the runner to finish processing
        Thread.sleep(50);
        assertEquals(0, getClientCount(runner));

        // clean shutdown
        t.interrupt();
        t.join(1000);
    }
}
