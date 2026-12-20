package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /* --------------------------------------------------------------
     * Helper classes used only by the tests
     * -------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation that supplies an {@link ExecutorService}
     * which runs tasks synchronously (single‑thread executor).  All other
     * methods are no‑ops because the tests do not depend on them.
     */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public String getName() {
            return "test-context";
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
            executor.shutdownNow();
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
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
        public void setContext(Context context) {
        }

        @Override
        public Context getContext() {
            return this;
        }

        @Override
        public ch.qos.logback.core.spi.StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getDeclaredOrigin() {
            return null;
        }

        @Override
        public void setPackagingDataEnabled(boolean packagingDataEnabled) {
        }

        @Override
        public boolean isPackagingDataEnabled() {
            return false;
        }

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        @Override
        public void setMaximumCallerDataDepth(int depth) {
        }

        @Override
        public int getMaximumCallerDataDepth() {
            return 0;
        }

        @Override
        public void setFrameworkPackages(String frameworkPackages) {
        }

        @Override
        public String getFrameworkPackages() {
            return null;
        }

        @Override
        public void setNameResolver(ch.qos.logback.core.util.NameResolver nameResolver) {
        }

        @Override
        public ch.qos.logback.core.util.NameResolver getNameResolver() {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void addShutdownHook(Runnable runnable) {
        }

        @Override
        public void removeShutdownHook(Runnable runnable) {
        }

        @Override
        public Duration getProperty(String key, Duration defaultValue) {
            return defaultValue;
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public String getProperty(String key, String defaultValue) {
            return defaultValue;
        }

        @Override
        public void putProperty(String key, String value) {
        }

        @Override
        public void putProperty(String key, Object value) {
        }

        @Override
        public boolean isPackagingDataEnabled(String loggerName) {
            return false;
        }

        @Override
        public void setPackagingDataEnabled(String loggerName, boolean enabled) {
        }
    }

    /**
     * Very small concrete implementation of {@link RemoteReceiverClient}
     * used by the test {@link TestServerRunner}.  It simply stores the last
     * object offered to it in a list so that the test can make assertions.
     */
    private static class TestRemoteReceiverClient extends ContextAwareBase implements RemoteReceiverClient {

        private final List<Serializable> received = new ArrayList<>();

        @Override
        public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {
            // not needed for the test
        }

        @Override
        public boolean offer(Serializable event) {
            received.add(event);
            return true;
        }

        public List<Serializable> getReceived() {
            return received;
        }
    }

    /**
     * Minimal {@link ServerRunner} implementation.  It stores a single
     * {@link RemoteReceiverClient} instance and forwards the {@link ClientVisitor}
     * to it when {@link #accept(ClientVisitor)} is called.
     */
    private static class TestServerRunner implements ServerRunner<RemoteReceiverClient> {

        private final TestRemoteReceiverClient client = new TestRemoteReceiverClient();
        private volatile boolean stopped = false;
        private volatile boolean stopShouldThrow = false;
        private final Context context = new SimpleContext();

        @Override
        public void run() {
            // No background work needed for the tests.
        }

        @Override
        public boolean isRunning() {
            return !stopped;
        }

        @Override
        public void stop() throws IOException {
            if (stopShouldThrow) {
                throw new IOException("simulated runner stop failure");
            }
            stopped = true;
        }

        @Override
        public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(client);
        }

        @Override
        public void setContext(Context context) {
            // ignore – we already have a context
        }

        @Override
        public Context getContext() {
            return context;
        }

        public TestRemoteReceiverClient getClient() {
            return client;
        }

        public void setStopShouldThrow(boolean flag) {
            this.stopShouldThrow = flag;
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that works with
     * {@link String} events.  The transformer simply returns the original string
     * (which is {@link Serializable}).  {@link #postProcessEvent(String)} toggles
     * a flag so the test can verify that it has been invoked.
     */
    private static class TestStringAppender extends AbstractServerSocketAppender<String> {

        private boolean postProcessCalled = false;

        TestStringAppender() {
            setContext(new SimpleContext());
        }

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return event -> event; // identity transformer – String is Serializable
        }

        public boolean isPostProcessCalled() {
            return postProcessCalled;
        }
    }

    /* --------------------------------------------------------------
     * 1. Default values & simple getters/setters
     * -------------------------------------------------------------- */

    @Test
    public void testDefaultValues() {
        TestStringAppender appender = new TestStringAppender();

        assertEquals(AbstractSocketAppender.DEFAULT_PORT, appender.getPort());
        assertEquals(AbstractServerSocketAppender.DEFAULT_BACKLOG, appender.getBacklog());
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, appender.getClientQueueSize());

        assertNull(appender.getAddress());
    }

    @Test
    public void testSettersAndGetters() {
        TestStringAppender appender = new TestStringAppender();

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        appender.setBacklog(10);
        assertEquals(10, appender.getBacklog());

        appender.setClientQueueSize(200);
        assertEquals(200, appender.getClientQueueSize());

        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    /* --------------------------------------------------------------
     * 2. InetAddress handling
     * -------------------------------------------------------------- */

    @Test
    public void testGetInetAddressWhenAddressIsNull() throws UnknownHostException {
        TestStringAppender appender = new TestStringAppender();
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressWhenAddressIsSet() throws UnknownHostException {
        TestStringAppender appender = new TestStringAppender();
        appender.setAddress("127.0.0.1");
        InetAddress addr = appender.getInetAddress();
        assertNotNull(addr);
        assertEquals("127.0.0.1", addr.getHostAddress());
    }

    /* --------------------------------------------------------------
     * 3. Append behaviour (null event, normal event)
     * -------------------------------------------------------------- */

    @Test
    public void testAppendIgnoresNullEvent() throws Exception {
        TestStringAppender appender = new TestStringAppender();

        // inject a TestServerRunner that would fail the test if accept() is called
        TestServerRunner runner = new TestServerRunner() {
            @Override
            public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
                fail("accept should not be called for null events");
            }
        };
        injectRunner(appender, runner);

        // directly invoke the protected append method via reflection
        java.lang.reflect.Method m = AbstractServerSocketAppender.class.getDeclaredMethod("append", Object.class);
        m.setAccessible(true);
        m.invoke(appender, (Object) null);

        // nothing should have happened – just ensure no exception
    }

    @Test
    public void testAppendTransformsEventAndOffersToClient() throws Exception {
        TestStringAppender appender = new TestStringAppender();

        TestServerRunner runner = new TestServerRunner();
        injectRunner(appender, runner);

        // invoke the protected append method
        java.lang.reflect.Method m = AbstractServerSocketAppender.class.getDeclaredMethod("append", Object.class);
        m.setAccessible(true);
        m.invoke(appender, "test-message");

        // verify that postProcessEvent was called
        assertTrue(appender.isPostProcessCalled());

        // the client stored by the runner must have received the transformed event
        List<Serializable> received = runner.getClient().getReceived();
        assertEquals(1, received.size());
        assertEquals("test-message", received.get(0));
    }

    /* --------------------------------------------------------------
     * 4. start() error handling (factory throws)
     * -------------------------------------------------------------- */

    @Test
    public void testStartHandlesServerSocketFactoryException() throws Exception {
        // Subclass that forces a failure when creating the ServerSocketFactory
        AbstractServerSocketAppender<String> failingAppender = new AbstractServerSocketAppender<String>() {
            @Override
            protected void postProcessEvent(String event) {
                // no‑op
            }

            @Override
            protected PreSerializationTransformer<String> getPST() {
                return event -> event;
            }

            @Override
            protected ServerSocketFactory getServerSocketFactory() throws Exception {
                throw new IOException("simulated factory failure");
            }
        };
        failingAppender.setContext(new SimpleContext());

        // start should swallow the exception and not mark the appender as started
        failingAppender.start();
        assertFalse(failingAppender.isStarted());
        // No exception should escape – test passes if we reach this line
    }

    /* --------------------------------------------------------------
     * 5. stop() forwards to runner and handles IOException
     * -------------------------------------------------------------- */

    @Test
    public void testStopCallsRunnerStop() throws Exception {
        TestStringAppender appender = new TestStringAppender();

        TestServerRunner runner = new TestServerRunner();
        injectRunner(appender, runner);

        // Mark the appender as started so that stop() proceeds
        java.lang.reflect.Method startMethod = AbstractServerSocketAppender.class.getDeclaredMethod("start");
        startMethod.setAccessible(true);
        // we don't want the real start logic – instead we manually set the started flag
        java.lang.reflect.Field startedField = ch.qos.logback.core.AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // invoke stop()
        appender.stop();

        assertTrue(runner.isStopped());
    }

    @Test
    public void testStopHandlesIOExceptionFromRunner() throws Exception {
        TestStringAppender appender = new TestStringAppender();

        TestServerRunner runner = new TestServerRunner();
        runner.setStopShouldThrow(true);
        injectRunner(appender, runner);

        // Mark as started
        java.lang.reflect.Field startedField = ch.qos.logback.core.AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // stop should not propagate the IOException
        appender.stop();

        // runner should have attempted to stop (exception swallowed)
        assertFalse(runner.isStopped());
    }

    /* --------------------------------------------------------------
     * Helper to inject a custom ServerRunner into the private field
     * -------------------------------------------------------------- */

    private void injectRunner(AbstractServerSocketAppender<?> appender, ServerRunner<RemoteReceiverClient> runner)
            throws Exception {
        java.lang.reflect.Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, runner);
    }
}
