package ch.qos.logback.core.net;
import ch.qos.logback.core.AppenderBase;


import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.ConnectException;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractSocketAppender}.
 *
 * The tests use a concrete subclass {@link TestStringSocketAppender} that
 * provides trivial implementations for the abstract methods.
 *
 * Only the public API of {@code AbstractSocketAppender} is exercised – no
 * network communication is performed.
 */
public class AbstractSocketAppenderTest {

    /* -------------------------------------------------------------
     *  Concrete test subclass
     * ------------------------------------------------------------- */
    private static class TestStringSocketAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst = new PreSerializationTransformer<String>() {
            @Override
            public Serializable transform(String event) {
                // For the test the event itself is serializable
                return event;
            }
        };

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** expose the protected {@code append} method for testing */
        public void exposeAppend(String event) {
            super.append(event);
        }
    }

    /* -------------------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------------------- */

    /** set a private field via reflection */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** get a private field via reflection */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** force the appender into a started state without invoking the real start() */
    private static void forceStart(TestStringSocketAppender appender) throws Exception {
        // initialise a deque (size 10) and mark the appender as started
        setPrivateField(appender, "deque", new LinkedBlockingDeque<String>(10));
        // the 'started' flag lives in AppenderBase – it is called "started"
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);
    }

    /* -------------------------------------------------------------
     *  1. Getter / Setter tests
     * ------------------------------------------------------------- */

    @Test
    public void testRemoteHostGetterSetter() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("myhost");
        assertEquals("myhost", appender.getRemoteHost());
    }

    @Test
    public void testPortGetterSetter() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setPort(12345);
        assertEquals(12345, appender.getPort());
    }

    @Test
    public void testReconnectionDelayGetterSetter() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        Duration d = new Duration(7777);
        appender.setReconnectionDelay(d);
        assertSame(d, appender.getReconnectionDelay());
    }

    @Test
    public void testQueueSizeGetterSetter() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setQueueSize(77);
        assertEquals(77, appender.getQueueSize());
    }

    @Test
    public void testEventDelayLimitGetterSetter() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        Duration d = new Duration(250);
        appender.setEventDelayLimit(d);
        assertSame(d, appender.getEventDelayLimit());
    }

    /* -------------------------------------------------------------
     *  2. start() validation tests (error paths – no network involved)
     * ------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenRemoteHostMissing() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setPort(4560);               // valid port
        appender.start();                     // remoteHost is null -> error
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenPortInvalid() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(0);                  // illegal port
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenQueueSizeNegative() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(-5);            // illegal size
        appender.start();
        assertFalse(appender.isStarted());
    }

    /* -------------------------------------------------------------
     *  3. append() basic behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testAppendAddsEventWhenStartedAndSpaceAvailable() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        forceStart(appender);                  // make the appender think it is started
        appender.exposeAppend("first");
        @SuppressWarnings("unchecked")
        LinkedBlockingDeque<String> deque = (LinkedBlockingDeque<String>) getPrivateField(appender, "deque");
        assertEquals(1, deque.size());
        assertEquals("first", deque.peekFirst());
    }

    @Test
    public void testAppendDropsEventWhenQueueFullAndZeroDelay() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        // queue size 1, eventDelayLimit = 0 => immediate timeout
        appender.setQueueSize(1);
        appender.setEventDelayLimit(new Duration(0));
        forceStart(appender);

        // fill the queue
        appender.exposeAppend("already there");

        // second event should be dropped
        appender.exposeAppend("dropped");

        @SuppressWarnings("unchecked")
        LinkedBlockingDeque<String> deque = (LinkedBlockingDeque<String>) getPrivateField(appender, "deque");
        assertEquals(1, deque.size());
        assertEquals("already there", deque.peekFirst());
    }

    @Test
    public void testAppendIgnoresNullEvent() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        forceStart(appender);
        appender.exposeAppend(null);          // should be ignored
        @SuppressWarnings("unchecked")
        LinkedBlockingDeque<String> deque = (LinkedBlockingDeque<String>) getPrivateField(appender, "deque");
        assertTrue(deque.isEmpty());
    }

    @Test
    public void testAppendDoesNothingWhenAppenderNotStarted() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        // deliberately *do not* start / forceStart
        appender.exposeAppend("event");
        // deque is still null because start never created it
        assertNull(getPrivateField(appender, "deque"));
    }

    /* -------------------------------------------------------------
     *  4. connectionFailed() edge‑case handling
     * ------------------------------------------------------------- */

    @Test
    public void testConnectionFailedHandlesInterruptedException() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("host");
        appender.setPort(1234);
        // use reflection to set a dummy peerId (otherwise the log message would be null)
        setPrivateField(appender, "peerId", "peerId: ");

        // invoke the method directly
        appender.connectionFailed(null, new InterruptedException("test"));
        // No exception should be thrown – the method only logs; we assert true to silence warnings
        assertTrue(true);
    }

    @Test
    public void testConnectionFailedHandlesConnectException() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("host");
        appender.setPort(1234);
        setPrivateField(appender, "peerId", "peerId: ");

        appender.connectionFailed(null, new ConnectException("refused"));
        assertTrue(true);
    }

    @Test
    public void testConnectionFailedHandlesGenericException() throws Exception {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        appender.setRemoteHost("host");
        appender.setPort(1234);
        setPrivateField(appender, "peerId", "peerId: ");

        appender.connectionFailed(null, new IOException("generic"));
        assertTrue(true);
    }

    /* -------------------------------------------------------------
     *  5. stop() when not started – should be a no‑op
     * ------------------------------------------------------------- */

    @Test
    public void testStopWhenNotStartedDoesNotThrow() {
        TestStringSocketAppender appender = new TestStringSocketAppender();
        // not started at all
        appender.stop();   // must not throw any exception
        assertFalse(appender.isStarted());
    }
}
