package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used by the tests                                        */
    /* --------------------------------------------------------------------- */

    /** A minimal concrete implementation of AbstractSocketAppender. */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final List<String> infoMessages = new ArrayList<>();

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory writerFactory) {
            super(queueFactory, writerFactory);
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the tests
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

        /** Capture info messages (used to verify connectionFailed handling). */
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " : " + ex.getMessage());
            super.addInfo(msg, ex);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    /** A SocketConnector that never creates a socket – used to keep the background
     * thread from blocking on a real network connection. */
    private static class NullSocketConnector implements SocketConnector {
        private ExceptionHandler handler;
        @Override public void setExceptionHandler(ExceptionHandler h) { this.handler = h; }
        @Override public void setSocketFactory(SocketFactory sf) { /* no‑op */ }
        @Override public Socket call() { return null; }
    }

    /** A SocketConnector that returns a dummy socket exactly once, then
     * returns null on subsequent calls. */
    private static class OneTimeSocketConnector implements SocketConnector {
        private final Socket socket;
        private boolean used = false;
        private ExceptionHandler handler;
        OneTimeSocketConnector(Socket socket) { this.socket = socket; }
        @Override public void setExceptionHandler(ExceptionHandler h) { this.handler = h; }
        @Override public void setSocketFactory(SocketFactory sf) { /* no‑op */ }
        @Override public Socket call() {
            if (!used) {
                used = true;
                return socket;
            }
            return null;
        }
    }

    /** Very small Socket implementation that writes to a ByteArrayOutputStream. */
    private static class DummySocket extends Socket {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        @Override public OutputStream getOutputStream() { return baos; }
        @Override public void setSoTimeout(int timeout) { /* no‑op */ }
    }

    /** ObjectWriter that simply records the objects written. */
    private static class RecordingObjectWriter implements ObjectWriter {
        private final List<Object> written = new ArrayList<>();
        @Override public void write(Object o) { written.add(o); }
        List<Object> getWritten() { return written; }
    }

    /** ObjectWriterFactory that returns a supplied ObjectWriter wrapped in an
     * AutoFlushingObjectWriter. */
    private static class FixedObjectWriterFactory extends ObjectWriterFactory {
        private final ObjectWriter delegate;
        FixedObjectWriterFactory(ObjectWriter delegate) { this.delegate = delegate; }
        @Override
        public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream os) {
            // AutoFlushingObjectWriter is part of the library; we subclass it only to
            // delegate the write() call to the supplied ObjectWriter.
            return new AutoFlushingObjectWriter(os) {
                @Override
                public void write(Object o) throws IOException {
                    delegate.write(o);
                }
            };
        }
    }

    /** ObjectWriter that always throws an IOException – used to trigger the
     * re‑adding logic. */
    private static class ThrowingObjectWriter implements ObjectWriter {
        @Override public void write(Object o) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /** ObjectWriterFactory that produces the throwing writer. */
    private static class ThrowingWriterFactory extends ObjectWriterFactory {
        @Override
        public AutoFlushingObjectWriter newAutoFlushingObjectWriter(OutputStream os) {
            return new AutoFlushingObjectWriter(os) {
                @Override
                public void write(Object o) throws IOException {
                    throw new IOException("forced failure");
                }
            };
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for configuration validation (start())                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenRemoteHostNotSet() throws Exception {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());
        appender.setPort(1234);               // valid port
        // remoteHost is NOT set
        appender.start();

        assertFalse("Appender must not be started when remoteHost is missing",
                appender.isStarted());

        // The connector field should stay null because start aborts early.
        java.lang.reflect.Field connectorField = AbstractSocketAppender.class
                .getDeclaredField("connector");
        connectorField.setAccessible(true);
        assertNull("Connector must be null when start fails", connectorField.get(appender));
    }

    @Test
    public void startFailsWhenPortIsInvalid() throws Exception {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());
        appender.setRemoteHost("localhost");
        appender.setPort(0);                  // invalid port
        appender.start();

        assertFalse(appender.isStarted());

        java.lang.reflect.Field connectorField = AbstractSocketAppender.class
                .getDeclaredField("connector");
        connectorField.setAccessible(true);
        assertNull(connectorField.get(appender));
    }

    @Test
    public void startSucceedsWithValidConfiguration() throws Exception {
        // Use a dummy socket so that the background thread can create an
        // ObjectWriter without touching the network.
        DummySocket dummySocket = new DummySocket();
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory()) {
            @Override
            protected SocketConnector newConnector(InetAddress address, int port,
                                                    long initialDelay, long retryDelay) {
                return new OneTimeSocketConnector(dummySocket);
            }
        };
        appender.setRemoteHost("127.0.0.1");
        appender.setPort(12345);
        appender.start();

        assertTrue("Appender should be started with valid configuration", appender.isStarted());

        // Verify that the deque has been created
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class
                .getDeclaredField("deque");
        dequeField.setAccessible(true);
        assertNotNull("Deque must be initialised", dequeField.get(appender));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the append() logic                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendQueuesEventWhenSpaceAvailable() throws Exception {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory()) {
            @Override
            protected SocketConnector newConnector(InetAddress address, int port,
                                                    long initialDelay, long retryDelay) {
                // No real socket needed for this test
                return new NullSocketConnector();
            }
        };
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(5);
        appender.start();

        // Append a single event
        appender.append("event-1");

        // Verify that the event is present in the internal deque
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class
                .getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Deque<String> deque = (java.util.Deque<String>) dequeField.get(appender);
        assertEquals(1, deque.size());
        assertEquals("event-1", deque.peekFirst());
    }

    @Test
    public void appendDropsEventWhenQueueFullAndTimeoutExpires() throws Exception {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory()) {
            @Override
            protected SocketConnector newConnector(InetAddress address, int port,
                                                    long initialDelay, long retryDelay) {
                return new NullSocketConnector();
            }
        };
        // Queue size = 1, delay limit = 1 ms (very small)
        appender.setQueueSize(1);
        appender.setEventDelayLimit(new Duration(1));
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.start();

        // Fill the queue
        appender.append("first");
        // Second append should be dropped because the queue is already full
        appender.append("second");

        java.lang.reflect.Field dequeField = AbstractSocketAppender.class
                .getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Deque<String> deque = (java.util.Deque<String>) dequeField.get(appender);
        assertEquals(1, deque.size());
        assertEquals("first", deque.peekFirst());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the private tryReAddingEventToFrontOfQueue() method          */
    /* --------------------------------------------------------------------- */

    @Test
    public void tryReAddingEventToFrontOfQueueDropsWhenDequeIsFull() throws Exception {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory()) {
            @Override
            protected SocketConnector newConnector(InetAddress address, int port,
                                                    long initialDelay, long retryDelay) {
                return new NullSocketConnector();
            }

            @Override
            public void addInfo(String msg) {
                // capture the info message for verification
                super.addInfo(msg);
            }
        };
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(1); // capacity 1
        appender.start();

        // Fill the deque to capacity
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class
                .getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Deque<String> deque = (java.util.Deque<String>) dequeField.get(appender);
        deque.offer("already-present");

        // Invoke the private method tryReAddingEventToFrontOfQueue
        java.lang.reflect.Method method = AbstractSocketAppender.class
                .getDeclaredMethod("tryReAddingEventToFrontOfQueue", Object.class);
        method.setAccessible(true);
        method.invoke(appender, "new-event");

        // The deque should still contain only the original element
        assertEquals(1, deque.size());
        assertEquals("already-present", deque.peekFirst());

        // An info message about dropping the event must have been recorded
        boolean found = false;
        for (String msg : appender.getInfoMessages()) {
            if (msg.contains("Dropping event due to socket connection error")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected dropping‑event info message", found);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for connectionFailed() handling                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void connectionFailedHandlesInterruptedException() {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());
        appender.connectionFailed(null, new InterruptedException("test"));
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("connector interrupted")));
    }

    @Test
    public void connectionFailedHandlesConnectException() {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());
        appender.setRemoteHost("host");
        appender.setPort(1234);
        appender.connectionFailed(null, new ConnectException("refused"));
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("connection refused")));
    }

    @Test
    public void connectionFailedHandlesOtherExceptions() {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());
        appender.setRemoteHost("host");
        appender.setPort(1234);
        appender.connectionFailed(null, new IOException("boom"));
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("boom")));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getter / setter methods                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void gettersAndSettersWork() {
        TestAppender appender = new TestAppender(new QueueFactory(),
                new ObjectWriterFactory());

        appender.setRemoteHost("myhost");
        assertEquals("myhost", appender.getRemoteHost());

        appender.setPort(5555);
        assertEquals(5555, appender.getPort());

        Duration d = new Duration(9999);
        appender.setReconnectionDelay(d);
        assertEquals(d, appender.getReconnectionDelay());

        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());

        Duration ev = new Duration(77);
        appender.setEventDelayLimit(ev);
        assertEquals(ev, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------------- */
    /* Test that dispatchEvents writes objects using the supplied writer       */
    /* --------------------------------------------------------------------- */

    @Test
    public void dispatchEventsWritesTransformedObject() throws Exception {
        RecordingObjectWriter recordingWriter = new RecordingObjectWriter();
        FixedObjectWriterFactory writerFactory = new FixedObjectWriterFactory(recordingWriter);

        TestAppender appender = new TestAppender(new QueueFactory(), writerFactory) {
            @Override
            protected SocketConnector newConnector(InetAddress address, int port,
                                                    long initialDelay, long retryDelay) {
                // Return a connector that supplies a dummy socket so that the writer
                // can be created.
                return new OneTimeSocketConnector(new DummySocket());
            }

            // Stop the infinite loop after one event by overriding the private
            // dispatchEvents method via reflection in the test itself.
        };
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(2);
        appender.start();

        // Enqueue a single event
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class
                .getDeclaredField("deque");
        dequeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Deque<String> deque = (java.util.Deque<String>) dequeField.get(appender);
        deque.offer("payload");

        // Invoke the private dispatchEvents method directly – it will take the
        // single element, write it, and then block waiting for the next element.
        // To avoid the block we run it in a separate thread and interrupt it
        // after a short delay.
        java.lang.reflect.Method dispatchMethod = AbstractSocketAppender.class
                .getDeclaredMethod("dispatchEvents", ObjectWriter.class);
        dispatchMethod.setAccessible(true);
        ObjectWriter ow = writerFactory.newAutoFlushingObjectWriter(new ByteArrayOutputStream());

        Thread t = new Thread(() -> {
            try {
                dispatchMethod.invoke(appender, ow);
            } catch (Exception ignored) {
            }
        });
        t.start();
        // Give the thread a moment to process the single event
        Thread.sleep(100);
        t.interrupt(); // cause the blocking takeFirst() to exit
        t.join(1000);

        // Verify that the writer received the transformed event (“payload”)
        assertEquals(1, recordingWriter.getWritten().size());
        assertEquals("payload", recordingWriter.getWritten().get(0));
    }

}
