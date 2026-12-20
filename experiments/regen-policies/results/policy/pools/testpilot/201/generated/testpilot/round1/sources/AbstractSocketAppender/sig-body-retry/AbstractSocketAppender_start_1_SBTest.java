package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * invoke the {@code start()} method. All abstract methods are stubbed out because the
     * test only cares about the start‑up logic (validation, address resolution and task
     * submission).
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        protected Object createConnector(InetAddress address, int port, int timeout, long reconnectionDelay) {
            // The concrete connector is not required for this test.
            return null;
        }

        @Override
        public PatternLayoutEncoder getPST() {
            // Not needed for the start‑up test.
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the Logback Context and its ExecutorService
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        Future<?> mockFuture = Mockito.mock(Future.class);

        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);

        // ------------------------------------------------------------
        // Create the appender and configure it with valid settings
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);
        appender.setName("TEST");
        appender.setRemoteHost("localhost");   // a resolvable host
        appender.setPort(12345);               // a positive port number
        appender.setQueueSize(1);              // non‑zero, non‑negative
        appender.setReconnectionDelay(new Duration(0)); // no reconnection delay

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        appender.start();

        // ------------------------------------------------------------
        // Assert – the appender should be started and a task submitted
        // ------------------------------------------------------------
        assertTrue("Appender should be marked as started", appender.isStarted());

        // Verify that the executor service was asked to submit exactly one Runnable
        Mockito.verify(mockExecutor, Mockito.times(1))
               .submit(Mockito.any(Runnable.class));

        // No error or warning should have been added; we can check the status manager
        // indirectly by ensuring that the appender is still started (errors would have
        // prevented start()).
        assertTrue("Appender must remain started after successful start()", appender.isStarted());
    }
}
