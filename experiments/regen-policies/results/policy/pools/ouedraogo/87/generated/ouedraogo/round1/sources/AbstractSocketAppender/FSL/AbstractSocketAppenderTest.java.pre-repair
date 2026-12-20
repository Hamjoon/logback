package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class AbstractSocketAppenderTest {

    /*** --------------------------------------------------------------------
     *  Helper concrete subclass that records messages added via the
     *  ContextAwareBase API (addInfo / addWarn / addError) and provides
     *  minimal implementations of the abstract methods.
     *  -------------------------------------------------------------------*/
    private static class TestableSocketAppender extends AbstractSocketAppender<String> {

        private final List<String> infos;
        private final List<String> warns;
        private final List<String> errors;

        TestableSocketAppender(List<String> infos, List<String> warns, List<String> errors,
                               QueueFactory queueFactory, ObjectWriterFactory writerFactory) {
            super(queueFactory, writerFactory);
            this.infos = infos;
            this.warns = warns;
            this.errors = errors;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return event -> event; // the event itself is already Serializable (String)
        }

        /* Capture messages from the super‑class */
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

        /* Expose the internally created deque for assertions (via reflection). */
        BlockingDeque<String> getDeque() {
            return (BlockingDeque<String>) getField(this, "deque");
        }

        /** Utility to read a private field via reflection. */
        private static Object getField(Object target, String name) {
            try {
                java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /*** --------------------------------------------------------------------
     *  Dummy SocketConnector that never establishes a connection.
     *  -------------------------------------------------------------------*/
    private static class DummyConnector implements SocketConnector {

        private ExceptionHandler handler;
        private SocketFactory factory;

        @Override
        public Socket call() {
            // Simulate “no socket available”. The start‑up thread will therefore
            // exit the while‑loop immediately.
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

    /*** --------------------------------------------------------------------
     *  Subclass that overrides newConnector to return our DummyConnector.
     *  -------------------------------------------------------------------*/
    private static class AppenderWithDummyConnector extends TestableSocketAppender {
        AppenderWithDummyConnector(List<String> infos, List<String> warns, List<String> errors,
                                   QueueFactory qf, ObjectWriterFactory owf) {
            super(infos, warns, errors, qf, owf);
        }

        @Override
        protected SocketConnector newConnector(InetAddress address, int port,
                                               long initialDelay, long retryDelay) {
            return new DummyConnector();
        }
    }

    private Context context;
    private List<String> infos;
    private List<String> warns;
    private List<String> errors;
    private AppenderWithDummyConnector appender;

    @Before
    public void setUp() {
        context = new ContextBase(); // concrete Context implementation shipped with logback
        infos = new java.util.ArrayList<>();
        warns = new java.util.ArrayList<>();
        errors = new java.util.ArrayList<>();

        // Use the real factories – they will never be exercised because the
        // dummy connector never creates a real socket.
        QueueFactory qf = new QueueFactory();
        ObjectWriterFactory owf = new ObjectWriterFactory();

        appender = new AppenderWithDummyConnector(infos, warns, errors, qf, owf);
        appender.setContext(context);
        // sane defaults
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /*** --------------------------------------------------------------------
     *  1. Verify getters / setters work as expected.
     *  -------------------------------------------------------------------*/
    @Test
    public void testPropertyAccessors() {
        appender.setRemoteHost("myhost");
        assertEquals("myhost", appender.getRemoteHost());

        appender.setPort(1234);
        assertEquals(1234, appender.getPort());

        Duration d = new Duration(999);
        appender.setReconnectionDelay(d);
        assertSame(d, appender.getReconnectionDelay());

        appender.setQueueSize(77);
        assertEquals(77, appender.getQueueSize());

        Duration ev = new Duration(555);
        appender.setEventDelayLimit(ev);
        assertSame(ev, appender.getEventDelayLimit());
    }

    /*** --------------------------------------------------------------------
     *  2. Successful start – no validation errors, dummy connector used.
     *  -------------------------------------------------------------------*/
    @Test
    public void testStartSuccess() throws Exception {
        appender.setQueueSize(2);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // No errors or warnings should have been recorded.
        assertTrue(errors.isEmpty());
        assertTrue(warns.isEmpty());

        // The background task should have completed quickly because the
        // DummyConnector returns null.
        Future<?> task = (Future<?>) getField(appender, "task");
        assertTrue(task.isDone());

        // Verify that the deque was created with the requested capacity.
        BlockingDeque<String> deque = appender.getDeque();
        assertNotNull(deque);
        assertEquals(2, deque.remainingCapacity() + deque.size());
    }

    /*** --------------------------------------------------------------------
     *  3. Start fails when remoteHost is not set.
     *  -------------------------------------------------------------------*/
    @Test
    public void testStartWithoutRemoteHost() {
        appender.setRemoteHost(null); // clear host
        appender.start();

        assertFalse(appender.isStarted());
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).contains("No remote host was configured"));
    }

    /*** --------------------------------------------------------------------
     *  4. Start fails when port is non‑positive.
     *  -------------------------------------------------------------------*/
    @Test
    public void testStartWithInvalidPort() {
        appender.setPort(0);
        appender.start();

        assertFalse(appender.isStarted());
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).contains("No port was configured"));
    }

    /*** --------------------------------------------------------------------
     *  5. Append when queue has space – event should be stored.
     *  -------------------------------------------------------------------*/
    @Test
    public void testAppendWhenQueueHasSpace() throws Exception {
        appender.setQueueSize(2);
        appender.start();

        appender.append("first-event");

        BlockingDeque<String> deque = appender.getDeque();
        assertEquals(1, deque.size());
        assertEquals("first-event", deque.peekFirst());
        // No info about dropping should have been logged.
        assertTrue(infos.isEmpty());
    }

    /*** --------------------------------------------------------------------
     *  6. Append when queue is full – event is dropped and an info message
     *     is recorded.
     *  -------------------------------------------------------------------*/
    @Test
    public void testAppendWhenQueueIsFullDropsEvent() throws Exception {
        // Queue size 1 makes the second offer block and eventually fail.
        appender.setQueueSize(1);
        // Reduce the timeout to make the test run fast.
        appender.setEventDelayLimit(new Duration(10));
        appender.start();

        // First event fills the queue.
        appender.append("event-1");
        // Second event should be rejected after the timeout.
        appender.append("event-2");

        BlockingDeque<String> deque = appender.getDeque();
        assertEquals(1, deque.size());
        assertEquals("event-1", deque.peekFirst());

        // An info message about dropping the second event must be present.
        assertFalse(infos.isEmpty());
        boolean found = infos.stream().anyMatch(s -> s.contains("Dropping event due to timeout limit"));
        assertTrue("Expected drop‑message not found", found);
    }

    /*** --------------------------------------------------------------------
     *  7. Verify connectionFailed handling for the three exception categories.
     *  -------------------------------------------------------------------*/
    @Test
    public void testConnectionFailedHandling() {
        // 7a – InterruptedException
        appender.connectionFailed(new DummyConnector(), new InterruptedException("interrupted"));
        assertTrue(infos.stream().anyMatch(m -> m.contains("connector interrupted")));

        // 7b – ConnectException
        appender.connectionFailed(new DummyConnector(), new ConnectException("refused"));
        assertTrue(infos.stream().anyMatch(m -> m.contains("connection refused")));

        // 7c – generic exception
        RuntimeException rex = new RuntimeException("boom");
        appender.connectionFailed(new DummyConnector(), rex);
        assertTrue(infos.stream().anyMatch(m -> m.contains("boom")));
    }

    /*** --------------------------------------------------------------------
     *  Helper to read private fields via reflection (used for the task check).
     *  -------------------------------------------------------------------*/
    private static Object getField(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
