package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractSocketAppender}.  The tests use a concrete
 * subclass that provides trivial implementations of the abstract methods and
 * overrides the connector creation so that no real network activity is performed.
 *
 * The test suite covers:
 * <ul>
 *   <li>Getter / setter properties (remoteHost, port, reconnectionDelay,
 *       queueSize, eventDelayLimit)</li>
 *   <li>Successful start with a valid configuration</li>
 *   <li>Appending events – normal path and the “queue full” path</li>
 *   <li>Stopping the appender (socket closed, task cancelled)</li>
 *   <li>Exception handling via {@link #connectionFailed(SocketConnector, Exception)}</li>
 * </ul>
 *
 * Only public APIs and the constructors/factory methods that appear in the
 * source code are used – no external mocking frameworks are employed.
 */
public class AbstractSocketAppenderTest {

    /** Simple concrete implementation used for the tests. */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        /** transformer that simply returns the String (which is Serializable). */
        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                return event;
            }
        };

        /** no‑op post‑process. */
        @Override
        protected void postProcessEvent(String event) {
            // nothing to do for the test
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /**
         * Override connector creation so that the background thread does not
         * try to open a real socket. The dummy connector always returns {@code null},
         * causing the connection loop to terminate immediately.
         */
        @Override
        protected SocketConnector createConnector(InetAddress address, int port,
                                                   int initialDelay, long retryDelay) {
            return new DummyConnector();
        }

        /** expose the internal deque for assertions (via reflection in the test). */
        BlockingDeque<String> getDeque() {
            return super.deque;
        }

        /** expose the internal task Future for assertions. */
        Future<?> getTask() {
            return super.task;
        }

        /** expose the internal socket for assertions. */
        Socket getSocket() {
            return super.socket;
        }
    }

    /** A {@link SocketConnector} that never establishes a connection. */
    private static class DummyConnector implements SocketConnector {
        private ExceptionHandler handler;
        private SocketFactory factory;

        @Override
        public Socket call() throws InterruptedException {
            // Returning null signals that a connection cannot be established.
            return null;
        }

        @Override
        public void setExceptionHandler(ExceptionHandler exceptionHandler) {
            this.handler = exceptionHandler;
        }

        @Override
        public void setSocketFactory(SocketFactory socketFactory) {
            this.factory = socketFactory;
        }
    }

    private TestSocketAppender appender;

    @Before
    public void setUp() {
        appender = new TestSocketAppender();
        // a minimal but valid configuration
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------
     *  Property getters / setters
     * -------------------------------------------------------------- */

    @Test
    public void remoteHostGetterSetter() {
        assertEquals("localhost", appender.getRemoteHost());
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());
    }

    @Test
    public void portGetterSetter() {
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, appender.getPort());
        appender.setPort(9999);
        assertEquals(9999, appender.getPort());
    }

    @Test
    public void reconnectionDelayGetterSetter() {
        Duration d = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(d);
        assertEquals(d, appender.getReconnectionDelay());
    }

    @Test
    public void queueSizeGetterSetter() {
        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());
    }

    @Test
    public void eventDelayLimitGetterSetter() {
        Duration d = Duration.buildByMilliseconds(250);
        appender.setEventDelayLimit(d);
        assertEquals(d, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------
     *  Lifecycle: start / stop
     * -------------------------------------------------------------- */

    @Test
    public void startCreatesDequeAndTask() throws Exception {
        assertFalse(appender.isStarted());

        appender.start();

        assertTrue(appender.isStarted());

        // deque must be created with the default size
        BlockingDeque<String> deque = appender.getDeque();
        assertNotNull(deque);
        assertEquals(AbstractSocketAppender.DEFAULT_QUEUE_SIZE, deque.remainingCapacity()
                + deque.size());

        // the background task must be non‑null and not cancelled immediately
        Future<?> task = appender.getTask();
        assertNotNull(task);
        assertFalse(task.isCancelled());
    }

    @Test
    public void stopClosesSocketAndCancelsTask() throws Exception {
        // start first so that a task exists
        appender.start();

        // manually inject a dummy socket to verify it gets closed
        Socket dummy = new Socket(); // not connected – closeQuietly will just ignore
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, dummy);
        assertSame(dummy, appender.getSocket());

        appender.stop();

        // after stop the socket reference must be cleared (set to null)
        assertNull(appender.getSocket());

        // the task must be cancelled
        Future<?> task = appender.getTask();
        assertTrue(task.isCancelled());

        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------
     *  Append behaviour
     * -------------------------------------------------------------- */

    @Test
    public void appendEnqueuesEventWhenSpaceAvailable() throws Exception {
        appender.setQueueSize(2);
        appender.start();

        appender.doAppend("first");
        appender.doAppend("second");

        BlockingDeque<String> deque = appender.getDeque();
        assertEquals(2, deque.size());
        assertTrue(deque.contains("first"));
        assertTrue(deque.contains("second"));
    }

    @Test
    public void appendDropsEventWhenQueueFullAndTimeoutExpires() throws Exception {
        // Very small queue, tiny timeout – the second offer should time‑out.
        appender.setQueueSize(1);
        appender.setEventDelayLimit(Duration.buildByMilliseconds(1));
        appender.start();

        // first event occupies the only slot
        appender.doAppend("first");
        assertEquals(1, appender.getDeque().size());

        // second event should be dropped (offer returns false after 1 ms)
        appender.doAppend("second");
        assertEquals(1, appender.getDeque().size());
        assertFalse(appender.getDeque().contains("second"));
    }

    /* --------------------------------------------------------------
     *  Exception handling
     * -------------------------------------------------------------- */

    @Test
    public void connectionFailedHandlesConnectExceptionGracefully() {
        // The method only logs; we verify that it does not throw.
        DummyConnector dummy = new DummyConnector();
        ConnectException ce = new ConnectException("refused");
        // no assertion on log output – the absence of an exception is sufficient.
        appender.connectionFailed(dummy, ce);
    }

    @Test
    public void connectionFailedHandlesInterruptedExceptionGracefully() {
        DummyConnector dummy = new DummyConnector();
        InterruptedException ie = new InterruptedException("interrupted");
        appender.connectionFailed(dummy, ie);
    }

    @Test
    public void connectionFailedHandlesOtherExceptionsGracefully() {
        DummyConnector dummy = new DummyConnector();
        IOException ioe = new IOException("generic I/O error");
        appender.connectionFailed(dummy, ioe);
    }
}
