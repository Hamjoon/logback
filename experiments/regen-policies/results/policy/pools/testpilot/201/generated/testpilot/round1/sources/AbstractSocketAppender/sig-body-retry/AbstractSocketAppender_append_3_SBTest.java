package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.InetAddress;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1) When the appender is NOT started, append must do nothing.
        // --------------------------------------------------------------------
        BlockingDeque<String> deque = Mockito.mock(BlockingDeque.class);
        TestAppender appender = new TestAppender(deque);
        // appender is NOT started here
        appender.append("msg1");
        verify(deque, never())
                .offer(anyString(), anyLong(), ArgumentMatchers.<TimeUnit>any());
        assertNull(appender.getInfo());
        assertNull(appender.getError());

        // --------------------------------------------------------------------
        // 2) When started and the offer times‑out (returns false), an info
        //    message must be recorded.
        // --------------------------------------------------------------------
        appender.start(); // now the appender is started
        reset(deque);
        when(deque.offer(anyString(), anyLong(), ArgumentMatchers.<TimeUnit>any()))
                .thenReturn(false);
        appender.append("msg2");
        verify(deque).offer(eq("msg2"), anyLong(), eq(TimeUnit.MILLISECONDS));
        assertThat(appender.getInfo(),
                containsString("Dropping event due to timeout limit"));
        assertNull(appender.getError());

        // --------------------------------------------------------------------
        // 3) When the offer throws InterruptedException, an error must be recorded.
        // --------------------------------------------------------------------
        reset(deque);
        when(deque.offer(anyString(), anyLong(), ArgumentMatchers.<TimeUnit>any()))
                .thenThrow(new InterruptedException("test interruption"));
        appender.append("msg3");
        verify(deque).offer(eq("msg3"), anyLong(), eq(TimeUnit.MILLISECONDS));
        assertThat(appender.getError(),
                containsString("Interrupted while appending event to SocketAppender"));
    }

    // ------------------------------------------------------------------------
    // Minimal concrete implementation of AbstractSocketAppender for testing.
    // ------------------------------------------------------------------------
    private static class TestAppender extends AbstractSocketAppender<String> {
        private String info;
        private String error;

        TestAppender(BlockingDeque<String> deque) {
            // the protected field 'deque' is declared in AbstractSocketAppender
            this.deque = deque;
            // use a non‑zero delay to make the timeout path reachable if needed
            this.eventDelayLimit = Duration.buildByMilliseconds(100);
        }

        // capture info messages
        @Override
        public void addInfo(String msg) {
            this.info = msg;
        }

        // capture error messages
        @Override
        public void addError(String msg, Throwable t) {
            this.error = msg + ": " + t.getMessage();
        }

        String getInfo() {
            return info;
        }

        String getError() {
            return error;
        }

        // --------------------------------------------------------------------
        // Stub abstract methods – they are never exercised by the test.
        // --------------------------------------------------------------------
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
        public int getRemotePort() {
            return 0;
        }

        @Override
        public OutputStream getOutputStream() {
            return null;
        }

        // Abstract method introduced in newer Logback versions.
        @Override
        public PatternLayoutEncoderBase<String> getPST() {
            return null;
        }
    }
}
