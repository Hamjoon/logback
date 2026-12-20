package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_append_3_SBTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementation that records calls to addInfo / addError
    // -------------------------------------------------------------------------
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        // expose the protected fields for test configuration via reflection
        public void setDeque(BlockingDeque<String> d) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("deque");
                f.setAccessible(true);
                f.set(this, d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void setEventDelayLimit(Duration d) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
                f.setAccessible(true);
                f.set(this, d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // capture messages for verification
        private String infoMessage;
        private String errorMessage;
        private Throwable errorThrowable;

        @Override
        public void addInfo(String msg) {
            this.infoMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }

        String getInfoMessage() {
            return infoMessage;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        Throwable getErrorThrowable() {
            return errorThrowable;
        }

        // -----------------------------------------------------------------
        // Abstract method required by AbstractSocketAppender
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutEncoder getPST() {
            // Not needed for the tests – return null
            return null;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // Common mock used for all scenarios
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingDeque<String> mockDeque = Mockito.mock(BlockingDeque.class);

        // -------------------------------------------------------------
        // 1. Null event – nothing should be offered, no logs
        // -------------------------------------------------------------
        TestSocketAppender appenderNull = new TestSocketAppender();
        appenderNull.setDeque(mockDeque);
        appenderNull.setEventDelayLimit(Duration.buildByMilliseconds(100));
        appenderNull.start();
        appenderNull.append(null);
        Mockito.verify(mockDeque, Mockito.never())
                .offer(Mockito.anyString(), Mockito.anyLong(), Mockito.any(TimeUnit.class));
        assertNull(appenderNull.getInfoMessage());
        assertNull(appenderNull.getErrorMessage());

        // -------------------------------------------------------------
        // 2. Not started – event is ignored
        // -------------------------------------------------------------
        TestSocketAppender appenderNotStarted = new TestSocketAppender();
        appenderNotStarted.setDeque(mockDeque);
        appenderNotStarted.setEventDelayLimit(Duration.buildByMilliseconds(100));
        // deliberately do NOT call start()
        appenderNotStarted.append("event");
        Mockito.verify(mockDeque, Mockito.never())
                .offer(Mockito.anyString(), Mockito.anyLong(), Mockito.any(TimeUnit.class));
        assertNull(appenderNotStarted.getInfoMessage());
        assertNull(appenderNotStarted.getErrorMessage());

        // -------------------------------------------------------------
        // 3. Successful offer – no info message
        // -------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("e1"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenReturn(true);
        TestSocketAppender appenderSuccess = new TestSocketAppender();
        appenderSuccess.setDeque(mockDeque);
        appenderSuccess.setEventDelayLimit(Duration.buildByMilliseconds(100));
        appenderSuccess.start();
        appenderSuccess.append("e1");
        Mockito.verify(mockDeque).offer("e1", 100L, TimeUnit.MILLISECONDS);
        assertNull(appenderSuccess.getInfoMessage());

        // -------------------------------------------------------------
        // 4. Offer timeout (returns false) – info should be recorded
        // -------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("e2"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenReturn(false);
        TestSocketAppender appenderTimeout = new TestSocketAppender();
        appenderTimeout.setDeque(mockDeque);
        appenderTimeout.setEventDelayLimit(Duration.buildByMilliseconds(200));
        appenderTimeout.start();
        appenderTimeout.append("e2");
        assertThat(appenderTimeout.getInfoMessage(),
                containsString("Dropping event due to timeout limit"));
        assertNull(appenderTimeout.getErrorMessage());

        // -------------------------------------------------------------
        // 5. InterruptedException while offering – error should be recorded
        // -------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("e3"), Mockito.anyLong(), Mockito.any(TimeUnit.class)))
                .thenThrow(new InterruptedException("test"));
        TestSocketAppender appenderInterrupted = new TestSocketAppender();
        appenderInterrupted.setDeque(mockDeque);
        appenderInterrupted.setEventDelayLimit(Duration.buildByMilliseconds(50));
        appenderInterrupted.start();
        appenderInterrupted.append("e3");
        assertThat(appenderInterrupted.getErrorMessage(),
                containsString("Interrupted while appending event to SocketAppender"));
        assertNotNull(appenderInterrupted.getErrorThrowable());
        assertEquals("test", appenderInterrupted.getErrorThrowable().getMessage());
    }
}
