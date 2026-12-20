package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

public class AbstractSocketAppender_append_3_SBDTest {

    /**
     * Concrete subclass that exposes the protected fields of {@link AbstractSocketAppender}
     * and captures calls to {@code addInfo}/{@code addError} for verification.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {
        private String infoMessage;
        private String errorMessage;
        private Throwable errorThrowable;

        TestAppender(BlockingDeque<String> deque, Duration delay) {
            // The fields in AbstractSocketAppender are private, so we set them via reflection.
            try {
                java.lang.reflect.Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
                dequeField.setAccessible(true);
                dequeField.set(this, deque);

                java.lang.reflect.Field delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
                delayField.setAccessible(true);
                delayField.set(this, delay);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // AbstractSocketAppender requires a few abstract members – we provide
        // harmless dummy implementations because the socket is never used in
        // these tests.
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected PatternLayoutEncoder<String> getPST() {
            // Not used in these tests.
            return null;
        }

        // -----------------------------------------------------------------
        // Capture status messages instead of sending them to Logback's
        // StatusManager.
        // -----------------------------------------------------------------
        @Override
        public void addInfo(String msg) {
            this.infoMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }

        // Accessors for the captured messages
        String getInfoMessage() {
            return infoMessage;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        Throwable getErrorThrowable() {
            return errorThrowable;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------
        // 1. When the appender is NOT started, append must ignore the event.
        // --------------------------------------------------------------
        BlockingDeque<String> dequeNotStarted = new LinkedBlockingDeque<>();
        TestAppender notStartedAppender = new TestAppender(dequeNotStarted,
                Duration.buildByMilliseconds(100));
        notStartedAppender.append("ignored");
        assertTrue("Deque must stay empty when appender is not started", dequeNotStarted.isEmpty());

        // --------------------------------------------------------------
        // 2. Normal path – appender started, event offered successfully.
        // --------------------------------------------------------------
        BlockingDeque<String> dequeSuccess = new LinkedBlockingDeque<>();
        TestAppender successAppender = new TestAppender(dequeSuccess,
                Duration.buildByMilliseconds(100));
        successAppender.start();                     // marks the appender as started
        successAppender.append("hello");
        assertEquals("Deque must contain the appended event", 1, dequeSuccess.size());
        assertEquals("hello", dequeSuccess.peek());

        // --------------------------------------------------------------
        // 3. Offer times‑out – the appender should log an INFO message.
        // --------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingDeque<String> mockDequeTimeout = (BlockingDeque<String>) Mockito.mock(BlockingDeque.class);
        Mockito.when(mockDequeTimeout.offer(eq("timeout-event"),
                anyLong(),
                eq(TimeUnit.MILLISECONDS))).thenReturn(false);

        TestAppender timeoutAppender = new TestAppender(mockDequeTimeout,
                Duration.buildByMilliseconds(50));
        timeoutAppender.start();
        timeoutAppender.append("timeout-event");

        assertThat("Appender must log a dropping‑event info message",
                timeoutAppender.getInfoMessage(),
                containsString("Dropping event due to timeout limit"));
        assertNull("No error must be recorded for a timeout", timeoutAppender.getErrorMessage());

        // --------------------------------------------------------------
        // 4. InterruptedException while offering – the appender should log an ERROR.
        // --------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingDeque<String> mockDequeInterrupted = (BlockingDeque<String>) Mockito.mock(BlockingDeque.class);
        Mockito.when(mockDequeInterrupted.offer(anyString(),
                anyLong(),
                eq(TimeUnit.MILLISECONDS))).thenThrow(new InterruptedException("simulated interrupt"));

        TestAppender interruptedAppender = new TestAppender(mockDequeInterrupted,
                Duration.buildByMilliseconds(50));
        interruptedAppender.start();
        interruptedAppender.append("event-causing-interrupt");

        assertThat("Appender must log an error about interruption",
                interruptedAppender.getErrorMessage(),
                containsString("Interrupted while appending event to SocketAppender"));
        assertTrue("The recorded throwable must be an InterruptedException",
                interruptedAppender.getErrorThrowable() instanceof InterruptedException);
    }
}
