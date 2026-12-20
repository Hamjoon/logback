package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.layout.LayoutBase;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_stop_2_SBTest {

    /**
     * Tests the {@link AbstractSocketAppender#stop()} method.
     *
     * <p>Two scenarios are verified in a single test method:
     * <ol>
     *   <li>If the appender has not been started, {@code stop()} returns early and does not
     *       attempt to close the socket or cancel the task.</li>
     *   <li>If the appender is started, {@code stop()} closes the socket, cancels the task,
     *       and finally marks the appender as stopped.</li>
     * </ol>
     */
    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify early‑return behaviour when the appender is NOT started.
        // -----------------------------------------------------------------
        TestSocketAppender notStartedAppender = new TestSocketAppender();
        Socket mockSocket1 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask1 = (Future<Object>) Mockito.mock(Future.class);

        // inject mocks via reflection
        setField(notStartedAppender, "socket", mockSocket1);
        setField(notStartedAppender, "task", mockTask1);

        // call stop() without having called start()
        notStartedAppender.stop();

        // verify that neither close() nor cancel() were invoked
        Mockito.verifyNoInteractions(mockSocket1);
        Mockito.verifyNoInteractions(mockTask1);
        assertThat("Appender should still be not started", notStartedAppender.isStarted(), is(false));

        // -----------------------------------------------------------------
        // 2. Verify normal stop behaviour when the appender IS started.
        // -----------------------------------------------------------------
        TestSocketAppender startedAppender = new TestSocketAppender();
        Socket mockSocket2 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask2 = (Future<Object>) Mockito.mock(Future.class);

        // inject mocks
        setField(startedAppender, "socket", mockSocket2);
        setField(startedAppender, "task", mockTask2);

        // start the appender – AppenderBase.start() will set the started flag
        startedAppender.start();
        assertTrue("Appender should be started before stop()", startedAppender.isStarted());

        // now stop it
        startedAppender.stop();

        // verify that the socket was closed (CloseUtil.closeQuietly delegates to close())
        Mockito.verify(mockSocket2, Mockito.times(1)).close();

        // verify that the task was cancelled with mayInterruptIfRunning = true
        Mockito.verify(mockTask2, Mockito.times(1)).cancel(true);

        // after stop the appender must be marked as not started
        assertThat("Appender should be stopped after stop()", startedAppender.isStarted(), is(false));
    }

    /**
     * Helper to set a protected field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} required for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test
        }

        @Override
        public void start() {
            // Prevent any real networking logic – just invoke the superclass start()
            super.start();
        }

        @Override
        protected void startInternal() {
            // No‑op – we don't want the real start logic to run
        }

        @Override
        protected void stopInternal() {
            // No‑op – we only care about the behaviour in AbstractSocketAppender.stop()
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public void setRemoteHost(String remoteHost) {
            // No‑op
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public void setPort(int port) {
            // No‑op
        }

        @Override
        public Duration getReconnectionDelay() {
            return Duration.buildByMilliseconds(0);
        }

        @Override
        public void setReconnectionDelay(Duration delay) {
            // No‑op
        }

        @Override
        public boolean isIncludeCallerData() {
            return false;
        }

        @Override
        public void setIncludeCallerData(boolean includeCallerData) {
            // No‑op
        }

        @Override
        public Encoder<Object> getEncoder() {
            return null;
        }

        @Override
        public void setEncoder(Encoder<Object> encoder) {
            // No‑op
        }

        @Override
        public LayoutBase<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(LayoutBase<Object> layout) {
            // No‑op
        }
    }
}
