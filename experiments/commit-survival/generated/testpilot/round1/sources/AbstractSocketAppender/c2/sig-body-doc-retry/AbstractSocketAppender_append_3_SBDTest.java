package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_SBDTest {

    /**
     * Concrete subclass that records calls to {@code addInfo} and {@code addError}
     * so that we can assert on the logging behaviour of {@link AbstractSocketAppender#append(Object)}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {
        String lastInfo;
        String lastErrorMsg;
        Throwable lastErrorCause;

        @Override
        protected void append(String eventObject) {
            super.append(eventObject);
        }

        @Override
        public void start() {
            // delegate to AppenderBase to set the started flag
            super.start();
        }

        /* --------------------------------------------------------------------- *
         *  Implement the abstract members required by AbstractSocketAppender   *
         * --------------------------------------------------------------------- */

        @Override
        protected PatternLayoutEncoder getPST() {
            // For the purpose of this test the encoder is not used.
            return null;
        }

        /* --------------------------------------------------------------------- *
         *  Capture ContextAware logging calls                                   *
         * --------------------------------------------------------------------- */

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override
        public void addError(String msg, Throwable t) {
            this.lastErrorMsg = msg;
            this.lastErrorCause = t;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare the appender and inject a mocked deque
        // --------------------------------------------------------------------
        TestSocketAppender appender = new TestSocketAppender();

        @SuppressWarnings("unchecked")
        BlockingDeque<String> mockDeque = Mockito.mock(BlockingDeque.class);
        // use reflection to replace the internal deque with our mock
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);

        // also set a small, deterministic eventDelayLimit
        Duration delay = Duration.valueOf("10 ms");
        Field delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        delayField.setAccessible(true);
        delayField.set(appender, delay);

        // --------------------------------------------------------------------
        // 2. When the appender is NOT started, append must be a no‑op
        // --------------------------------------------------------------------
        appender.append("first");
        Mockito.verifyNoInteractions(mockDeque);
        assertNull(appender.lastInfo);
        assertNull(appender.lastErrorMsg);

        // --------------------------------------------------------------------
        // 3. Start the appender – normal successful offer
        // --------------------------------------------------------------------
        appender.start();
        Mockito.when(mockDeque.offer(Mockito.eq("second"),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class))).thenReturn(true);

        appender.append("second");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("second"),
                        Mockito.eq(delay.getMilliseconds()),
                        Mockito.eq(TimeUnit.MILLISECONDS));
        assertNull(appender.lastInfo);
        assertNull(appender.lastErrorMsg);

        // --------------------------------------------------------------------
        // 4. Offer returns false → appender should log an info message
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("third"),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class))).thenReturn(false);

        appender.append("third");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("third"),
                        Mockito.eq(delay.getMilliseconds()),
                        Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender.lastInfo);
        assertTrue(appender.lastInfo.contains("Dropping event"));
        assertNull(appender.lastErrorMsg);

        // --------------------------------------------------------------------
        // 5. Offer throws InterruptedException → appender should log an error
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("fourth"),
                Mockito.anyLong(),
                Mockito.any(TimeUnit.class))).thenThrow(new InterruptedException("test"));

        appender.append("fourth");
        Mockito.verify(mockDeque, Mockito.times(1))
                .offer(Mockito.eq("fourth"),
                        Mockito.eq(delay.getMilliseconds()),
                        Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender.lastErrorMsg);
        assertTrue(appender.lastErrorMsg.contains("Interrupted while appending"));
        assertNotNull(appender.lastErrorCause);
        assertTrue(appender.lastErrorCause instanceof InterruptedException);
    }
}
