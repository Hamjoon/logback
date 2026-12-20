package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Before;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingDeque;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractSocketAppender}.  The tests use a concrete
 * subclass that provides minimal implementations of the abstract methods and
 * overrides behaviour that would otherwise require real network resources.
 */
public class AbstractSocketAppenderTest {

    /** Simple serializable event used in the tests. */
    private static class TestEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        final String msg;
        TestEvent(String msg) { this.msg = msg; }
        @Override public String toString() { return "TestEvent[" + msg + "]"; }
    }

    /**
     * Concrete implementation of {@link AbstractSocketAppender} for testing.
     * It overrides {@code start()} so that no background thread or socket
     * handling is performed.  It also records calls to {@code addInfo}
     * for later verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<TestEvent> {

        private final List<String> infoMessages = new ArrayList<>();

        TestSocketAppender() {
            super(); // uses the default QueueFactory/ObjectWriterFactory
        }

        /** Capture info messages instead of delegating to the Context. */
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " : " + ex);
        }

        /** Expose captured info messages for assertions. */
        List<String> getInfoMessages() {
            return infoMessages;
        }

        /** No‑op post‑process. */
        @Override
        protected void postProcessEvent(TestEvent event) {
            // nothing to do for the test
        }

        /** Simple transformer that returns the event itself (it is already Serializable). */
        @Override
        protected PreSerializationTransformer<TestEvent> getPST() {
            return new PreSerializationTransformer<TestEvent>() {
                @Override
                public Serializable transform(TestEvent event) {
                    return event;
                }
            };
        }

        /**
         * Override start to avoid network/ threading work.
         * We only need the appender to be marked as started.
         */
        @Override
        public void start() {
            // initialise the deque according to the current queueSize
            try {
                Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
                dequeField.setAccessible(true);
                int size = getQueueSize();
                dequeField.set(this, new LinkedBlockingDeque<TestEvent>(size));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            // Mark the appender as started without invoking the heavy logic in the
            // original start() implementation.
            super.start();
        }
    }

    private TestSocketAppender appender;

    @Before
    public void setUp() {
        appender = new TestSocketAppender();
        // reasonable defaults for the tests
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
    }

    /** Helper to retrieve the private deque via reflection. */
    @SuppressWarnings("unchecked")
    private LinkedBlockingDeque<TestEvent> getDeque() throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("deque");
        f.setAccessible(true);
        return (LinkedBlockingDeque<TestEvent>) f.get(appender);
    }

    /* --------------------------------------------------------------------- */
    /*  Public getter / setter tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoteHostGetterSetter() {
        appender.setRemoteHost("myhost.example.com");
        assertEquals("myhost.example.com", appender.getRemoteHost());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testReconnectionDelayGetterSetter() {
        Duration d = new Duration(9999);
        appender.setReconnectionDelay(d);
        assertSame(d, appender.getReconnectionDelay());
    }

    @Test
    public void testQueueSizeGetterSetter() {
        appender.setQueueSize(256);
        assertEquals(256, appender.getQueueSize());
    }

    @Test
    public void testEventDelayLimitGetterSetter() {
        Duration d = new Duration(250);
        appender.setEventDelayLimit(d);
        assertSame(d, appender.getEventDelayLimit());
    }

    /* --------------------------------------------------------------------- */
    /*  append() behaviour tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendEnqueuesWhenSpaceAvailable() throws Exception {
        appender.setQueueSize(2);
        appender.start();                       // marks appender as started and creates deque
        TestEvent e = new TestEvent("first");
        appender.append(e);
        LinkedBlockingDeque<TestEvent> deque = getDeque();
        assertEquals(1, deque.size());
        assertSame(e, deque.peekFirst());
    }

    @Test
    public void testAppendDropsWhenQueueFullAndTimeoutExpires() throws Exception {
        // queue size 1, very small delay so the offer() will time‑out quickly
        appender.setQueueSize(1);
        appender.setEventDelayLimit(new Duration(10)); // 10 ms
        appender.start();

        // Fill the queue
        TestEvent first = new TestEvent("first");
        appender.append(first);
        LinkedBlockingDeque<TestEvent> deque = getDeque();
        assertEquals(1, deque.size());

        // Attempt to add a second event – it should be dropped
        TestEvent second = new TestEvent("second");
        appender.append(second);

        // The original element must still be present, size stays 1
        assertEquals(1, deque.size());
        assertSame(first, deque.peekFirst());

        // Verify that an info message about dropping was logged
        List<String> infos = appender.getInfoMessages();
        boolean found = infos.stream().anyMatch(m -> m.contains("Dropping event due to timeout limit"));
        assertTrue("Expected a dropping‑event info message", found);
    }

    @Test
    public void testAppendIgnoresNullEventOrWhenNotStarted() throws Exception {
        // appender not started – append should be a no‑op
        appender.append(new TestEvent("ignored"));
        assertTrue(getDeque().isEmpty());

        // start the appender and pass a null event
        appender.start();
        appender.append(null);
        assertTrue(getDeque().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  connectionFailed() edge‑case tests                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConnectionFailedHandlesInterruptedException() {
        appender.connectionFailed(null, new InterruptedException("test"));
        List<String> msgs = appender.getInfoMessages();
        assertTrue(msgs.stream().anyMatch(m -> m.contains("connector interrupted")));
    }

    @Test
    public void testConnectionFailedHandlesConnectException() {
        appender.setRemoteHost("host");
        appender.setPort(1234);
        // peerId is built during start(); we force start to initialise it
        appender.start();

        appender.connectionFailed(null, new ConnectException("refused"));
        List<String> msgs = appender.getInfoMessages();
        String expected = "remote peer host:1234: connection refused";
        assertTrue("Expected message about connection refused",
                msgs.stream().anyMatch(m -> m.contains(expected)));
    }

    @Test
    public void testConnectionFailedHandlesOtherExceptions() {
        Exception other = new RuntimeException("boom");
        appender.setRemoteHost("hostX");
        appender.setPort(7777);
        appender.start();

        appender.connectionFailed(null, other);
        List<String> msgs = appender.getInfoMessages();
        String expected = "remote peer hostX:7777: java.lang.RuntimeException: boom";
        assertTrue("Expected generic exception message",
                msgs.stream().anyMatch(m -> m.contains(expected)));
    }
}
