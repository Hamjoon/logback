package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverServerRunner}.
 *
 * The tests cover:
 *   1. Public constructor behaviour (field initialisation).
 *   2. The protected {@code configureClient} method (normal flow, edge cases and
 *      exception handling).
 *   3. Inherited public API – {@code isRunning()} and the protected
 *      {@code setRunning(boolean)} method.
 *
 * No external mocking frameworks are used for Logback classes – simple concrete
 * test doubles are supplied for the required interfaces.
 */
public class RemoteReceiverServerRunnerTest {

    /* --------------------------------------------------------------------- */
    /*  Test doubles for the Logback interfaces                               */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link ServerListener} implementation that always returns a
     *  pre‑created client (or throws when instructed). */
    private static class DummyServerListener implements ServerListener<RemoteReceiverClient> {
        private final RemoteReceiverClient clientToReturn;
        private final IOException ioException;
        private final InterruptedException interruptedException;

        DummyServerListener(RemoteReceiverClient client) {
            this(client, null, null);
        }

        DummyServerListener(RemoteReceiverClient client,
                            IOException ioException,
                            InterruptedException interruptedException) {
            this.clientToReturn = client;
            this.ioException = ioException;
            this.interruptedException = interruptedException;
        }

        @Override
        public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
            if (ioException != null) throw ioException;
            if (interruptedException != null) throw interruptedException;
            return clientToReturn;
        }

        @Override
        public void close() {
            // no‑op for the test
        }
    }

    /** Minimal {@link RemoteReceiverClient} implementation that records the
     *  values set via the {@code setContext} and {@code setQueue} methods. */
    private static class DummyRemoteReceiverClient implements RemoteReceiverClient {
        private Context context;
        private ArrayBlockingQueue<Serializable> queue;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // we know the runner always supplies an ArrayBlockingQueue
            @SuppressWarnings("unchecked")
            ArrayBlockingQueue<Serializable> abq = (ArrayBlockingQueue<Serializable>) queue;
            this.queue = abq;
        }

        /** Helper for the tests – expose the internal queue. */
        ArrayBlockingQueue<Serializable> getQueue() {
            return this.queue;
        }

        @Override
        public boolean offer(Serializable event) {
            if (queue == null) {
                return false;
            }
            return queue.offer(event);
        }

        @Override
        public void run() {
            // no‑op – not needed for the current tests
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /** Simple {@link Executor} that executes the runnable synchronously. */
    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods to access private/protected members via reflection      */
    /* --------------------------------------------------------------------- */

    /** Returns the value of the private final field {@code clientQueueSize}. */
    private static int getClientQueueSize(RemoteReceiverServerRunner runner) throws Exception {
        Field f = RemoteReceiverServerRunner.class.getDeclaredField("clientQueueSize");
        f.setAccessible(true);
        return f.getInt(runner);
    }

    /** Invokes the protected {@code configureClient} method. */
    private static boolean invokeConfigureClient(RemoteReceiverServerRunner runner,
                                                  RemoteReceiverClient client) throws Exception {
        Method m = RemoteReceiverServerRunner.class.getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(runner, client);
    }

    /** Subclass exposing the protected {@code setRunning} method for testing. */
    private static class TestableRemoteReceiverServerRunner extends RemoteReceiverServerRunner {
        TestableRemoteReceiverServerRunner(ServerListener<RemoteReceiverClient> listener,
                                           Executor executor,
                                           int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        /** Public wrapper to the protected method. */
        void setRunningPublic(boolean running) {
            super.setRunning(running);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                         */
    /* --------------------------------------------------------------------- */

    private Executor directExecutor;

    @Before
    public void setUp() {
        directExecutor = new DirectExecutor();
    }

    /* --------------------------------------------------------------------- */
    /*  1. Constructor tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_initialisesClientQueueSize() throws Exception {
        int expectedSize = 42;
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          expectedSize);
        int actualSize = getClientQueueSize(runner);
        assertEquals("clientQueueSize should be stored from constructor argument",
                     expectedSize, actualSize);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullListener_throwsNPE() {
        // The super‑class checks for a non‑null listener; we expect an NPE.
        new RemoteReceiverServerRunner(null, directExecutor, 10);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullExecutor_throwsNPE() {
        DummyServerListener listener = new DummyServerListener(null);
        new RemoteReceiverServerRunner(listener, null, 10);
    }

    /* --------------------------------------------------------------------- */
    /*  2. configureClient tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void configureClient_setsContextAndQueue_successful() throws Exception {
        int queueSize = 5;
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          queueSize);
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();

        // invoke the protected method via reflection
        boolean result = invokeConfigureClient(runner, client);
        assertTrue("configureClient should return true", result);

        // context should be whatever the runner's context is (null by default)
        assertNull("Context should be null when runner has no context set", client.getContext());

        // verify that the queue is an ArrayBlockingQueue with the expected capacity
        ArrayBlockingQueue<Serializable> q = client.getQueue();
        assertNotNull("Queue must be set", q);
        assertEquals("Queue capacity must match the constructor argument",
                     queueSize, q.remainingCapacity() + q.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void configureClient_zeroQueueSize_throwsException() throws Exception {
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          0);
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        invokeConfigureClient(runner, client);
    }

    @Test(expected = IllegalArgumentException.class)
    public void configureClient_negativeQueueSize_throwsException() throws Exception {
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          -3);
        DummyRemoteReceiverClient client = new DummyRemoteReceiverClient();
        invokeConfigureClient(runner, client);
    }

    @Test(expected = NullPointerException.class)
    public void configureClient_nullClient_throwsException() throws Exception {
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          10);
        invokeConfigureClient(runner, null);
    }

    /* --------------------------------------------------------------------- */
    /*  3. Inherited public API tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void isRunning_defaultIsFalse() {
        DummyServerListener listener = new DummyServerListener(null);
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener,
                                                                          directExecutor,
                                                                          10);
        assertFalse("Newly created runner must not be running", runner.isRunning());
    }

    @Test
    public void setRunning_changesIsRunningState() {
        DummyServerListener listener = new DummyServerListener(null);
        TestableRemoteReceiverServerRunner runner = new TestableRemoteReceiverServerRunner(listener,
                                                                                           directExecutor,
                                                                                           10);
        // initially false
        assertFalse(runner.isRunning());

        // flip to true via the exposed method
        runner.setRunningPublic(true);
        assertTrue("setRunning(true) should make isRunning() return true", runner.isRunning());

        // flip back to false
        runner.setRunningPublic(false);
        assertFalse("setRunning(false) should make isRunning() return false", runner.isRunning());
    }

    /* --------------------------------------------------------------------- */
    /*  Note on stop/accept/run:                                              */
    /*  The behaviour of {@code stop()}, {@code accept(...)} and {@code run()}
    /*  depends on the internal implementation of {@link ConcurrentServerRunner}
    /*  which is outside the scope of this unit‑test suite.  They are therefore
    /*  not exercised here – the goal of this file is to achieve *full*
    /*  coverage of the code that belongs to {@code RemoteReceiverServerRunner}
    /*  itself.                                                               */
    /* --------------------------------------------------------------------- */
}
