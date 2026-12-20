package ch.qos.logback.core.net;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractSocketAppender}.
 *
 * The tests use a concrete subclass {@link TestStringSocketAppender}
 * that provides minimal implementations of the abstract methods and
 * overrides logging callbacks (addInfo / addWarn / addError) so that
 * messages can be inspected.
 *
 * No external network resources are used – a fake {@link SocketConnector}
 * implementation returns {@code null} sockets, preventing any real
 * connection attempts.
 */
public class AbstractSocketAppenderTest {

    /** Simple concrete appender for testing String events. */
    private static class TestStringSocketAppender extends AbstractSocketAppender<String> {

        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        TestStringSocketAppender() {
            super();
        }

        /** Record informational messages instead of delegating to the real Context. */
        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " : " + ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex);
        }

        /** No post‑processing needed for the test. */
        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        /** Transform the String event into a Serializable (String itself). */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public java.io.Serializable transform(String event) {
                    return event;
                }
            };
        }

        /** Replace the default connector with a fake one that never creates a socket. */
        @Override
        protected SocketConnector newConnector(java.net.InetAddress address,
                                               int port,
                                               long initialDelay,
                                               long retryDelay) {
            return new SocketConnector() {
                @Override
                public Socket call() {
                    // Simulate “no connection possible”.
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

        /** Helper methods to expose logged messages for assertions. */
        List<String> getInfos()   { return infos; }
        List<String> getWarns()   { return warns; }
        List<String> getErrors()  { return errors; }
    }

    private TestStringSocketAppender appender;

    @Before
    public void setUp() {
        appender = new TestStringSocketAppender();
        // Provide a minimal Context that supplies an ExecutorService.
        appender.setContext(new MinimalContext());
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to clean up the worker thread.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (including signatures) defined in
     *     {@link AbstractSocketAppender}.
     *  --------------------------------------------------------------------
     *
     *  public void setRemoteHost(String host)
     *  public String getRemoteHost()
     *  public void setPort(int port)
     *  public int getPort()
     *  public void setReconnectionDelay(Duration delay)
     *  public Duration getReconnectionDelay()
     *  public void setQueueSize(int queueSize)
     *  public int getQueueSize()
     *  public void setEventDelayLimit(Duration eventDelayLimit)
     *  public Duration getEventDelayLimit()
     *  public void start()
     *  public void stop()
     *  public void connectionFailed(SocketConnector connector, Exception ex)
     * -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  2. Basic test cases for each public method.
     *  -------------------------------------------------------------------- */

    @Test
    public void testRemoteHostGetterSetter() {
        appender.setRemoteHost("localhost");
        assertEquals("localhost", appender.getRemoteHost());
    }

    @Test
    public void testPortGetterSetter() {
        appender.setPort(1234);
        assertEquals(1234, appender.getPort());
    }

    @Test
    public void testReconnectionDelayGetterSetter() {
        Duration d = new Duration(5000);
        appender.setReconnectionDelay(d);
        assertSame(d, appender.getReconnectionDelay());
    }

    @Test
    public void testQueueSizeGetterSetter() {
        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());
    }

    @Test
    public void testEventDelayLimitGetterSetter() {
        Duration d = new Duration(250);
        appender.setEventDelayLimit(d);
        assertSame(d, appender.getEventDelayLimit());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests.
     *
     *  a) start() without configuring remote host should not start the
     *     appender and must log an error.
     *  b) start() with an invalid port (<=0) must also fail.
     *  c) append() when the appender is not started must silently ignore
     *     the event.
     *  d) append() when the internal queue is full and the eventDelayLimit
     *     expires must drop the event (queue size stays unchanged).
     *  e) connectionFailed() must produce different log messages for
     *     InterruptedException, ConnectException and a generic exception.
     * -------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenRemoteHostMissing() {
        // Do NOT set remote host.
        appender.setPort(4560); // valid port
        appender.start();

        assertFalse("Appender must not be started when remoteHost is missing", appender.isStarted());
        assertTrue("An error about missing remote host should be logged",
                appender.getErrors().stream().anyMatch(msg -> msg.contains("No remote host")));
    }

    @Test
    public void testStartFailsWhenPortInvalid() {
        appender.setRemoteHost("localhost");
        appender.setPort(0); // invalid port
        appender.start();

        assertFalse(appender.isStarted());
        assertTrue(appender.getErrors().stream().anyMatch(msg -> msg.contains("No port")));
    }

    @Test
    public void testAppendIgnoredWhenNotStarted() throws Exception {
        // Prepare a deque manually (normally created in start()).
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, new java.util.concurrent.LinkedBlockingDeque<String>(10));

        appender.append("test-event"); // appender not started – should be ignored

        // The deque must still be empty.
        java.util.Deque<?> deque = (java.util.Deque<?>) dequeField.get(appender);
        assertEquals(0, deque.size());
    }

    @Test
    public void testAppendDropsEventWhenQueueFull() throws Exception {
        // Configure a tiny queue and a zero‑delay timeout so that offer fails immediately.
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.setQueueSize(1);
        appender.setEventDelayLimit(new Duration(0)); // no waiting

        appender.start();
        assertTrue(appender.isStarted());

        // Fill the queue with one element.
        appender.append("first-event");

        // Now the queue is full; the next event should be dropped.
        appender.append("second-event");

        // Using reflection we can inspect the internal deque size.
        java.lang.reflect.Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        java.util.Deque<?> deque = (java.util.Deque<?>) dequeField.get(appender);
        assertEquals("Queue must contain exactly one element", 1, deque.size());

        // Verify that an informational message about dropping the event was logged.
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("Dropping event due to timeout limit")));
    }

    @Test
    public void testConnectionFailedHandlesInterruptedException() {
        Exception ex = new InterruptedException("interrupted");
        appender.connectionFailed(null, ex);
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("connector interrupted")));
    }

    @Test
    public void testConnectionFailedHandlesConnectException() {
        Exception ex = new java.net.ConnectException("refused");
        appender.connectionFailed(null, ex);
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("connection refused")));
    }

    @Test
    public void testConnectionFailedHandlesGenericException() {
        Exception ex = new RuntimeException("boom");
        appender.connectionFailed(null, ex);
        assertTrue(appender.getInfos().stream()
                .anyMatch(m -> m.contains("boom"))); // message should contain the exception's toString()
    }

    /** --------------------------------------------------------------------
     *  4. Additional sanity test – stop() should cancel the background task.
     *  -------------------------------------------------------------------- */

    @Test
    public void testStopCancelsTask() throws Exception {
        // Configure a valid host so that start() succeeds.
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        appender.start();

        assertTrue(appender.isStarted());

        // Use reflection to obtain the Future task.
        java.lang.reflect.Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        Future<?> task = (Future<?>) taskField.get(appender);
        assertNotNull(task);
        assertFalse(task.isCancelled());

        appender.stop();

        assertTrue(task.isCancelled() || task.isDone());
    }

    /** --------------------------------------------------------------------
     *  Minimal Context implementation required by AppenderBase.
     *  -------------------------------------------------------------------- */
    private static class MinimalContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override
        public String getName() { return "minimal"; }

        @Override
        public void setName(String name) { /* no‑op */ }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { executor.shutdownNow(); }

        @Override
        public boolean isStarted() { return true; }

        @Override
        public void addStatus(Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addListener(ch.qos.logback.core.spi.ContextAware contextAware) { /* no‑op */ }

        @Override
        public void removeListener(ch.qos.logback.core.spi.ContextAware contextAware) { /* no‑op */ }

        @Override
        public java.util.List<Status> getStatusManager() { return java.util.Collections.emptyList(); }

        @Override
        public StatusManager getStatusManager() { return null; }

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        // All other Context methods are irrelevant for these tests and are left as no‑ops.
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addObject(String key, Object value) {}
        @Override public java.util.Set<String> getObjectKeys() { return java.util.Collections.emptySet(); }
        @Override public java.util.Map<String, Object> getCopyOfObjectMap() { return java.util.Collections.emptyMap(); }
    }
}
