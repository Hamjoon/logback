package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_append_3_SBTest {

    // Minimal concrete implementation of AbstractSocketAppender for testing.
    private static class TestAppender extends AbstractSocketAppender<String> {
        @Override
        protected void startInternal() {
            // No real socket work needed for the test.
        }

        @Override
        protected void stopInternal() {
            // No real socket work needed for the test.
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        // Abstract method introduced in newer versions of Logback.
        @Override
        public LayoutWrappingEncoder<String> getPST() {
            return null;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // Create a real appender and then spy on it to verify protected logging calls.
        TestAppender realAppender = new TestAppender();
        TestAppender appender = spy(realAppender);

        // Start the appender so that isStarted() returns true.
        appender.start();
        assertTrue(appender.isStarted());

        // Replace the internal deque with a mock.
        @SuppressWarnings("unchecked")
        BlockingDeque<String> dequeMock = mock(BlockingDeque.class);
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, dequeMock);

        // Set a small eventDelayLimit (10 ms) to keep the test fast.
        Field delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        delayField.setAccessible(true);
        delayField.set(appender, Duration.buildByMilliseconds(10));

        /* --------------------------------------------------------------
         * 1. Null event – should be ignored, no interaction with deque.
         * -------------------------------------------------------------- */
        appender.append(null);
        verifyNoInteractions(dequeMock);
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), Mockito.any(Throwable.class));

        /* --------------------------------------------------------------
         * 2. Normal event but deque.offer returns false – should log info.
         * -------------------------------------------------------------- */
        when(dequeMock.offer(eq("msg1"), anyLong(), Mockito.any(TimeUnit.class))).thenReturn(false);
        appender.append("msg1");
        verify(dequeMock, times(1)).offer(eq("msg1"), anyLong(), Mockito.any(TimeUnit.class));
        verify(appender, times(1)).addInfo(contains("Dropping event due to timeout limit"));
        verify(appender, never()).addError(anyString(), Mockito.any(Throwable.class));

        /* --------------------------------------------------------------
         * 3. Normal event but deque.offer throws InterruptedException – should log error.
         * -------------------------------------------------------------- */
        when(dequeMock.offer(eq("msg2"), anyLong(), Mockito.any(TimeUnit.class)))
                .thenThrow(new InterruptedException("test interruption"));
        appender.append("msg2");
        verify(dequeMock, times(1)).offer(eq("msg2"), anyLong(), Mockito.any(TimeUnit.class));
        verify(appender, times(1)).addError(
                contains("Interrupted while appending event to SocketAppender"),
                Mockito.any(InterruptedException.class));
    }
}
