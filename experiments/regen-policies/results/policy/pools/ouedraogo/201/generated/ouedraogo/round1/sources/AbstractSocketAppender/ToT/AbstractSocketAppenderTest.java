package ch.qos.logback.core.net;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /** --------------------------------------------------------------------
     *  Helper classes used throughout the tests
     *  ----------------------------------------------------------------- */

    /** A very small implementation of the {@link Context} interface that only
     *  provides an {@link ExecutorService}. All other methods are no‑ops. */
    private static class SimpleContext implements Context {
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public String getName() { return "simple"; }

        @Override
        public void setName(String name) { }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }

        @Override
        public void reset() { }

        @Override
        public StatusManager getStatusManager() { return null; }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        @Override
        public void setContext(Context context) { }

        @Override
        public Context getContext() { return this; }

        @Override
        public Object getObject(String key) { return null; }

        @Override
        public void putObject(String key, Object value) { }

        @Override
        public void removeObject(String key) { }

        @Override
        public void addListener(Object listener) { }

        @Override
        public void removeListener(Object listener) { }

        @Override
        public void addInstanceListener(Object listener) { }

        @Override
        public void removeInstanceListener(Object listener) { }

        @Override
        public void addLifeCycleListener(Object listener) { }

        @Override
        public void removeLifeCycleListener(Object listener) { }

        @Override
        public void addTurboFilter(Object filter) { }

        @Override
        public void removeTurboFilter(Object filter) { }

        @Override
        public void addListenerByInstance(Object listener) { }

        @Override
        public void removeListenerByInstance(Object listener) { }

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        public void shutdownExecutor() {
            executor.shutdownNow();
        }
    }

    /** Minimal {@link SocketConnector} used for the tests. It never creates a
     *  real socket – it simply returns {@code null} so that the background
     *  thread started by {@link AbstractSocketAppender#start()} terminates
     *  immediately. */
    private static class TestConnector implements SocketConnector {
        @Override
        public Socket call() throws InterruptedException {
            // Returning null forces the appender’s connection loop to stop.
            return null;
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) { }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) { }
    }

    /** A tiny {@link ObjectWriterFactory} that returns a writer discarding
     *  everything. It is never really used because our {@link TestConnector}
     *  never supplies a live socket, but the factory must exist for the
     *  appender’s constructor. */
    private static class DummyObjectWriterFactory extends ObjectWriterFactory {
        @Override
        public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) {
            return new AutoFlushingObjectWriter() {
                @Override
                public void write(Object object) { /* discard */ }

                @Override
                public void flush() { }

                @Override
                public void close() throws IOException { }
            };
        }
    }

    /** Concrete implementation of the abstract class under test.
     *  It records messages passed to {@code addInfo}, {@code addWarn} and
     *  {@code addError} so that assertions can be made on them. */
    private static class TestableSocketAppender extends AbstractSocketAppender<String> {

        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        TestableSocketAppender() {
            super(new QueueFactory(), new DummyObjectWriterFactory());
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event; // String is already Serializable
                }
            };
        }

        /** Override the connector creation so that we use the deterministic
         *  {@link TestConnector} instead of the real network connector. */
        @Override
        protected SocketConnector newConnector(InetAddress address, int port,
                                               long initialDelay, long retryDelay) {
            return new TestConnector();
        }

        /* -----------------------------------------------------------------
         *  Capture messages from the parent class
         *  ----------------------------------------------------------------- */

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        /* -----------------------------------------------------------------
         *  Helper methods for the test code
         *  ----------------------------------------------------------------- */

        List<String> getInfos() {
            return infos;
        }

        List<String> getWarns() {
            return warns;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    private TestableSocketAppender appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new TestableSocketAppender();
        context = new SimpleContext();
        appender.setContext(context);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
        context.shutdownExecutor();
    }

    /** ---------------------------------------------------------------
     *  1.  start() – happy path
     *  --------------------------------------------------------------- */
    @Test
    public void startHappyPath_initialisesEverything() {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(2);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Deque must be created", getPrivateField(appender, "deque"));
        assertNotNull("Connector must be created", getPrivateField(appender, "connector"));
        assertEquals("Queue size must match configuration",
                2, ((BlockingDeque<?>) getPrivateField(appender, "deque")).remainingCapacity()
                        + ((BlockingDeque<?>) getPrivateField(appender, "deque")).size());
    }

    /** ---------------------------------------------------------------
     *  2.  start() – missing host and port produce errors
     *  --------------------------------------------------------------- */
    @Test
    public void startMissingConfiguration_reportsErrors() {
        // Neither host nor port are set – both must be reported.
        appender.start();

        List<String> errors = appender.getErrors();
        assertTrue("Error about missing host expected", errors.stream()
                .anyMatch(m -> m.contains("No remote host was configured")));
        assertTrue("Error about missing port expected", errors.stream()
                .anyMatch(m -> m.contains("No port was configured")));
        assertFalse("Appender must not be started", appender.isStarted());
    }

    /** ---------------------------------------------------------------
     *  3.  append() – normal enqueue
     *  --------------------------------------------------------------- */
    @Test
    public void appendEnqueuesWhenSpaceAvailable() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);
        appender.start();

        // first event – should be enqueued
        appender.append("first");
        BlockingDeque<String> deque = (BlockingDeque<String>) getPrivateField(appender, "deque");
        assertEquals(1, deque.size());

        // second event – queue is full, with zero timeout we expect a drop
        appender.setEventDelayLimit(new Duration(0));
        appender.append("second");

        // still only one element in the deque
        assertEquals(1, deque.size());

        // an info message about dropping must have been recorded
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("Dropping event due to timeout limit")));
    }

    /** ---------------------------------------------------------------
     *  4.  tryReAddingEventToFrontOfQueue() – when deque is full
     *  --------------------------------------------------------------- */
    @Test
    public void tryReAddingEventToFrontOfQueue_dropsWhenDequeFull() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);
        appender.start();

        BlockingDeque<String> deque = (BlockingDeque<String>) getPrivateField(appender, "deque");
        // Fill the deque
        deque.offer("existing");

        // Use reflection to invoke the private method
        java.lang.reflect.Method m = AbstractSocketAppender.class
                .getDeclaredMethod("tryReAddingEventToFrontOfQueue", Object.class);
        m.setAccessible(true);
        m.invoke(appender, "newEvent");

        // The deque should still contain only the original element
        assertEquals(1, deque.size());
        assertTrue(appender.getInfos().stream()
                .anyMatch(msg -> msg.contains("Dropping event due to socket connection error")));
    }

    /** ---------------------------------------------------------------
     *  5.  connectionFailed() – different exception types
     *  --------------------------------------------------------------- */
    @Test
    public void connectionFailedHandlesVariousExceptions() {
        SocketConnector dummyConnector = new TestConnector();

        // InterruptedException
        appender.connectionFailed(dummyConnector, new InterruptedException());
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("connector interrupted")));

        // ConnectException
        appender.connectionFailed(dummyConnector, new ConnectException("refused"));
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("connection refused")));

        // Generic exception
        Exception generic = new IOException("boom");
        appender.connectionFailed(dummyConnector, generic);
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("boom")));
    }

    /** ---------------------------------------------------------------
     *  6.  setQueueSize(0) – deprecated warning
     *  --------------------------------------------------------------- */
    @Test
    public void setQueueSizeZeroEmitsDeprecationWarning() {
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(0);
        appender.start();

        assertTrue(appender.getWarns().stream()
                .anyMatch(m -> m.contains("Queue size of zero is deprecated")));
    }

    /** ---------------------------------------------------------------
     *  Utility to fetch a private field via reflection.
     *  --------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = AbstractSocketAppender.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
