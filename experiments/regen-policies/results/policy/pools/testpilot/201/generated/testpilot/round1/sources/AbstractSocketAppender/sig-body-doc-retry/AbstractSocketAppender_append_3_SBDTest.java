package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_SBDTest {

    /**
     * Concrete appender used only for testing the protected {@code append(E)} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // capture calls to the ContextAwareBase methods
        String infoMessage = null;
        String errorMessage = null;
        Throwable errorThrowable = null;

        @Override
        public void start() {
            // make sure the appender is considered started
            super.start();
        }

        @Override
        public void addInfo(String msg) {
            infoMessage = msg;
            super.addInfo(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessage = msg;
            errorThrowable = ex;
            super.addError(msg, ex);
        }

        // expose a way to inject a mock deque via reflection
        void setDeque(BlockingDeque<Object> d) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("deque");
                f.setAccessible(true);
                f.set(this, d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // expose a way to set a tiny delay limit (so the test runs fast) via reflection
        void setDelayLimit(Duration d) {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
                f.setAccessible(true);
                f.set(this, d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // --------------------------------------------------------------------
        // Abstract methods required by AbstractSocketAppender
        // --------------------------------------------------------------------
        @Override
        protected void startAppender() {
            // no‑op for the test
        }

        @Override
        protected void stopAppender() {
            // no‑op for the test
        }

        @Override
        public void setEncoder(PreSerializationTransformer<Object> encoder) {
            // not needed for this test
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for this test – return a dummy transformer
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return new byte[0];
                }
            };
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, nothing happens.
        // --------------------------------------------------------------------
        BlockingDeque<Object> mockDeque = Mockito.mock(BlockingDeque.class);
        TestAppender appender = new TestAppender();
        appender.setDeque(mockDeque);
        appender.setDelayLimit(Duration.buildByMilliseconds(0));

        // appender is NOT started
        appender.append("event-not-started");
        // no interaction with the deque and no info/error recorded
        Mockito.verifyNoInteractions(mockDeque);
        assertNull(appender.infoMessage);
        assertNull(appender.errorMessage);

        // --------------------------------------------------------------------
        // 2. Started appender, deque.offer returns true → normal path.
        // --------------------------------------------------------------------
        appender.start(); // now the appender is started
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("event-ok"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS)))
                .thenReturn(true);

        appender.append("event-ok");

        // verify that offer was called with the correct arguments
        Mockito.verify(mockDeque).offer(Mockito.eq("event-ok"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS));
        // no info or error should have been recorded
        assertNull(appender.infoMessage);
        assertNull(appender.errorMessage);

        // --------------------------------------------------------------------
        // 3. Started appender, deque.offer returns false → info message added.
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("event-drop"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS)))
                .thenReturn(false);

        appender.append("event-drop");

        Mockito.verify(mockDeque).offer(Mockito.eq("event-drop"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender.infoMessage);
        assertTrue(appender.infoMessage.contains("Dropping event"));
        // error must still be null
        assertNull(appender.errorMessage);

        // --------------------------------------------------------------------
        // 4. Started appender, deque.offer throws InterruptedException → error recorded.
        // --------------------------------------------------------------------
        Mockito.reset(mockDeque);
        Mockito.when(mockDeque.offer(Mockito.eq("event-interrupt"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS)))
                .thenThrow(new InterruptedException("test interrupt"));

        appender.append("event-interrupt");

        Mockito.verify(mockDeque).offer(Mockito.eq("event-interrupt"),
                Mockito.anyLong(),
                Mockito.eq(TimeUnit.MILLISECONDS));
        assertNotNull(appender.errorMessage);
        assertTrue(appender.errorMessage.contains("Interrupted while appending event to SocketAppender"));
        assertNotNull(appender.errorThrowable);
        assertEquals("test interrupt", appender.errorThrowable.getMessage());
    }
}
