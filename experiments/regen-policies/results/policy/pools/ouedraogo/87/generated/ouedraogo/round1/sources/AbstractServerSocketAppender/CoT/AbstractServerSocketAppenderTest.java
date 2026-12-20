package ch.qos.logback.core.net.server;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Collections;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AbstractServerSocketAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Context} implementation that only supplies an
     *  {@link ExecutorService}. All other methods are no‑ops. */
    private static class SimpleContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public void removeObject(String key) {}
        @Override public java.util.Map<String, Object> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyList() { return Collections.emptyMap(); }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void register(Object obj) {}
        @Override public void deregister(Object obj) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addListener(ch.qos.logback.core.spi.ContextAware listener) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addError(String msg, Object... args) {}
        @Override public void addInfo(String msg, Throwable ex, Object... args) {}
        @Override public void addWarn(String msg, Throwable ex, Object... args) {}
        @Override public void addError(String msg, Throwable ex, Object... args) {}
        @Override public ExecutorService getExecutorService() { return executor; }
    }

    /** A {@link ServerSocketFactory} that can be configured to either return a
     *  real {@link ServerSocket} or to throw an exception. */
    private static class ConfigurableServerSocketFactory extends ServerSocketFactory {

        private final boolean fail;
        private final int port;
        private final int backlog;
        private final InetAddress bindAddress;

        ConfigurableServerSocketFactory(boolean fail) {
            this(fail, 0, 0, null);
        }

        ConfigurableServerSocketFactory(boolean fail, int port, int backlog, InetAddress bindAddress) {
            this.fail = fail;
            this.port = port;
            this.backlog = backlog;
            this.bindAddress = bindAddress;
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            if (fail) throw new IOException("forced failure");
            return new ServerSocket(port);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            if (fail) throw new IOException("forced failure");
            return new ServerSocket(port, backlog);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            if (fail) throw new IOException("forced failure");
            return new ServerSocket(port, backlog, ifAddress);
        }
    }

    /** Minimal {@link RemoteReceiverClient} that records the last offered event. */
    private static class DummyClient implements RemoteReceiverClient {

        Serializable offeredEvent;

        @Override public void setQueue(BlockingQueue<Serializable> queue) {}
        @Override public boolean offer(Serializable event) {
            this.offeredEvent = event;
            return true;
        }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    /** Simple {@link ServerRunner} implementation that stores the last
     *  {@link ClientVisitor} it receives. */
    private static class DummyRunner implements ServerRunner<RemoteReceiverClient> {

        volatile boolean stopped = false;
        ClientVisitor<RemoteReceiverClient> lastVisitor;
        DummyClient dummyClient = new DummyClient();

        @Override public void run() {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public boolean isRunning() { return !stopped; }
        @Override public void stop() { stopped = true; }
        @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            this.lastVisitor = visitor;
            // immediately visit the dummy client
            visitor.visit(dummyClient);
        }
    }

    /** Concrete subclass of the abstract class under test. It supplies
     *  deterministic implementations of the abstract methods and allows
     *  injection of a custom {@link ServerSocketFactory} and {@link ServerRunner}. */
    private static class ConcreteAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override public Serializable transform(String event) {
                return event; // identity transformation
            }
        };

        private boolean postProcessed = false;
        private ServerSocketFactory customFactory;
        private ServerRunner<RemoteReceiverClient> customRunner;

        void setCustomFactory(ServerSocketFactory factory) {
            this.customFactory = factory;
        }

        void setCustomRunner(ServerRunner<RemoteReceiverClient> runner) {
            this.customRunner = runner;
        }

        ServerRunner<RemoteReceiverClient> getRunner() {
            return this.runner;
        }

        @Override protected void postProcessEvent(String event) {
            postProcessed = true;
        }

        @Override protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return (customFactory != null) ? customFactory : super.getServerSocketFactory();
        }

        @Override protected ServerRunner<RemoteReceiverClient> createServerRunner(
                ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return (customRunner != null) ? customRunner
                    : super.createServerRunner(listener, executor);
        }

        boolean isPostProcessed() {
            return postProcessed;
        }
    }

    private ConcreteAppender appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new ConcreteAppender();
        context = new SimpleContext();
        appender.setContext(context);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
        context.getExecutorService().shutdownNow();
    }

    /* --------------------------------------------------------------------- */
    /* Tests for simple getters / setters                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testBacklogGetterSetter() {
        appender.setBacklog(200);
        assertEquals(200, appender.getBacklog());
    }

    @Test
    public void testAddressGetterSetter() {
        appender.setAddress("127.0.0.1");
        assertEquals("127.0.0.1", appender.getAddress());
    }

    @Test
    public void testClientQueueSizeGetterSetter() {
        appender.setClientQueueSize(500);
        assertEquals(500, appender.getClientQueueSize());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for InetAddress handling                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressValidHost() throws Exception {
        appender.setAddress("localhost");
        InetAddress ia = appender.getInetAddress();
        assertNotNull(ia);
        // The address may be either loopback or a real interface; the only guarantee is non‑null.
    }

    @Test(expected = java.net.UnknownHostException.class)
    public void testGetInetAddressInvalidHostThrows() throws Exception {
        appender.setAddress("nonexistent.host.invalid");
        appender.getInetAddress(); // should throw UnknownHostException
    }

    /* --------------------------------------------------------------------- */
    /* Tests for start / stop lifecycle                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartCreatesRunnerAndMarksStarted() throws Exception {
        // Use a factory that creates a real ServerSocket bound to an ephemeral port.
        appender.setCustomFactory(new ConfigurableServerSocketFactory(false));
        DummyRunner dummyRunner = new DummyRunner();
        appender.setCustomRunner(dummyRunner);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Runner should have been created", appender.getRunner());
        assertSame("Runner should be the dummy runner we injected", dummyRunner, appender.getRunner());
    }

    @Test
    public void testStartWhenFactoryFailsDoesNotThrow() throws Exception {
        // Force the factory to throw an IOException.
        appender.setCustomFactory(new ConfigurableServerSocketFactory(true));

        appender.start();

        // The start method catches the exception and does not mark the appender as started.
        assertFalse("Appender must not be started after factory failure", appender.isStarted());
        assertNull("Runner must remain null after failure", appender.getRunner());
    }

    @Test
    public void testStopInvokesRunnerStopAndClearsStartedFlag() throws Exception {
        appender.setCustomFactory(new ConfigurableServerSocketFactory(false));
        DummyRunner dummyRunner = new DummyRunner();
        appender.setCustomRunner(dummyRunner);
        appender.start();

        assertTrue(appender.isStarted());
        assertFalse(dummyRunner.stopped);

        appender.stop();

        assertFalse("Appender must be stopped", appender.isStarted());
        assertTrue("Runner's stop method must have been called", dummyRunner.stopped);
    }

    @Test
    public void testStopHandlesIOExceptionFromRunner() throws Exception {
        appender.setCustomFactory(new ConfigurableServerSocketFactory(false));

        // Runner that throws IOException on stop()
        ServerRunner<RemoteReceiverClient> badRunner = new ServerRunner<RemoteReceiverClient>() {
            @Override public void run() {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public boolean isRunning() { return true; }
            @Override public void stop() throws IOException { throw new IOException("forced"); }
            @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {}
        };
        appender.setCustomRunner(badRunner);
        appender.start();

        // The stop call must not propagate the IOException
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for append method                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendIgnoresNullEvent() throws Exception {
        appender.setCustomFactory(new ConfigurableServerSocketFactory(false));
        DummyRunner dummyRunner = new DummyRunner();
        appender.setCustomRunner(dummyRunner);
        appender.start();

        appender.append(null);

        assertFalse("postProcessEvent must not be called for null", appender.isPostProcessed());
        assertNull("Runner must not receive a visitor for null event", dummyRunner.lastVisitor);
    }

    @Test
    public void testAppendProcessesEventAndOffersToClient() throws Exception {
        appender.setCustomFactory(new ConfigurableServerSocketFactory(false));
        DummyRunner dummyRunner = new DummyRunner();
        appender.setCustomRunner(dummyRunner);
        appender.start();

        String testMessage = "test-event";
        appender.append(testMessage);

        // postProcessEvent should have been called
        assertTrue("postProcessEvent must be invoked", appender.isPostProcessed());

        // a visitor must have been passed to the runner
        assertNotNull("Runner must have received a visitor", dummyRunner.lastVisitor);

        // the dummy client should have received the transformed (identical) event
        assertEquals("Client must have been offered the original event",
                testMessage, dummyRunner.dummyClient.offeredEvent);
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case tests for setters (negative values)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetNegativePortIsAccepted() {
        appender.setPort(-1);
        assertEquals(-1, appender.getPort());
    }

    @Test
    public void testSetNegativeBacklogIsAccepted() {
        appender.setBacklog(-10);
        assertEquals(-10, appender.getBacklog());
    }

    @Test
    public void testSetZeroClientQueueSizeIsAccepted() {
        appender.setClientQueueSize(0);
        assertEquals(0, appender.getClientQueueSize());
    }
}
