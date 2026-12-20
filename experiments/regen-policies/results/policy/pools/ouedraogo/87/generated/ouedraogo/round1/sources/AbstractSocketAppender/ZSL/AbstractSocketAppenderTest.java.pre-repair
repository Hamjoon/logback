package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /**
     * A very small concrete implementation of {@link AbstractSocketAppender}
     * that records calls to {@link #addInfo(String)} / {@link #addWarn(String)} /
     * {@link #addError(String)} so that tests can assert on the produced messages.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final List<String> infoMessages = new ArrayList<>();
        private final List<String> warnMessages = new ArrayList<>();
        private final List<String> errorMessages = new ArrayList<>();

        TestAppender() {
            super();
        }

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
                    return event; // identity transformation
                }
            };
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " : " + ex);
            super.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnMessages.add(msg + " : " + ex);
            super.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex);
            super.addError(msg, ex);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        List<String> getWarnMessages() {
            return warnMessages;
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        /**
         * Expose the private {@code connector} for verification.
         */
        SocketConnector getConnector() {
            return super.connector;
        }

        /**
         * Expose the private {@code deque} for verification via reflection.
         */
        BlockingDeque<String> getDeque() {
            return super.deque;
        }

        /**
         * Override {@code newConnector} so that no real network activity is performed.
         */
        @Override
        protected SocketConnector newConnector(InetAddress address, int port, long initialDelay, long retryDelay) {
            return new TestSocketConnector(address, port);
        }
    }

    /**
     * Minimal {@link SocketConnector} implementation used by the tests.
     * It simply returns a {@link DummySocket} when {@code call()} is invoked.
     */
    private static class TestSocketConnector implements SocketConnector {

        private final InetAddress address;
        private final int port;
        private ExceptionHandler exceptionHandler;
        private SocketFactory socketFactory;

        TestSocketConnector(InetAddress address, int port) {
            this.address = address;
            this.port = port;
        }

        @Override
        public Socket call() throws InterruptedException {
            // Return a dummy, already‑connected socket that writes to an in‑memory stream.
            return new DummySocket();
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) {
            this.exceptionHandler = exceptionHandler;
        }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            this.socketFactory = socketFactory;
        }
    }

    /**
     * A {@link Socket} subclass that provides a {@link ByteArrayOutputStream}
     * as its output stream. No real network I/O occurs.
     */
    private static class DummySocket extends Socket {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        @Override
        public java.io.OutputStream getOutputStream() {
            return baos;
        }

        ByteArrayOutputStream getByteArrayOutputStream() {
            return baos;
        }
    }

    private TestAppender appender;

    @Before
    public void setUp() {
        appender = new TestAppender();
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped so background threads do not linger.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    public void testSettersAndGetters() {
        appender.setRemoteHost("example.com");
        appender.setPort(1234);
        Duration reconDelay = new Duration(5000);
        appender.setReconnectionDelay(reconDelay);
        appender.setQueueSize(42);
        Duration eventDelay = new Duration(250);
        appender.setEventDelayLimit(eventDelay);

        assertEquals("example.com", appender.getRemoteHost());
        assertEquals(1234, appender.getPort());
        assertEquals(reconDelay, appender.getReconnectionDelay());
        assertEquals(42, appender.getQueueSize());
        assertEquals(eventDelay, appender.getEventDelayLimit());
    }

    @Test
    public void testStartFailsWhenRemoteHostMissing() {
        // Only port is set – remoteHost stays null.
        appender.setPort(4560);
        appender.start();
        assertFalse("Appender should not be started when remoteHost is missing", appender.isStarted());
        assertTrue("An error message about missing host must be recorded",
                appender.getErrorMessages().stream().anyMatch(m -> m.contains("No remote host")));
    }

    @Test
    public void testStartFailsWhenPortInvalid() {
        appender.setRemoteHost("localhost");
        appender.setPort(0); // invalid port
        appender.start();
        assertFalse(appender.isStarted());
        assertTrue(appender.getErrorMessages().stream().anyMatch(m -> m.contains("No port")));
    }

    @Test
    public void testSuccessfulStartCreatesQueueAndConnector() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(8);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Deque must be created", appender.getDeque());
        assertEquals(8, appender.getDeque().remainingCapacity() + appender.getDeque().size());

        // The custom connector should have been created.
        assertNotNull("Connector must be non‑null", appender.getConnector());
    }

    @Test
    public void testAppendEnqueuesEvent() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(4);
        appender.start();

        appender.append("first-event");
        BlockingDeque<String> deque = appender.getDeque();
        assertNotNull(deque);
        assertEquals(1, deque.size());
        assertEquals("first-event", deque.peekFirst());
    }

    @Test
    public void testAppendDropsWhenQueueFull() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(1);
        // Zero timeout forces an immediate failure of the second offer().
        appender.setEventDelayLimit(new Duration(0));
        appender.start();

        // first event should be accepted
        appender.append("event-1");
        // second event should be dropped because the queue is already full
        appender.append("event-2");

        BlockingDeque<String> deque = appender.getDeque();
        assertEquals("Only one element must be present in the deque", 1, deque.size());
        assertEquals("event-1", deque.peekFirst());

        // Verify that an info message about dropping the event was recorded.
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("Dropping event due to timeout limit")));
    }

    @Test
    public void testConnectionFailedHandling() {
        // Simulate a ConnectException
        ConnectException ce = new ConnectException("refused");
        appender.connectionFailed(appender.getConnector(), ce);
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("connection refused")));

        // Simulate an InterruptedException
        InterruptedException ie = new InterruptedException("interrupted");
        appender.connectionFailed(appender.getConnector(), ie);
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("connector interrupted")));

        // Simulate a generic exception
        Exception generic = new IOException("boom");
        appender.connectionFailed(appender.getConnector(), generic);
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("boom")));
    }

    @Test
    public void testStopClosesSocketAndCancelsTask() throws Exception {
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(2);
        appender.start();

        // The background task should be running; stop should cancel it.
        appender.stop();

        assertFalse("Appender must be stopped", appender.isStarted());
        // The task field is private; we verify that no exception is thrown
        // and that the socket reference has been cleared (null).
        // Use reflection to check the socket field.
        java.lang.reflect.Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socket = socketField.get(appender);
        assertNull("Socket must be null after stop()", socket);
    }
}
