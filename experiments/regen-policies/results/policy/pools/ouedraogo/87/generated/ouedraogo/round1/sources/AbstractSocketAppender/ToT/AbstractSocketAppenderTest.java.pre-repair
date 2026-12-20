package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractSocketAppender}.
 *
 * The tests focus on the public API (setters / getters) and on the
 * behaviour of {@code append(..)} and {@code connectionFailed(..)}.
 * To keep the tests deterministic and free from real network activity
 * we provide a concrete subclass {@link TestSocketAppender} that
 * overrides the factory methods to supply in‑process test doubles.
 *
 * No external mocking frameworks are used for any Logback class – the
 * only test doubles are simple concrete implementations created in the
 * test source itself.
 */
public class AbstractSocketAppenderTest {

    /** Simple concrete implementation used for all tests. */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        /** Captured messages from the protected {@code addInfo(..)} calls. */
        final List<String> infoMessages = new ArrayList<>();

        /** Captured messages from the protected {@code addError(..)} calls. */
        final List<String> errorMessages = new ArrayList<>();

        /** Captured messages from the protected {@code addWarn(..)} calls. */
        final List<String> warnMessages = new ArrayList<>();

        TestSocketAppender() {
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        /** No‑op post‑process – required by the abstract contract. */
        @Override
        protected void postProcessEvent(String event) {
            // nothing to do for the test
        }

        /** Simple transformer that returns the string itself (which is {@link Serializable}). */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event;
                }
            };
        }

        /** Override the connector factory to return a dummy connector that never creates a socket. */
        @Override
        protected SocketConnector newConnector(java.net.InetAddress address,
                                               int port,
                                               long initialDelay,
                                               long retryDelay) {
            return new SocketConnector() {
                @Override
                public Socket call() throws InterruptedException {
                    // return null to indicate that no socket could be obtained;
                    // this prevents the background thread from trying any I/O.
                    return null;
                }

                @Override
                public void setExceptionHandler(ExceptionHandler exceptionHandler) {
                    // no‑op
                }

                @Override
                public void setSocketFactory(javax.net.SocketFactory socketFactory) {
                    // no‑op
                }
            };
        }

        /** Capture info messages instead of delegating to the real StatusManager. */
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " – " + ex);
        }

        /** Capture warnings. */
        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " – " + ex);
        }

        /** Capture errors. */
        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " – " + ex);
        }
    }

    private TestSocketAppender appender;

    @Before
    public void setUp() throws Exception {
        appender = new TestSocketAppender();
        // Minimal configuration required for the appender to be usable.
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        appender.setQueueSize(2);                     // small queue for deterministic tests
        appender.setEventDelayLimit(Duration.buildByMilliseconds(200));
        // Manually initialise the internal deque – we avoid calling start()
        // because start() would require a full Logback Context (executor service, etc.).
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, new LinkedBlockingDeque<String>(appender.getQueueSize()));
    }

    /** --------------------------------------------------------------------- *
     *  Simple getter / setter validation
     *  --------------------------------------------------------------------- */
    @Test
    public void testRemoteHostGetterSetter() {
        appender.setRemoteHost("my.host");
        assertEquals("my.host", appender.getRemoteHost());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testReconnectionDelayGetterSetter() {
        Duration d = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(d);
        assertEquals(d, appender.getReconnectionDelay());
    }

    @Test
    public void testQueueSizeGetterSetter() {
        appender.setQueueSize(77);
        assertEquals(77, appender.getQueueSize());
    }

    @Test
    public void testEventDelayLimitGetterSetter() {
        Duration d = Duration.buildByMilliseconds(42);
        appender.setEventDelayLimit(d);
        assertEquals(d, appender.getEventDelayLimit());
    }

    /** --------------------------------------------------------------------- *
     *  append(..) – successful insertion
     *  --------------------------------------------------------------------- */
    @Test
    public void testAppendAddsEventWhenQueueHasSpace() {
        // queue size = 2, currently empty
        appender.append("first");
        // Verify that the event is now present in the deque
        @SuppressWarnings("unchecked")
        LinkedBlockingDeque<String> deque = (LinkedBlockingDeque<String>) getPrivateField(appender, "deque");
        assertEquals(1, deque.size());
        assertEquals("first", deque.peekFirst());
    }

    /** --------------------------------------------------------------------- *
     *  append(..) – event dropped because queue is full and timeout expires
     *  --------------------------------------------------------------------- */
    @Test
    public void testAppendDropsEventWhenQueueFullAndTimeoutExceeded() throws Exception {
        // Reduce timeout to a very small value so that the offer fails quickly.
        appender.setEventDelayLimit(Duration.buildByMilliseconds(1));

        // Fill the queue to capacity (size = 2)
        appender.append("e1");
        appender.append("e2");

        // Now the queue is full; the next append should time‑out and be dropped.
        appender.append("e3");

        // Verify that only the first two events are kept.
        @SuppressWarnings("unchecked")
        LinkedBlockingDeque<String> deque = (LinkedBlockingDeque<String>) getPrivateField(appender, "deque");
        assertEquals(2, deque.size());
        assertTrue(deque.contains("e1"));
        assertTrue(deque.contains("e2"));
        assertFalse(deque.contains("e3"));

        // The appender should have logged an info message about the drop.
        boolean found = appender.infoMessages.stream()
                .anyMatch(msg -> msg.contains("Dropping event due to timeout limit"));
        assertTrue("Expected an info message about dropping the event", found);
    }

    /** --------------------------------------------------------------------- *
     *  append(..) – interrupted while waiting for space
     *  --------------------------------------------------------------------- */
    @Test
    public void testAppendHandlesInterruptedException() throws Exception {
        // Create a queue of size 1 and fill it.
        appender.setQueueSize(1);
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, new LinkedBlockingDeque<String>(1));
        appender.append("only");

        // Now call append from a thread that will be interrupted while waiting.
        Thread current = Thread.currentThread();
        current.interrupt(); // set the interrupt flag before calling append
        try {
            appender.append("willBeInterrupted");
        } finally {
            // clear the interrupt flag for other tests
            Thread.interrupted();
        }

        // The appender should have recorded an error about the interruption.
        boolean found = appender.errorMessages.stream()
                .anyMatch(msg -> msg.contains("Interrupted while appending event"));
        assertTrue("Expected an error message about interruption", found);
    }

    /** --------------------------------------------------------------------- *
     *  connectionFailed – different exception types
     *  --------------------------------------------------------------------- */
    @Test
    public void testConnectionFailedHandlesInterruptedException() {
        appender.connectionFailed(null, new InterruptedException("sleep"));
        assertTrue(appender.infoMessages.stream()
                .anyMatch(m -> m.contains("connector interrupted")));
    }

    @Test
    public void testConnectionFailedHandlesConnectException() {
        appender.connectionFailed(null, new ConnectException("refused"));
        assertTrue(appender.infoMessages.stream()
                .anyMatch(m -> m.contains("connection refused")));
    }

    @Test
    public void testConnectionFailedHandlesOtherException() {
        Exception ex = new IOException("boom");
        appender.connectionFailed(null, ex);
        assertTrue(appender.infoMessages.stream()
                .anyMatch(m -> m.contains(ex.toString())));
    }

    /** --------------------------------------------------------------------- *
     *  Helper to read private fields via reflection.
     *  --------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
