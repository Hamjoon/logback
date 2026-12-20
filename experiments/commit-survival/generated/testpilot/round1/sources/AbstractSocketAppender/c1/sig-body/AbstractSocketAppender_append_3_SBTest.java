package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_SBTest {

    /**
     * Concrete subclass exposing the protected {@code append} method and capturing
     * {@code addInfo}/{@code addError} calls for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {
        // expose the deque field for injection
        TestSocketAppender(BlockingDeque<String> deque, Duration delay) {
            this.deque = deque;
            this.eventDelayLimit = delay;
        }

        // capture messages instead of delegating to the real status manager
        String infoMessage = null;
        String errorMessage = null;
        Throwable errorThrowable = null;

        @Override
        protected void addInfo(String msg) {
            this.infoMessage = msg;
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }

        void callAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // common mock and constants
        @SuppressWarnings("unchecked")
        BlockingDeque<String> mockDeque = Mockito.mock(BlockingDeque.class);
        Duration delay = Duration.buildByMilliseconds(100);

        // --------------------------------------------------------------------
        // 1. event == null  (should be ignored, no interaction, no logs)
        // --------------------------------------------------------------------
        TestSocketAppender appender1 = new TestSocketAppender(mockDeque, delay);
        appender1.start();                     // mark as started
        appender1.callAppend(null);            // invoke with null
        Mockito.verify(mockDeque, Mockito.never())
                .offer(Mockito.any(), Mockito.anyLong(), Mockito.any(TimeUnit.class));
        assertNull(appender1.infoMessage);
        assertNull(appender1.errorMessage);

        // --------------------------------------------------------------------
        // 2. appender not started (should be ignored, no interaction, no logs)
        // --------------------------------------------------------------------
        TestSocketAppender appender2 = new TestSocketAppender(mockDeque, delay);
        // deliberately NOT calling start()
        appender2.callAppend("event");
        Mockito.verify(mockDeque, Mockito.never())
                .offer(Mockito.any(), Mockito.anyLong(), Mockito.any(TimeUnit.class));
        assertNull(appender2.infoMessage);
        assertNull(appender2.errorMessage);

        // --------------------------------------------------------------------
        // 3. successful offer (returns true) – no info/error logged
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("good"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenReturn(true);
        TestSocketAppender appender3 = new TestSocketAppender(mockDeque, delay);
        appender3.start();
        appender3.callAppend("good");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("good"), Mockito.eq(delay.getMilliseconds()), Mockito.eq(TimeUnit.MILLISECONDS));
        assertNull(appender3.infoMessage);
        assertNull(appender3.errorMessage);

        // --------------------------------------------------------------------
        // 4. offer returns false – should log an info message about dropping
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("slow"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenReturn(false);
        TestSocketAppender appender4 = new TestSocketAppender(mockDeque, delay);
        appender4.start();
        appender4.callAppend("slow");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("slow"), Mockito.eq(delay.getMilliseconds()), Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender4.infoMessage);
        assertTrue(appender4.infoMessage.contains("Dropping event due to timeout limit"));
        assertNull(appender4.errorMessage);

        // --------------------------------------------------------------------
        // 5. offer throws InterruptedException – should log an error
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("interrupt"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenThrow(new InterruptedException("test interruption"));
        TestSocketAppender appender5 = new TestSocketAppender(mockDeque, delay);
        appender5.start();
        appender5.callAppend("interrupt");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("interrupt"), Mockito.eq(delay.getMilliseconds()), Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender5.errorMessage);
        assertTrue(appender5.errorMessage.contains("Interrupted while appending event to SocketAppender"));
        assertNotNull(appender5.errorThrowable);
        assertTrue(appender5.errorThrowable instanceof InterruptedException);
    }
}
