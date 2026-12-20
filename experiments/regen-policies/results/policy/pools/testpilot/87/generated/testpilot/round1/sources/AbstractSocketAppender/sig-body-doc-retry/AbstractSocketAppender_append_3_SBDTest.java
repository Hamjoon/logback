package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_append_3_SBDTest {

    /**
     * Concrete subclass that implements the abstract methods of {@link AbstractSocketAppender}
     * and provides an identity {@link PreSerializationTransformer}.  The private fields of
     * {@code AbstractSocketAppender} (deque, eventDelayLimit, etc.) are injected via reflection
     * in the test methods.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> identityTransformer =
                new PreSerializationTransformer<String>() {
                    @Override
                    public String transform(String event) {
                        return event; // identity – used by the append() logic
                    }
                };

        TestAppender() {
            // No‑arg constructor – the test will inject the required fields via reflection.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return identityTransformer;
        }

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
        public InetSocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return "localhost:0";
        }
    }

    /**
     * Helper that sets a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Setup common test fixtures
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BlockingDeque<String> dequeMock = mock(BlockingDeque.class);
        Duration delay = Duration.buildByMilliseconds(50);

        TestAppender realAppender = new TestAppender();

        // inject the mock deque and the delay limit into the private fields of AbstractSocketAppender
        setPrivateField(realAppender, "deque", dequeMock);
        setPrivateField(realAppender, "eventDelayLimit", delay);

        // Spy on the concrete appender so we can verify calls to addInfo / addError
        AbstractSocketAppender<String> appender = spy(realAppender);

        // --------------------------------------------------------------------
        // 2. Verify that when the appender is NOT started, append() is a no‑op
        // --------------------------------------------------------------------
        appender.append("event-before-start");
        verifyNoInteractions(dequeMock);
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), any(Throwable.class));

        // --------------------------------------------------------------------
        // 3. Start the appender – now append() should interact with the deque
        // --------------------------------------------------------------------
        appender.start();
        assertTrue(appender.isStarted());

        // --------------------------------------------------------------------
        // 4. Normal path – deque.offer returns true (event accepted)
        // --------------------------------------------------------------------
        when(dequeMock.offer(eq("good-event"), anyLong(), any(TimeUnit.class))).thenReturn(true);
        appender.append("good-event");
        verify(dequeMock, times(1)).offer(eq("good-event"),
                eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), any(Throwable.class));

        // --------------------------------------------------------------------
        // 5. Timeout path – deque.offer returns false (event dropped)
        // --------------------------------------------------------------------
        reset(dequeMock, appender); // clear previous interactions
        when(dequeMock.offer(eq("slow-event"), anyLong(), any(TimeUnit.class))).thenReturn(false);
        appender.append("slow-event");
        verify(dequeMock, times(1)).offer(eq("slow-event"),
                eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));

        ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
        verify(appender, times(1)).addInfo(infoCaptor.capture());
        assertThat(infoCaptor.getValue(), containsString("Dropping event due to timeout limit"));
        verify(appender, never()).addError(anyString(), any(Throwable.class));

        // --------------------------------------------------------------------
        // 6. InterruptedException path – deque.offer throws InterruptedException
        // --------------------------------------------------------------------
        reset(dequeMock, appender);
        when(dequeMock.offer(eq("interrupt-event"), anyLong(), any(TimeUnit.class)))
                .thenThrow(new InterruptedException("test interruption"));
        appender.append("interrupt-event");
        verify(dequeMock, times(1)).offer(eq("interrupt-event"),
                eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));

        ArgumentCaptor<String> errorMsgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> errorCauseCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(appender, times(1)).addError(errorMsgCaptor.capture(), errorCauseCaptor.capture());
        assertThat(errorMsgCaptor.getValue(),
                containsString("Interrupted while appending event to SocketAppender"));
        assertTrue(errorCauseCaptor.getValue() instanceof InterruptedException);
        assertEquals("test interruption", errorCauseCaptor.getValue().getMessage());

        // --------------------------------------------------------------------
        // 7. Null event – should be ignored even when started
        // --------------------------------------------------------------------
        reset(dequeMock, appender);
        appender.append(null);
        verifyNoInteractions(dequeMock);
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), any(Throwable.class));
    }
}
