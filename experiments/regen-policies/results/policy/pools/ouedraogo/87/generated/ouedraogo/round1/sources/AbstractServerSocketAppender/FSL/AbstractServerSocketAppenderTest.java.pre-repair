package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /***
     * A concrete implementation of the abstract class that allows us to inject
     * test‑specific behaviour for the abstract methods and for the objects that
     * would normally be created by the super‑class (ServerRunner, ServerSocketFactory,
     * PreSerializationTransformer, etc.).
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // flags used by the tests
        boolean postProcessCalled = false;
        boolean transformerCalled = false;
        String transformedValue = null;

        // objects supplied by the test
        PreSerializationTransformer<String> transformer;
        ServerRunner<RemoteReceiverClient> testRunner;
        ServerSocketFactory testFactory;
        Executor testExecutor;

        TestAppender(PreSerializationTransformer<String> transformer,
                     ServerRunner<RemoteReceiverClient> testRunner,
                     ServerSocketFactory testFactory,
                     Executor testExecutor) {
            this.transformer = transformer;
            this.testRunner = testRunner;
            this.testFactory = testFactory;
            this.testExecutor = testExecutor;
        }

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return transformer;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            // ignore the listener – the test supplies its own runner
            return testRunner;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return testFactory;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // we never reach this method in the tests because we replace the runner,
            // but we must return a non‑null value to satisfy the contract.
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() {
                    return null;
                }

                @Override
                public void close() {
                }
            };
        }
    }

    /***
     * Minimal implementation of ServerRunner that records the interactions
     * performed by the appender.
     */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        final Executor executor;
        volatile boolean stopped = false;
        volatile boolean runExecuted = false;
        volatile ClientVisitor<RemoteReceiverClient> lastVisitor = null;
        final TestClient testClient = new TestClient();

        TestServerRunner(Executor executor) {
            this.executor = executor;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void start() {
            // not used – the appender calls executor.execute(this)
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
        }

        @Override
        public boolean isRunning() {
            return runExecuted;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            // store the visitor so the test can verify it later
            this.lastVisitor = visitor;
            // immediately invoke the visitor with a test client
            visitor.visit(testClient);
        }

        @Override
        public void run() {
            runExecuted = true;
        }
    }

    /***
     * Minimal RemoteReceiverClient implementation that records the Serializable
     * offered to it.
     */
    private static class TestClient implements RemoteReceiverClient {

        volatile Serializable offered = null;

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
        }

        @Override
        public boolean offer(Serializable event) {
            this.offered = event;
            return true;
        }

        @Override
        public void setContext(Context context) {
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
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
    }

    /***
     * ServerSocketFactory that creates a real ServerSocket bound to an
     * arbitrary free port. This keeps the code path inside {@code start()}
     * realistic without requiring any network interaction.
     */
    private static class RealServerSocketFactory extends ServerSocketFactory {
        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            return new ServerSocket(port);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            return new ServerSocket(port, backlog);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            return new ServerSocket(port, backlog, ifAddress);
        }
    }

    private Executor executor;
    private TestServerRunner runner;
    private TestAppender appender;

    @Before
    public void setUp() {
        executor = Executors.newSingleThreadExecutor();
        runner = new TestServerRunner(executor);
    }

    @After
    public void tearDown() throws Exception {
        if (executor instanceof java.util.concurrent.ExecutorService) {
            ((java.util.concurrent.ExecutorService) executor).shutdownNow();
            ((java.util.concurrent.ExecutorService) executor).awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    public void testStartCreatesRunnerAndExecutes() throws Exception {
        // transformer that simply returns the string itself
        PreSerializationTransformer<String> transformer = event -> event;

        appender = new TestAppender(transformer, runner, new RealServerSocketFactory(), executor);
        appender.start();

        // after a successful start the appender must be marked as started
        assertTrue(appender.isStarted());

        // the runner should have been handed the context and then executed by the executor
        // we give it a little time to let the executor run the runner
        Thread.sleep(100);
        assertTrue(runner.runExecuted);
    }

    @Test
    public void testStartHandlesExceptionFromFactory() throws Exception {
        // Factory that always throws
        ServerSocketFactory failingFactory = new ServerSocketFactory() {
            @Override
            public ServerSocket createServerSocket(int port) throws IOException {
                throw new IOException("simulated failure");
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                throw new IOException("simulated failure");
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                throw new IOException("simulated failure");
            }
        };

        PreSerializationTransformer<String> transformer = event -> event;
        appender = new TestAppender(transformer, runner, failingFactory, executor);
        appender.start();

        // start must have failed – the appender stays not‑started
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStopCallsRunnerStop() throws Exception {
        PreSerializationTransformer<String> transformer = event -> event;
        appender = new TestAppender(transformer, runner, new RealServerSocketFactory(), executor);
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();

        assertFalse(appender.isStarted());
        assertTrue(runner.stopped);
    }

    @Test
    public void testStopHandlesIOExceptionFromRunner() throws Exception {
        // Runner that throws on stop()
        ServerRunner<RemoteReceiverClient> badRunner = new ServerRunner<RemoteReceiverClient>() {
            @Override
            public void setContext(Context context) {
            }

            @Override
            public Context getContext() {
                return null;
            }

            @Override
            public void stop() throws IOException {
                throw new IOException("simulated stop failure");
            }

            @Override
            public boolean isRunning() {
                return false;
            }

            @Override
            public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            }

            @Override
            public void run() {
            }
        };

        PreSerializationTransformer<String> transformer = event -> event;
        appender = new TestAppender(transformer, badRunner, new RealServerSocketFactory(), executor);
        appender.start();
        assertTrue(appender.isStarted());

        // stop should swallow the IOException and leave the appender stopped
        appender.stop();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testAppendNullEventIsIgnored() throws Exception {
        PreSerializationTransformer<String> transformer = event -> {
            fail("Transformer must not be called for null events");
            return null;
        };
        appender = new TestAppender(transformer, runner, new RealServerSocketFactory(), executor);
        appender.start();

        // use the public doAppend method (which delegates to the protected append)
        appender.doAppend(null);

        // postProcessEvent must not have been called and the runner must not have received a visitor
        assertFalse(appender.postProcessCalled);
        assertNull(runner.lastVisitor);
    }

    @Test
    public void testAppendProcessesEventAndDeliversToClient() throws Exception {
        final String originalEvent = "test-event";

        // transformer that records the call and returns a Serializable copy
        PreSerializationTransformer<String> transformer = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                appender.transformerCalled = true;
                appender.transformedValue = event;
                return event; // String implements Serializable
            }
        };

        appender = new TestAppender(transformer, runner, new RealServerSocketFactory(), executor);
        appender.start();

        // Append the event
        appender.doAppend(originalEvent);

        // Verify that post processing and transformation were executed
        assertTrue(appender.postProcessCalled);
        assertTrue(appender.transformerCalled);
        assertEquals(originalEvent, appender.transformedValue);

        // Verify that the runner received a visitor and that the visitor visited the test client
        assertNotNull(runner.lastVisitor);
        // The visitor should have offered the transformed event to the client
        assertEquals(originalEvent, runner.testClient.offered);
    }

    @Test
    public void testGetterAndSetterProperties() {
        PreSerializationTransformer<String> transformer = event -> event;
        appender = new TestAppender(transformer, runner, new RealServerSocketFactory(), executor);

        // default values
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, appender.getPort());
        assertEquals(AbstractServerSocketAppender.DEFAULT_BACKLOG, appender.getBacklog());
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, appender.getClientQueueSize());
        assertNull(appender.getAddress());

        // set new values
        appender.setPort(12345);
        appender.setBacklog(10);
        appender.setClientQueueSize(200);
        appender.setAddress("127.0.0.1");

        assertEquals(12345, appender.getPort());
        assertEquals(10, appender.getBacklog());
        assertEquals(200, appender.getClientQueueSize());
        assertEquals("127.0.0.1", appender.getAddress());
    }
}
