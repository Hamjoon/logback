package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractSocketAppender}.
 *
 * The test class defines a concrete subclass {@code TestAppender} that supplies
 * the abstract methods and captures log messages emitted via {@code addInfo},
 * {@code addWarn} and {@code addError}.  A simple {@code FakeConnector}
 * implements {@link SocketConnector} and returns {@code null} so that the
 * background thread started by {@code start()} terminates immediately – this
 * avoids any real network activity while still exercising the control flow.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getter / setter methods.</li>
 *   <li>Successful start‑up and shutdown.</li>
 *   <li>Validation failures (missing host, invalid port, etc.).</li>
 *   <li>Appending behaviour, including normal enqueueing and dropping on
 *       timeout / full queue.</li>
 *   <li>Exception handling via {@code connectionFailed(...)}.</li>
 * </ul>
 */
public class AbstractSocketAppenderTest {

    /** Concrete implementation used for all tests. */
    private static class TestAppender extends AbstractSocketAppender<String> {

        /** Captured messages from ContextAwareBase. */
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestAppender() {
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        /** Expose the internal deque for inspection via reflection. */
        LinkedBlockingDeque<String> getDeque() {
            return (LinkedBlockingDeque<String>) this.deque;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the test.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public java.io.Serializable transform(String event) {
                    return event; // identity transformer
                }
            };
        }

        /* --------------------------------------------------------------------
         * Override logging helpers to capture messages instead of delegating
         * to the real StatusManager. This makes verification straightforward.
         * -------------------------------------------------------------------- */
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

        /**
         * Provide a connector that never creates a socket – the background
         * thread will therefore exit immediately.
         */
        @Override
        protected SocketConnector newConnector(InetAddress address,
                                                int port,
                                                long initialDelay,
                                                long retryDelay) {
            return new FakeConnector();
        }
    }

    /** Simple connector that always returns {@code null}. */
    private static class FakeConnector implements SocketConnector {

        @Override
        public Socket call() throws InterruptedException {
            // Simulate “no socket could be created” – the loop in
            // connectSocketAndDispatchEvents will terminate.
            return null;
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) {
            // no‑op for the fake implementation
        }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            // no‑op for the fake implementation
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to clean up the
        // executor thread.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------
     * 1. Public getter / setter verification
     * -------------------------------------------------------------------- */
    @Test
    public void testSettersAndGetters() {
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());

        appender.setPort(12345);
        assertEquals(12345, appender.getPort());

        Duration reconDelay = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(reconDelay);
        assertEquals(reconDelay, appender.getReconnectionDelay());

        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());

        Duration evDelay = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(evDelay);
        assertEquals(evDelay, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------------
     * 2. Successful start / stop
     * -------------------------------------------------------------------- */
    @Test
    public void testStartSuccess() {
        appender.setRemoteHost("localhost");
        appender.setPort(4560); // default port works fine
        appender.setQueueSize(2);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // The deque must have been created with the requested capacity.
        LinkedBlockingDeque<String> deque = appender.getDeque();
        assertNotNull("Deque should be initialised", deque);
        assertEquals(2, deque.remainingCapacity() + deque.size());

        // Stop should clear the running task.
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
    }

    /* --------------------------------------------------------------------
     * 3. Validation failures – missing host
     * -------------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenHostMissing() {
        appender.setPort(4560);
        // remoteHost left null
        appender.start();

        assertFalse("Appender must not start without a host", appender.isStarted());
        assertTrue("Error about missing host expected",
                appender.errors.stream().anyMatch(m -> m.contains("No remote host was configured")));
    }

    /* --------------------------------------------------------------------
     * 4. Validation failures – invalid port
     * -------------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenPortInvalid() {
        appender.setRemoteHost("localhost");
        appender.setPort(0); // illegal port
        appender.start();

        assertFalse("Appender must not start with port <= 0", appender.isStarted());
        assertTrue("Error about missing port expected",
                appender.errors.stream().anyMatch(m -> m.contains("No port was configured")));
    }

    /* --------------------------------------------------------------------
     * 5. Append – normal enqueue
     * -------------------------------------------------------------------- */
    @Test
    public void testAppendEnqueuesEvent() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(2);
        appender.start();

        String msg = "test-event";
        appender.append(msg);

        // Give the background thread a moment (it does nothing in FakeConnector)
        TimeUnit.MILLISECONDS.sleep(50);

        LinkedBlockingDeque<String> deque = appender.getDeque();
        assertEquals(1, deque.size());
        assertEquals(msg, deque.peekFirst());
    }

    /* --------------------------------------------------------------------
     * 6. Append – event dropped when queue full / timeout exceeded
     * -------------------------------------------------------------------- */
    @Test
    public void testAppendDropsWhenQueueFullAndTimeout() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(1);
        // Set delay limit to 0 ms so that the second offer times out immediately.
        appender.setEventDelayLimit(new Duration(0));
        appender.start();

        // First event fits into the queue.
        appender.append("first");
        // Second event should be rejected.
        appender.append("second");

        // Allow any async logging to complete.
        TimeUnit.MILLISECONDS.sleep(50);

        // Verify that the info message about dropping the event was recorded.
        assertTrue("Dropping‑event info expected",
                appender.infos.stream().anyMatch(m -> m.contains("Dropping event due to timeout limit")));

        // Only the first event should be present.
        LinkedBlockingDeque<String> deque = appender.getDeque();
        assertEquals(1, deque.size());
        assertEquals("first", deque.peekFirst());
    }

    /* --------------------------------------------------------------------
     * 7. connectionFailed handling for different exception types
     * -------------------------------------------------------------------- */
    @Test
    public void testConnectionFailedHandler() {
        // 7a – InterruptedException
        appender.connectionFailed(null, new InterruptedException("interrupted"));
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains("connector interrupted")));

        // 7b – ConnectException
        appender.connectionFailed(null, new ConnectException("refused"));
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains("connection refused")));

        // 7c – generic exception
        Exception generic = new IOException("boom");
        appender.connectionFailed(null, generic);
        assertTrue(appender.infos.stream().anyMatch(m -> m.contains(generic.toString())));
    }
}
