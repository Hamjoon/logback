package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverServerRunner}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API extraction (constructor, {@code isRunning()}, {@code stop()}, {@code run()}, {@code accept()} )</li>
 *   <li>Behaviour of the protected {@code configureClient()} method (exposed via a test subclass)</li>
 *   <li>Edge‑cases such as zero or negative queue sizes</li>
 *   <li>Exception handling when the underlying {@link ServerListener} throws checked exceptions</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used for library classes – concrete test
 * implementations are provided for the required interfaces.</p>
 */
public class RemoteReceiverServerRunnerTest {

    /** Simple {@link ServerListener} that can be programmed to return a client or throw an exception. */
    private static class TestServerListener implements ServerListener<RemoteReceiverClient> {
        private RemoteReceiverClient clientToReturn;
        private IOException ioExceptionToThrow;
        private InterruptedException interruptedExceptionToThrow;
        private boolean closed = false;

        TestServerListener(RemoteReceiverClient client) {
            this.clientToReturn = client;
        }

        TestServerListener(IOException ioException) {
            this.ioExceptionToThrow = ioException;
        }

        TestServerListener(InterruptedException interruptedException) {
            this.interruptedExceptionToThrow = interruptedException;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (ioExceptionToThrow != null) {
                throw ioExceptionToThrow;
            }
            if (interruptedExceptionToThrow != null) {
                throw interruptedExceptionToThrow;
            }
            return clientToReturn;
        }

