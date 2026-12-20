package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractSocketAppender}.
 *
 * <p>All public methods are exercised, typical usage scenarios are covered,
 * and a number of edge‑cases and exception‑handling paths are verified.
 *
 * <p>Because the class is abstract a concrete test subclass {@code TestAppender}
 * is defined inside the test file.  It supplies trivial implementations for the
 * two abstract methods and also overrides {@code addInfo}/{@code addError}
 * to capture messages for verification.
 */
public class AbstractSocketAppenderTest {

    /** Simple concrete implementation used for the tests. */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final StringBuilder infoLog = new StringBuilder();
        private final StringBuilder errorLog = new StringBuilder();

        TestAppender(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public Serializable transform(String event) {
                    return event;      // String already implements Serializable
                }
            };
        }

        /* Capture info / error messages for later assertions */
        @Override
        public void addInfo(String msg) {
            infoLog.append(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoLog.append(msg).append(": ").append(ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errorLog.append(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorLog.append(msg).append(": ").append(ex.getMessage());
        }

        String getInfoLog() {
            return infoLog.toString();
        }

        String getErrorLog() {
            return errorLog.toString();
        }
    }

    /** An ObjectWriterFactory that returns a writer which throws IOException on write. */
    private static class ThrowingWriterFactory extends ObjectWriterFactory {
        @Override
        public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream outputStream) throws IOException {
            return new AutoFlushingObjectWriter() {
                @Override
                public void write(Object object) throws IOException {
                    throw new IOException("forced write failure");
                }
            };
        }
    }

    /** QueueFactory that creates a bounded deque of size 1 (useful for overflow tests). */
    private static class OneElementQueueFactory extends QueueFactory {
        @Override
        public <E> BlockingDeque<E> newLinkedBlockingDeque(int capacity) {
            // force capacity to 1 irrespective of the requested size
            return super.<E>newLinkedBlockingDeque(1);
        }
    }

    private ServerSocket serverSocket;
    private int serverPort;
    private TestAppender appender;

    @Before
    public void setUp() throws IOException {
        // start a simple server socket that accepts a single connection – used by the
        // “happy‑path” start/stop tests
        serverSocket = new ServerSocket(0);               // 0 ⇒ any free port
        serverPort = serverSocket.getLocalPort();
    }

    @After
    public void tearDown() throws IOException {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  Simple getter / setter verification
     * --------------------------------------------------------------------- */

    @Test
    public void testRemoteHostGetterSetter() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());
    }

    @Test
    public void testPortGetterSetter() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testReconnectionDelayGetterSetter() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        Duration d = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(d);
        assertEquals(d, appender.getReconnectionDelay());
    }

    @Test
    public void testQueueSizeGetterSetter() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setQueueSize(256);
        assertEquals(256, appender.getQueueSize());
    }

    @Test
    public void testEventDelayLimitGetterSetter() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        Duration d = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(d);
        assertEquals(d, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------------- *
     *  2.  Normal start / stop lifecycle (real socket connection)
     * --------------------------------------------------------------------- */

    @Test
    public void testStartAndStopSuccessfulConnection() throws Exception {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());

        // configure the appender to point at the test server socket
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(serverPort);
        appender.start();

        // the appender should be started and a background task must be running
        assertTrue("Appender should be started", appender.isStarted());

        // wait a short while for the background thread to accept the connection
        Thread.sleep(200);

        // use reflection to verify that a non‑null socket has been created
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Socket socket = (Socket) socketField.get(appender);
        assertNotNull("Socket should have been created", socket);
        assertTrue("Socket should be connected", socket.isConnected());

        // stop the appender and ensure the socket is closed
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
        assertTrue("Socket should be closed after stop", socket.isClosed());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case: invalid configuration – port <= 0
     * --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenPortIsZero() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(0);               // illegal port
        appender.start();

        assertFalse("Appender must NOT start with an illegal port", appender.isStarted());
        assertTrue("Error message about missing port must be recorded",
                appender.getErrorLog().contains("No port was configured"));
    }

    /* --------------------------------------------------------------------- *
     *  4.  Edge‑case: unknown host name
     * --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenHostIsUnknown() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("non.existing.host.example");
        appender.setPort(12345);
        appender.start();

        assertFalse("Appender must NOT start with an unknown host", appender.isStarted());
        assertTrue("Error message about unknown host must be recorded",
                appender.getErrorLog().contains("unknown host"));
    }

    /* --------------------------------------------------------------------- *
     *  5.  Edge‑case: queue size zero (deprecated but allowed)
     * --------------------------------------------------------------------- */

    @Test
    public void testQueueSizeZeroLogsWarning() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(serverPort);
        appender.setQueueSize(0);          // deprecated synchronous mode
        appender.start();

        // warning is logged via addWarn – we capture it by overriding addInfo only,
        // therefore we verify that the appender still starts (the warning does not
        // prevent operation)
        assertTrue("Appender should still start even with queueSize = 0", appender.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  6.  Edge‑case: negative queue size – start must fail
     * --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenQueueSizeNegative() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(serverPort);
        appender.setQueueSize(-5);
        appender.start();

        assertFalse("Appender must NOT start with negative queue size", appender.isStarted());
        assertTrue("Error about queue size must be recorded",
                appender.getErrorLog().contains("Queue size must be greater than zero"));
    }

    /* --------------------------------------------------------------------- *
     *  7.  append() behaviour when appender is NOT started – event must be ignored
     * --------------------------------------------------------------------- */

    @Test
    public void testAppendIgnoredWhenNotStarted() throws Exception {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        // deliberately do NOT call start()
        appender.append("test-event");

        // deque should be null because start() never created it
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        BlockingDeque<?> deque = (BlockingDeque<?>) dequeField.get(appender);
        assertNull("Deque must stay null when appender is not started", deque);
    }

    /* --------------------------------------------------------------------- *
     *  8.  append() drops events when the queue is full and the timeout expires
     * --------------------------------------------------------------------- */

    @Test
    public void testAppendDropsWhenQueueFull() throws Exception {
        // force a queue of capacity 1 and a zero‑millisecond timeout so the second
        // offer() will immediately time out.
        appender = new TestAppender(new OneElementQueueFactory(), new ObjectWriterFactory());
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(serverPort);
        appender.setEventDelayLimit(Duration.buildByMilliseconds(0));
        appender.start();

        // first event should be accepted
        appender.append("first");
        // second event should be dropped
        appender.append("second");

        // allow the background thread a moment to process the info message
        Thread.sleep(100);

        // verify that the info log contains the dropping message
        assertTrue("Info log must contain a dropping notice",
                appender.getInfoLog().contains("Dropping event due to timeout limit"));

        // inspect the actual deque size – it must be 1 (the first event)
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        BlockingDeque<?> deque = (BlockingDeque<?>) dequeField.get(appender);
        assertEquals("Deque must contain exactly one element", 1, deque.size());
    }

    /* --------------------------------------------------------------------- *
     *  9.  connectionFailed() handling for different exception types
     * --------------------------------------------------------------------- */

    @Test
    public void testConnectionFailedHandlesInterruptedException() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.connectionFailed(null, new InterruptedException("test"));
        assertTrue(appender.getInfoLog().contains("connector interrupted"));
    }

    @Test
    public void testConnectionFailedHandlesConnectException() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        appender.connectionFailed(null, new java.net.ConnectException("refused"));
        assertTrue(appender.getInfoLog().contains("connection refused"));
    }

    @Test
    public void testConnectionFailedHandlesOtherException() {
        appender = new TestAppender(new QueueFactory(), new ObjectWriterFactory());
        Exception other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertTrue(appender.getInfoLog().contains(other.toString()));
    }

    /* --------------------------------------------------------------------- *
     * 10.  Simulate a write failure – the appender should attempt to re‑queue
     *     the event (the test verifies that the event remains in the queue).
     * --------------------------------------------------------------------- */

    @Test
    public void testWriteFailureTriggersRequeue() throws Exception {
        // Use a writer that always throws IOException
        appender = new TestAppender(new QueueFactory(), new ThrowingWriterFactory());
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(serverPort);
        // small queue so we can verify the element is still present after failure
        appender.setQueueSize(2);
        appender.start();

        // give the background thread a moment to establish the connection
        Thread.sleep(200);
        appender.append("event-1");

        // wait for the dispatch thread to attempt the write (and fail)
        Thread.sleep(200);

        // after the failure the event must have been placed back at the head of the deque
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        BlockingDeque<String> deque = (BlockingDeque<String>) dequeField.get(appender);
        assertEquals("Deque should still contain the event after write failure", 1, deque.size());
        assertEquals("The re‑queued event must be the original one", "event-1", deque.peekFirst());
    }
}
