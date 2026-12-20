package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingDeque;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} used for testing.
     * It overrides the abstract methods, supplies a no‑op {@link SocketConnector},
     * and captures log messages instead of delegating to a real {@link Context}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {
        final List<String> infoMessages = new ArrayList<>();
        final List<String> warnMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        TestSocketAppender() {
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected void postProcessEvent(String event) {
            // no post‑processing needed for the tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event; // the event itself is already serializable
                }
            };
        }

        /**
         * Returns a connector that never yields a socket – this prevents the
         * background thread from trying to communicate with a real server.
         */
        @Override
        protected SocketConnector newConnector(InetAddress address, int port,
                                                long initialDelay, long retryDelay) {
            return new SocketConnector() {
                @Override
                public Socket call() {
                    // Simulate “no connection possible” – the appender will simply exit the loop.
                    return null;
                }

                @Override
                public void setExceptionHandler(ExceptionHandler exceptionHandler) {
                    // no‑op
                }

                @Override
                public void setSocketFactory(SocketFactory socketFactory) {
                    // no‑op
                }
            };
        }

        // --------------------------------------------------------------------
        // Capture the messages that would normally be sent to the StatusManager.
        // --------------------------------------------------------------------
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " | " + ex);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " | " + ex);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " | " + ex);
        }
    }

    private TestSocketAppender appender;

    @Before
    public void setUp() {
        appender = new TestSocketAppender();
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    // --------------------------------------------------------------------
    // 1. Getter / Setter tests (basic functionality)
    // --------------------------------------------------------------------
    @Test
    public void remoteHostGetterSetter() {
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());
    }

    @Test
    public void portGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void reconnectionDelayGetterSetter() {
        Duration d = new Duration(5000);
        appender.setReconnectionDelay(d);
        assertSame(d, appender.getReconnectionDelay());
    }

    @Test
    public void queueSizeGetterSetter() {
        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());
    }

    @Test
    public void eventDelayLimitGetterSetter() {
        Duration d = new Duration(250);
        appender.setEventDelayLimit(d);
        assertSame(d, appender.getEventDelayLimit());
    }

    // --------------------------------------------------------------------
    // 2. start() – happy path
    // --------------------------------------------------------------------
    @Test
    public void startWithValidConfiguration() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());

        // Verify that the internal queue has been created
        BlockingDeque<String> deque = getDeque(appender);
        assertNotNull("Deque must be non‑null after a successful start", deque);
    }

    // --------------------------------------------------------------------
    // 3. start() – validation failures
    // --------------------------------------------------------------------
    @Test
    public void startFailsWhenPortIsZero() {
        appender.setRemoteHost("localhost");
        appender.setPort(0); // illegal port
        appender.start();

        assertFalse("Appender must not start with port <= 0", appender.isStarted());
        assertTrue("Error message about missing port expected",
                appender.errorMessages.stream().anyMatch(m -> m.contains("No port")));
    }

    @Test
    public void startFailsWhenRemoteHostIsNull() {
        appender.setPort(1234);
        // remoteHost left as null
        appender.start();

        assertFalse("Appender must not start without a remote host", appender.isStarted());
        assertTrue("Error message about missing host expected",
                appender.errorMessages.stream().anyMatch(m -> m.contains("No remote host")));
    }

    @Test
    public void startFailsWhenQueueSizeIsNegative() {
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(-5);
        appender.start();

        assertFalse("Appender must not start with a negative queue size", appender.isStarted());
        assertTrue("Error message about queue size expected",
                appender.errorMessages.stream().anyMatch(m -> m.contains("Queue size must be greater than zero")));
    }

    @Test
    public void startEmitsWarnWhenQueueSizeIsZero() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(0);
        appender.start();

        assertTrue("Appender should start even when queue size is zero", appender.isStarted());
        assertTrue("A warning about deprecated zero‑size queue expected",
                appender.warnMessages.stream().anyMatch(m -> m.contains("Queue size of zero is deprecated")));
    }

    // --------------------------------------------------------------------
    // 4. stop()
    // --------------------------------------------------------------------
    @Test
    public void stopStopsRunningAppender() {
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse("Appender must be stopped after stop() call", appender.isStarted());
    }

    // --------------------------------------------------------------------
    // 5. append() – normal operation
    // --------------------------------------------------------------------
    @Test
    public void appendAddsEventToQueueWhenStarted() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.start();

        appender.append("test-event");

        BlockingDeque<String> deque = getDeque(appender);
        assertEquals("Queue should contain exactly one element", 1, deque.size());
        assertEquals("The queued event must be the one that was appended", "test-event", deque.peekFirst());
    }

    @Test
    public void appendIgnoresNullEvent() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.start();

        BlockingDeque<String> deque = getDeque(appender);
        int sizeBefore = deque.size();

        appender.append(null);
        assertEquals("Queue size must stay unchanged when null is appended",
                sizeBefore, deque.size());
    }

    @Test
    public void appendDoesNothingWhenAppenderNotStarted() throws Exception {
        // deliberately do NOT call start()
        appender.setRemoteHost("localhost");
        appender.setPort(1234);

        // The deque is null because start() never ran
        appender.append("event");
        // No exception – just ensure that internal deque remains null
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        assertNull("Deque must stay null when append is invoked before start()", dequeField.get(appender));
    }

    // --------------------------------------------------------------------
    // 6. connectionFailed() – simple path verification
    // --------------------------------------------------------------------
    @Test
    public void connectionFailedHandlesInterruptedException() {
        appender.connectionFailed(null, new InterruptedException("test"));
        assertTrue(appender.infoMessages.stream().anyMatch(m -> m.contains("connector interrupted")));
    }

    @Test
    public void connectionFailedHandlesConnectException() {
        appender.setRemoteHost("host");
        appender.setPort(9999);
        appender.connectionFailed(null, new java.net.ConnectException("refused"));
        assertTrue(appender.infoMessages.stream().anyMatch(m -> m.contains("connection refused")));
    }

    @Test
    public void connectionFailedHandlesGenericException() {
        appender.setRemoteHost("host");
        appender.setPort(9999);
        Exception ex = new RuntimeException("boom");
        appender.connectionFailed(null, ex);
        assertTrue(appender.infoMessages.stream().anyMatch(m -> m.contains("boom")));
    }

    // --------------------------------------------------------------------
    // Helper – reflection to obtain the private deque field
    // --------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private BlockingDeque<String> getDeque(AbstractSocketAppender<String> a) throws Exception {
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        return (BlockingDeque<String>) dequeField.get(a);
    }
}
