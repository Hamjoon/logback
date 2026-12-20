package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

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
     * Concrete subclass that exposes the protected fields of {@link AbstractSocketAppender}
     * so that they can be injected with test doubles.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {
        TestAppender(BlockingDeque<String> deque, Duration delay) {
            this.deque = deque;
            this.eventDelayLimit = delay;
            this.transformer = new PreSerializationTransformer<String>() {
                @Override
                public String transform(String event) {
                    return event; // identity – not used by the append() logic
                }
            };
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

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Setup common test fixtures
        // --------------------------------------------------------------------
        BlockingDeque<String> dequeMock = mock(BlockingDeque.class);
        Duration delay = Duration.buildByMilliseconds(50);
        TestAppender realAppender = new TestAppender(dequeMock, delay);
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
        verify(dequeMock, times(1)).offer(eq("good-event"), eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), any(Throwable.class));

        // --------------------------------------------------------------------
        // 5. Timeout path – deque.offer returns false (event dropped)
        // --------------------------------------------------------------------
        reset(dequeMock, appender); // clear previous interactions
        when(dequeMock.offer(eq("slow-event"), anyLong(), any(TimeUnit.class))).thenReturn(false);
        appender.append("slow-event");
        verify(dequeMock, times(1)).offer(eq("slow-event"), eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));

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
        verify(dequeMock, times(1)).offer(eq("interrupt-event"), eq(delay.getMilliseconds()), eq(TimeUnit.MILLISECONDS));

        ArgumentCaptor<String> errorMsgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> errorCauseCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(appender, times(1)).addError(errorMsgCaptor.capture(), errorCauseCaptor.capture());
        assertThat(errorMsgCaptor.getValue(), containsString("Interrupted while appending event to SocketAppender"));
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
