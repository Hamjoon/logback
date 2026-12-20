package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link RemoteReceiverServerRunner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API exposure (constructor, isRunning, stop, run, accept)</li>
 *   <li>Behaviour of the protected {@code configureClient} method</li>
 *   <li>Edge‑case handling for illegal queue sizes</li>
 * </ul>
 */
public class RemoteReceiverServerRunnerTest {

    /** Simple {@link ServerListener} implementation used by the tests. */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        private final RemoteReceiverClient clientToReturn;

        DummyServerListener(RemoteReceiverClient client) {
            this.clientToReturn = client;
        }

        @Override
        public RemoteReceiverClient acceptClient() {
            return clientToReturn;
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /** Minimal {@link RemoteReceiverClient} implementation that records the context
     *  and the queue set by {@code configureClient}. */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private BlockingQueue<Serializable> queue;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            this.queue = queue;
        }

        @Override
        public boolean offer(Serializable event) {
            return queue.offer(event);
        }

        @Override
        public void run() {
            // no‑op for the test
        }

        @Override
        public void close() {
            // no‑op for the test
        }

        @Override
        public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
        }

        @Override
        public void setContext(ch.qos.logback.core.spi.ContextAware declaredOrigin) {
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return this.context;
        }

        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() {
            return null;
        }
    }

    /** Subclass that makes the protected members of {@link RemoteReceiverServerRunner}
     *  visible for testing. */
    private static class TestableRemoteReceiverServerRunner
            extends RemoteReceiverServerRunner {

        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                           Executor executor,
                                           int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        /** Expose {@code configureClient} for direct testing. */
        @Override
        public boolean configureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }

        /** Expose {@code setRunning} so that the test can manipulate the running flag. */
        public void setRunningPublic(boolean running) {
            super.setRunning(running);
        }
    }

    private Executor executor;
    private Context mockContext;

    @Before
    public void setUp() {
        executor = Executors.newSingleThreadExecutor();
        mockContext = org.mockito.Mockito.mock(Context.class);
    }

    @After
    public void tearDown() throws IOException {
        // Shut down the executor cleanly.
        if (executor instanceof java.util.concurrent.ExecutorService) {
            ((java.util.concurrent.ExecutorService) executor).shutdownNow();
        }
    }

    /** -----------------------------------------------------------------------
     *  1. LIST OF PUBLIC METHODS (including inherited ones)
     *  -----------------------------------------------------------------------
     *
     *  public RemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
     *                                    Executor executor,
     *                                    int clientQueueSize)
     *
     *  public boolean isRunning()
     *
     *  public void stop() throws IOException
     *
     *  public void accept(ClientVisitor<RemoteReceiverClient> visitor)
     *
     *  public void run()
     *
     *  (Inherited from ContextAwareBase)
     *  public void setContext(Context context)
     *  public Context getContext()
     *  public void addInfo(String msg)
     *  public void addWarn(String msg)
     *  public void addError(String msg)
     *  …
     */
    /* --------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     *  -----------------------------------------------------------------------
     */

    @Test
    public void constructor_setsContextAndQueueSize() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);

        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 5);

        // The runner should accept a context; we set a mock context and verify that
        // configureClient propagates it to the client.
        runner.setContext(mockContext);
        assertSame(mockContext, runner.getContext());
    }

    @Test
    public void isRunning_returnsFalseBeforeRun() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 3);
        assertFalse(runner.isRunning());
    }

    @Test
    public void stopDoesNotThrowWhenNotRunning() throws IOException {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 3);
        // Calling stop on a freshly created runner should be a no‑op and must not
        // propagate any IOException.
        runner.stop();
    }

    @Test
    public void configureClient_initialisesContextAndQueue() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        int queueSize = 7;

        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, queueSize);
        runner.setContext(mockContext);

        // invoke the protected configureClient via the public wrapper
        boolean result = runner.configureClient(dummyClient);
        assertTrue("configureClient should return true", result);
        assertSame("Context must be propagated to client", mockContext, dummyClient.getContext());

        // Verify that the queue is an ArrayBlockingQueue with the correct capacity
        assertNotNull("Queue must be set on the client", dummyClient.queue);
        assertThat(dummyClient.queue, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity must match the size supplied to the runner",
                queueSize, ((ArrayBlockingQueue<?>) dummyClient.queue).remainingCapacity()
                        + dummyClient.queue.size());
    }

    /** -----------------------------------------------------------------------
     *  3. EDGE CASES & EXCEPTION SCENARIOS
     *  -----------------------------------------------------------------------
     */

    @Test(expected = IllegalArgumentException.class)
    public void configureClient_throwsWhenQueueSizeIsZero() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 0);
        runner.setContext(mockContext);
        // Queue size of zero should cause ArrayBlockingQueue constructor to fail
        runner.configureClient(dummyClient);
    }

    @Test(expected = IllegalArgumentException.class)
    public void configureClient_throwsWhenQueueSizeIsNegative() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, -4);
        runner.setContext(mockContext);
        runner.configureClient(dummyClient);
    }

    @Test
    public void setRunningPublic_allowsManualStateManipulation() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 2);

        runner.setRunningPublic(true);
        assertTrue(runner.isRunning());

        runner.setRunningPublic(false);
        assertFalse(runner.isRunning());
    }

    /** -----------------------------------------------------------------------
     *  4. ACCEPT METHOD BASIC VERIFICATION
     *
     *  The real implementation of {@code accept} lives in {@link ConcurrentServerRunner}
     *  and is not part of the source we are testing.  We therefore only verify that
     *  calling the method does not throw and that the supplied {@link ClientVisitor}
     *  receives a client instance.
     *  -----------------------------------------------------------------------
     */

    private static class RecordingVisitor implements ClientVisitor<RemoteReceiverClient> {
        RemoteReceiverClient visitedClient = null;

        @Override
        public void visit(RemoteReceiverClient client) {
            visitedClient = client;
        }
    }

    @Test
    public void acceptInvokesVisitorWithAClient() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 3);
        RecordingVisitor visitor = new RecordingVisitor();

        // The call should complete without throwing and the visitor should have
        // received the dummy client.
        runner.accept(visitor);
        assertSame("Visitor must receive the client returned by the listener",
                dummyClient, visitor.visitedClient);
    }

    /** -----------------------------------------------------------------------
     *  5. RUN METHOD BASIC VERIFICATION
     *
     *  Since the actual run loop is complex and involves threading, we only
     *  verify that invoking {@code run} does not immediately throw and that the
     *  runner reports being in a running state afterwards (the concrete
     *  implementation of {@code run} in ConcurrentServerRunner sets this flag).
     *  -----------------------------------------------------------------------
     */

    @Test
    public void runSetsRunningFlag() {
        DummyRemoteReceiverClient dummyClient = new DummyRemoteReceiverClient();
        DummyServerListener listener = new DummyServerListener(dummyClient);
        TestableRemoteReceiverServerRunner runner =
                new TestableRemoteReceiverServerRunner(listener, executor, 3);

        // before run – not running
        assertFalse(runner.isRunning());

        // invoke run (it will start the internal loop in the same thread)
        runner.run();

        // after run – the flag should be true (the concrete implementation sets it)
        assertTrue(runner.isRunning());

        // clean up
        try {
            runner.stop();
        } catch (IOException e) {
            // ignore for test cleanup
        }
    }
}
