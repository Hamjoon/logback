package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.InetAddress;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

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
        Mockito.verify(deque, Mockito.never())
                .offer(anyString(), anyLong(), any(TimeUnit.class));
        assertNull(appender.getInfo());
        assertNull(appender.getError());

        // --------------------------------------------------------------------
        // 2) When started and the offer times‑out (returns false), an info
        //    message must be recorded.
        // --------------------------------------------------------------------
        appender.start(); // now the appender is started
        Mockito.reset(deque);
        Mockito.when(deque.offer(anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(false);
        appender.append("msg2");
        Mockito.verify(deque).offer(eq("msg2"), anyLong(), eq(TimeUnit.MILLISECONDS));
        assertThat(appender.getInfo(),
                containsString("Dropping event due to timeout limit"));
        assertNull(appender.getError());

        // --------------------------------------------------------------------
        // 3) When the offer throws InterruptedException, an error must be recorded.
        // --------------------------------------------------------------------
        Mockito.reset(deque);
        Mockito.when(deque.offer(anyString(), anyLong(), any(TimeUnit.class)))
                .thenThrow(new InterruptedException("test interruption"));
        appender.append("msg3");
        Mockito.verify(deque).offer(eq("msg3"), anyLong(), eq(TimeUnit.MILLISECONDS));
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
        protected void addInfo(String msg) {
            this.info = msg;
        }

        // capture error messages
        @Override
        protected void addError(String msg, Throwable t) {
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
    }
}
