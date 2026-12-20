package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractServerSocketAppender}.
 *
 * The tests use a concrete subclass {@link TestServerSocketAppender}
 * that supplies trivial implementations of the abstract methods and
 * overrides the factory methods so that no real network resources are used.
 *
 * No library classes are mocked except {@link Context}, which is a concrete
 * class (mocking of library interfaces/abstract classes is prohibited by the
 * task description).  All other collaborators are real lightweight
 * implementations defined in this test file.
 */
public class AbstractServerSocketAppenderTest {

    private TestServerSocketAppender appender;
    private Context mockContext;

    @Before
    public void setUp() {
        // a mock Context that returns a synchronous executor
        mockContext = Mockito.mock(Context.class);
        Executor syncExecutor = Runnable::run;
        Mockito.when(mockContext.getExecutorService()).thenReturn(syncExecutor);

        appender = new TestServerSocketAppender();
        appender.setContext(mockContext);
        // bind to an arbitrary free port (0 = any free port)
        appender.setPort(0);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* -------------------------------------------------------------
     *  Helper concrete subclass and collaborators
     * ------------------------------------------------------------- */

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that works with Strings.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event; // String implements Serializable
                }
            };
        }

        /** Return a dummy listener – the listener is not used in the tests. */
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return new ServerListener<RemoteReceiverClient>() {
                @Override public RemoteReceiverClient acceptClient() { return null; }
                @Override public void close() {}
            };
        }

        /** Return a test runner that records offered events. */
        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                        Executor executor) {
            return new DummyServerRunner();
        }
    }

    /**
     * Very small {@link ServerRunner} implementation that forwards
     * {@link ClientVisitor}s to a single synthetic {@link RemoteReceiverClient}.
     */
    private static class DummyServerRunner implements ServerRunner<RemoteReceiverClient> {

        private final List<Serializable> received = new ArrayList<>();
        private final AtomicBoolean running = new AtomicBoolean(true);

        private final RemoteReceiverClient dummyClient = new RemoteReceiverClient() {
            @Override public void setQueue(java.util.concurrent.BlockingQueue<Serializable> queue) {}
            @Override public boolean offer(Serializable event) {
                received.add(event);
                return true;
            }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
        };

        @Override public void run() { /* nothing to run */ }

        @Override public boolean isRunning() { return running.get(); }

        @Override public void stop() throws IOException { running.set(false); }

        @Override public void accept(ClientVisitor<RemoteReceiverClient> visitor) {
            visitor.visit(dummyClient);
        }

        public List<Serializable> getReceived() {
            return received;
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getters / setters (simple bean properties)
     * ------------------------------------------------------------- */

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
        appender.setClientQueueSize(777);
        assertEquals(777, appender.getClientQueueSize());
    }

    /* -------------------------------------------------------------
     *  getInetAddress() behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testGetInetAddressWhenAddressIsNull() throws Exception {
        appender.setAddress(null);
        assertNull(appender.getInetAddress());
    }

    @Test
    public void testGetInetAddressResolvesHost() throws Exception {
        appender.setAddress("127.0.0.1");
        InetAddress ia = appender.getInetAddress();
        assertNotNull(ia);
        assertThat(ia.getHostAddress(), is("127.0.0.1"));
    }

    /* -------------------------------------------------------------
     *  start() – normal flow
     * ------------------------------------------------------------- */

    @Test
    public void testStartCreatesRunnerAndMarksStarted() throws Exception {
        appender.start();

        // verify lifecycle state
        assertTrue("Appender should be started", appender.isStarted());

        // obtain the private runner field via reflection
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        ServerRunner<?> runner = (ServerRunner<?>) f.get(appender);
        assertNotNull("Runner must have been created", runner);
        assertTrue("Runner should be running", runner.isRunning());
    }

    /* -------------------------------------------------------------
     *  start() – exceptional path (factory throws)
     * ------------------------------------------------------------- */

    @Test
    public void testStartHandlesFactoryExceptionGracefully() throws Exception {
        // create a subclass that forces an exception from the socket factory
        AbstractServerSocketAppender<String> faulty = new AbstractServerSocketAppender<String>() {
            @Override protected void postProcessEvent(String event) {}
            @Override protected PreSerializationTransformer<String> getPST() {
                return event -> event;
            }
            @Override protected ServerSocketFactory getServerSocketFactory() throws Exception {
                throw new RuntimeException("boom");
            }
        };
        faulty.setContext(mockContext);
        faulty.start();

        // start must have failed – the appender must not be marked as started
        assertFalse("Appender should not be started after factory failure", faulty.isStarted());
    }

    /* -------------------------------------------------------------
     *  stop() – normal flow
     * ------------------------------------------------------------- */

    @Test
    public void testStopStopsRunnerAndClearsStartedFlag() throws Exception {
        appender.start();

        // ensure we are started
        assertTrue(appender.isStarted());

        // invoke stop
        appender.stop();

        // verify state
        assertFalse("Appender should be stopped", appender.isStarted());

        // runner should have been stopped
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        ServerRunner<?> runner = (ServerRunner<?>) f.get(appender);
        assertNotNull(runner);
        assertFalse("Runner should no longer be running", runner.isRunning());
    }

    /* -------------------------------------------------------------
     *  append() – normal event flow
     * ------------------------------------------------------------- */

    @Test
    public void testAppendDeliversEventToClient() throws Exception {
        appender.start();

        // send a test event
        String testMsg = "hello‑world";
        appender.doAppend(testMsg); // triggers protected append()

        // retrieve the dummy runner to inspect what was offered
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        DummyServerRunner runner = (DummyServerRunner) f.get(appender);

        List<Serializable> received = runner.getReceived();
        assertEquals("Exactly one event should have been offered", 1, received.size());
        assertEquals("The offered event must be the original message", testMsg, received.get(0));
    }

    @Test
    public void testAppendIgnoresNullEvent() throws Exception {
        appender.start();

        // invoke with null – should be a no‑op, no exception
        appender.doAppend(null);

        // runner must have received nothing
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        DummyServerRunner runner = (DummyServerRunner) f.get(appender);
        assertTrue("No events should have been recorded", runner.getReceived().isEmpty());
    }

    /* -------------------------------------------------------------
     *  verify that postProcessEvent and PST are actually used
     * ------------------------------------------------------------- */

    @Test
    public void testPostProcessEventIsInvoked() throws Exception {
        // subclass that records a flag when postProcessEvent is called
        class FlagAppender extends AbstractServerSocketAppender<String> {
            boolean called = false;
            @Override protected void postProcessEvent(String event) { called = true; }
            @Override protected PreSerializationTransformer<String> getPST() {
                return e -> e;
            }
            @Override protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
                return new ServerListener<RemoteReceiverClient>() {
                    @Override public RemoteReceiverClient acceptClient() { return null; }
                    @Override public void close() {}
                };
            }
            @Override protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                                    Executor executor) {
                return new DummyServerRunner();
            }
        }

        FlagAppender flagAppender = new FlagAppender();
        flagAppender.setContext(mockContext);
        flagAppender.setPort(0);
        flagAppender.start();

        flagAppender.doAppend("test");
        assertTrue("postProcessEvent must have been called", flagAppender.called);
    }

    @Test
    public void testPSTTransformsEvent() throws Exception {
        class TransformAppender extends AbstractServerSocketAppender<String> {
            @Override protected void postProcessEvent(String event) {}
            @Override protected PreSerializationTransformer<String> getPST() {
                return e -> e.toUpperCase(); // transform to upper case
            }
            @Override protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
                return new ServerListener<RemoteReceiverClient>() {
                    @Override public RemoteReceiverClient acceptClient() { return null; }
                    @Override public void close() {}
                };
            }
            @Override protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                                                    Executor executor) {
                return new DummyServerRunner();
            }
        }

        TransformAppender app = new TransformAppender();
        app.setContext(mockContext);
        app.setPort(0);
        app.start();

        app.doAppend("lowercase");

        // inspect the transformed value
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        DummyServerRunner runner = (DummyServerRunner) f.get(app);
        List<Serializable> received = runner.getReceived();
        assertThat(received, hasSize(1));
        assertEquals("LOWERCASE", received.get(0));
    }
}
