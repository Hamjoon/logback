package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /**
     * A very small stub implementation of {@link Context}. Only the methods that are
     * required by {@link AbstractServerSocketAppender} are implemented.
     */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public String getName() {
            return "test";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public Object putObject(String key, Object value) {
            return null;
        }

        @Override
        public void removeObject(String key) {
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public boolean hasProperty(String key) {
            return false;
        }

        @Override
        public void putProperty(String key, String value) {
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

        @Override
        public void setStatusManager(ch.qos.logback.core.status.StatusManager statusManager) {
        }

        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void register(Object obj) {
        }

        @Override
        public void deregister(Object obj) {
        }

        @Override
        public Object getObject(String key, Object defaultValue) {
            return null;
        }

        @Override
        public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {
        }

        @Override
        public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {
        }

        @Override
        public void addCopyListener(ch.qos.logback.core.spi.LifeCycle listener) {
        }

        @Override
        public void removeCopyListener(ch.qos.logback.core.spi.LifeCycle listener) {
        }

        @Override
        public void reset() {
        }

        @Override
        public void addInstanceListener(Object listener) {
        }

        @Override
        public void removeInstanceListener(Object listener) {
        }

        @Override
        public Object getObject(String key, Object defaultValue, boolean remove) {
            return null;
        }
    }

    /**
     * Simple stub for {@link RemoteReceiverClient}. It records the last offered
     * {@link Serializable} object.
     */
    private static class StubRemoteReceiverClient implements RemoteReceiverClient {
        private Serializable offered;
        private boolean offerCalled = false;

        @Override
        public void setQueue(BlockingQueue<Serializable> queue) {
            // no‑op for the test
        }

        @Override
        public boolean offer(Serializable event) {
            this.offered = event;
            this.offerCalled = true;
            return true;
        }

        public Serializable getOffered() {
            return offered;
        }

        public boolean isOfferCalled() {
            return offerCalled;
        }

        // ----- ContextAware implementation (no‑op) -----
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

    /**
     * Stub {@link ServerRunner}. It records whether {@link #stop()} and
     * {@link #accept(ClientVisitor)} have been invoked.
     */
    private static class StubServerRunner implements ServerRunner<RemoteReceiverClient> {
        private final Executor executor;
        private final StubRemoteReceiverClient client = new StubRemoteReceiverClient();
        private boolean stopped = false;
        private boolean running = false;
        private Context context;

        StubServerRunner(Executor executor) {
            this.executor = executor;
        }

        @Override
        public boolean isRunning() {
            return running;
        }

        @Override
        public void stop() throws IOException {
            stopped = true;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(client);
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void run() {
            running = true;
        }

        public boolean isStopped() {
            return stopped;
        }

        public StubRemoteReceiverClient getClient() {
            return client;
        }
    }

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} used for
     * testing. It overrides the factory methods so that we can inject our stub
     * {@link ServerRunner} and {@link ServerListener}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {
        private final StubServerRunner stubRunner;
        private boolean postProcessCalled = false;

        TestAppender(StubServerRunner stubRunner) {
            this.stubRunner = stubRunner;
        }

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true; // simply record that it was invoked
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // identity transformer – returns the string itself (which is Serializable)
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event;
                }
            };
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // The listener is never used directly by the tests; return a minimal stub.
            return new ServerListener<RemoteReceiverClient>() {
                @Override
                public RemoteReceiverClient acceptClient() throws IOException, InterruptedException {
                    return null;
                }

                @Override
                public void close() {
                }
            };
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                         Executor executor) {
            // ignore the listener – we return the pre‑created stub runner
            return stubRunner;
        }

        public boolean isPostProcessCalled() {
            return postProcessCalled;
        }
    }

    @Test
    public void testPortBacklogAddressGettersAndSetters() {
        TestAppender appender = new TestAppender(new StubServerRunner(Runnable::run));

        // defaults
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, appender.getPort());
        assertEquals(AbstractServerSocketAppender.DEFAULT_BACKLOG, appender.getBacklog());
        assertNull(appender.getAddress());
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, appender.getClientQueueSize());

        // set new values
        appender.setPort(12345);
        appender.setBacklog(200);
        appender.setAddress("127.0.0.1");
        appender.setClientQueueSize(500);

        assertEquals(12345, appender.getPort());
        assertEquals(200, appender.getBacklog());
        assertEquals("127.0.0.1", appender.getAddress());
        assertEquals(500, appender.getClientQueueSize());
    }

    @Test
    public void testInetAddressResolution() throws UnknownHostException {
        TestAppender appender = new TestAppender(new StubServerRunner(Runnable::run));

        // when address is null the method should return null
        assertNull(appender.getInetAddress());

        // set a valid address and verify resolution
        appender.setAddress("127.0.0.1");
        InetAddress inet = appender.getInetAddress();
        assertNotNull(inet);
        assertEquals("127.0.0.1", inet.getHostAddress());
    }

    @Test
    public void testStartInitialisesRunnerAndSetsStartedFlag() {
        StubServerRunner stubRunner = new StubServerRunner(Runnable::run);
        TestAppender appender = new TestAppender(stubRunner);
        SimpleContext context = new SimpleContext();
        appender.setContext(context);

        // the appender is not started yet
        assertFalse(appender.isStarted());

        // start it – this should create the runner, execute it and set the started flag
        appender.start();

        assertTrue(appender.isStarted());
        assertTrue(stubRunner.isRunning());
    }

    @Test
    public void testStopStopsRunnerAndClearsStartedFlag() {
        StubServerRunner stubRunner = new StubServerRunner(Runnable::run);
        TestAppender appender = new TestAppender(stubRunner);
        SimpleContext context = new SimpleContext();
        appender.setContext(context);
        appender.start();

        assertTrue(appender.isStarted());
        assertFalse(stubRunner.isStopped());

        appender.stop();

        assertFalse(appender.isStarted());
        assertTrue(stubRunner.isStopped());
    }

    @Test
    public void testAppendProcessesEventAndOffersToClient() {
        StubServerRunner stubRunner = new StubServerRunner(Runnable::run);
        TestAppender appender = new TestAppender(stubRunner);
        SimpleContext context = new SimpleContext();
        appender.setContext(context);
        appender.start();

        // sanity checks before the append
        assertFalse(appender.isPostProcessCalled());
        assertFalse(stubRunner.getClient().isOfferCalled());

        String testMessage = "hello‑world";
        appender.append(testMessage);

        // verify that postProcessEvent was invoked
        assertTrue(appender.isPostProcessCalled());

        // verify that the client received the transformed (identical) event
        assertTrue(stubRunner.getClient().isOfferCalled());
        assertEquals(testMessage, stubRunner.getClient().getOffered());
    }

    @Test
    public void testAppendIgnoresNullEvent() {
        StubServerRunner stubRunner = new StubServerRunner(Runnable::run);
        TestAppender appender = new TestAppender(stubRunner);
        SimpleContext context = new SimpleContext();
        appender.setContext(context);
        appender.start();

        appender.append(null);

        // postProcessEvent must not be called and client must not receive anything
        assertFalse(appender.isPostProcessCalled());
        assertFalse(stubRunner.getClient().isOfferCalled());
    }
}