        @Override
        public void close() {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /** Concrete implementation of {@link RemoteReceiverClient} used for assertions. */
    private static class TestRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {
        private BlockingQueue<Serializable> queue;

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        public BlockingQueue<Serializable> getQueue() {
            return queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue != null && queue.offer(event);
        }

        @Override
        public void close() {
            // No resources to release in the test double.
        }

        @Override
        public void run() {
            // No background work needed for the tests.
        }
    }

    /** Test subclass that makes {@code configureClient} public for direct invocation. */
    private static class ExposedRemoteReceiverServerRunner extends RemoteReceiverServerRunner {
        ExposedRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                         Executor executor,
                                         int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        /** Delegates to the protected method in the super‑class. */
        public boolean publicConfigureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    private Executor executor;

    @Before
    public void setUp() {
        // A single‑thread executor is sufficient for the life‑time of the tests.
        executor = Executors.newSingleThreadExecutor();
    }

    @After
    public void tearDown() throws IOException {
        // Shut down the executor to avoid thread leaks.
        if (executor instanceof java.util.concurrent.ExecutorService) {
            ((java.util.concurrent.ExecutorService) executor).shutdownNow();
        }
    }

    /** -----------------------------------------------------------------------
     *  1. PUBLIC API LISTING (extracted from the source / super‑classes)
     *  -----------------------------------------------------------------------
     *
     *  Constructor:
     *      RemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
     *                                 Executor executor,
     *                                 int clientQueueSize)
     *
     *  Inherited public methods (from ConcurrentServerRunner / ServerRunner):
     *      boolean isRunning()
     *      void stop() throws IOException
     *      void accept(ClientVisitor<RemoteReceiverClient> visitor)
     *      void run()
     *
     *  No additional public methods are declared in RemoteReceiverServerRunner.
     */

    /** -----------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     *  -----------------------------------------------------------------------
     */

    @Test
    public void constructorCreatesRunnerWithoutException() {
        TestServerListener listener = new TestServerListener((RemoteReceiverClient) null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 10);
        assertNotNull("Runner should be instantiated", runner);
        // The runner is not running immediately after construction.
        assertFalse("Runner must not be running after construction", runner.isRunning());
    }

    @Test
    public void isRunningDefaultsToFalse() {
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                new TestServerListener((RemoteReceiverClient) null), executor, 5);
        assertFalse(runner.isRunning());
    }

    @Test
    public void stopClosesListenerWithoutThrowing() throws IOException {
        TestServerListener listener = new TestServerListener((RemoteReceiverClient) null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 5);
        // No client has been accepted yet – stop should simply close the listener.
        runner.stop();
        assertTrue("Listener must be closed after stop()", listener.isClosed());
    }

    /** -----------------------------------------------------------------------
     *  3. CONFIGURE CLIENT – BASIC CASE
     *  -----------------------------------------------------------------------
     */

    @Test
    public void configureClientSetsContextAndQueue_WithPositiveQueueSize() {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        ExposedRemoteReceiverServerRunner runner = new ExposedRemoteReceiverServerRunner(listener, executor, 7);

        // The runner inherits ContextAwareBase; its context is null by default.
        assertNull("Runner context should be null before configuration", runner.getContext());

        boolean result = runner.publicConfigureClient(client);
        assertTrue("configureClient must return true", result);

        // Verify that the client received the same (null) context.
        assertSame("Client context must be the same instance as runner's context",
                runner.getContext(), client.getContext());

        // Verify that a queue of the requested size was created.
        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull("Queue must be created", queue);
        assertTrue("Queue must be an ArrayBlockingQueue", queue instanceof ArrayBlockingQueue);
        assertEquals("Queue capacity must equal the clientQueueSize supplied to the runner",
                7, ((ArrayBlockingQueue<?>) queue).remainingCapacity()
                        + queue.size()); // remainingCapacity + size == capacity
    }

    /** -----------------------------------------------------------------------
     *  4. EDGE CASES FOR clientQueueSize
     *  -----------------------------------------------------------------------
     */

    @Test
    public void configureClientCreatesZeroCapacityQueueWhenSizeIsZero() {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        ExposedRemoteReceiverServerRunner runner = new ExposedRemoteReceiverServerRunner(
                new TestServerListener(client), executor, 0);

        boolean result = runner.publicConfigureClient(client);
        assertTrue(result);

        BlockingQueue<Serializable> queue = client.getQueue();
        assertNotNull(queue);
        assertEquals("Queue capacity must be zero", 0, ((ArrayBlockingQueue<?>) queue).remainingCapacity());

        // With a capacity of zero, any offer must fail.
        assertFalse("Offering an element to a zero‑capacity queue must return false",
                client.offer("event"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void configureClientThrowsWhenQueueSizeIsNegative() {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        ExposedRemoteReceiverServerRunner runner = new ExposedRemoteReceiverServerRunner(
                new TestServerListener(client), executor, -3);

        // The IllegalArgumentException is thrown by ArrayBlockingQueue constructor.
        runner.publicConfigureClient(client);
    }

    /** -----------------------------------------------------------------------
     *  5. ACCEPT METHOD – HANDLING OF LISTENER EXCEPTIONS
     *  -----------------------------------------------------------------------
     */

    @Test
    public void acceptPropagatesIOExceptionFromListener() {
        IOException ioEx = new IOException("simulated I/O failure");
        TestServerListener listener = new TestServerListener(ioEx);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 5);

        // Use a dummy visitor that never gets called – we only care about the exception.
        ClientVisitor<RemoteReceiverClient> dummyVisitor = new ClientVisitor<RemoteReceiverClient>() {
            @Override public void visit(RemoteReceiverClient client) {
                // No‑op
            }
        };

        try {
            runner.accept(dummyVisitor);
            fail("accept() should propagate IOException from the listener");
        } catch (IOException e) {
            assertSame(ioEx, e);
        }
    }

    @Test
    public void acceptPropagatesInterruptedExceptionFromListener() {
        InterruptedException interruptedEx = new InterruptedException("simulated interrupt");
        TestServerListener listener = new TestServerListener(interruptedEx);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 5);

        ClientVisitor<RemoteReceiverClient> dummyVisitor = client -> {
            // No‑op
        };

        try {
            runner.accept(dummyVisitor);
            fail("accept() should propagate InterruptedException from the listener");
        } catch (InterruptedException e) {
            assertSame(interruptedEx, e);
        } catch (IOException e) {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void acceptInvokesVisitorWhenClientIsReturned() throws IOException, InterruptedException {
        TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        TestServerListener listener = new TestServerListener(client);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 5);

        final boolean[] visited = {false};
        ClientVisitor<RemoteReceiverClient> visitor = new ClientVisitor<RemoteReceiverClient>() {
            @Override public void visit(RemoteReceiverClient c) {
                visited[0] = true;
                // Verify that the client received configuration before being visited.
                assertNotNull("Queue must be configured before visitor sees the client", c instanceof TestRemoteReceiverClient
                        ? ((TestRemoteReceiverClient) c).getQueue()
                        : null);
            }
        };

        runner.accept(visitor);
        assertTrue("Visitor must have been invoked for the accepted client", visited[0]);
    }

    /** -----------------------------------------------------------------------
     *  6. RUN METHOD – SIMPLE EXECUTION PATH
     *  -----------------------------------------------------------------------
     *
     *  The actual run‑loop of {@code ConcurrentServerRunner} is complex and interacts
     *  with sockets; testing it fully would require an integration test. Here we only
     *  verify that invoking {@code run()} does not throw and sets the running flag.
     * ----------------------------------------------------------------------- */
    @Test
    public void runSetsRunningFlagAndDoesNotThrow() {
        // The listener will immediately return null, causing the run‑loop to exit.
        TestServerListener listener = new TestServerListener((RemoteReceiverClient) null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, 5);

        // Run in the current thread – the implementation may start a background thread,
        // but this call must complete without exception.
        runner.run();

        // After run() completes, the runner should no longer be marked as running.
        assertFalse("Runner must not remain in running state after run() returns", runner.isRunning());
    }
}
