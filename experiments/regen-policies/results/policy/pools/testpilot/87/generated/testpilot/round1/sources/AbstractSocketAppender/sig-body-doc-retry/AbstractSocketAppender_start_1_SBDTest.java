package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link AbstractSocketAppender#start()} method.
 */
public class AbstractSocketAppender_start_1_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that can be instantiated for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op for the test
        }

        @Override
        protected Object createConnector(java.net.InetAddress address,
                                          int port,
                                          int timeout,
                                          long reconnectionDelay) {
            // Return a dummy connector – the real networking is not exercised in this test.
            return new Object();
        }

        @Override
        protected OutputStream getPST() {
            // Return a dummy output stream; the appender never actually writes in this test.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testStart() {
        // Mock the Logback Context and its ExecutorService.
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = (Future<?>) Mockito.mock(Future.class);

        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        // Use a generic matcher to avoid generic‑type mismatch.
        Mockito.when(mockExecutor.submit(Mockito.<Runnable>any())).thenReturn(mockFuture);

        // Configure the appender with valid parameters.
        TestSocketAppender appender = new TestSocketAppender();
        appender.setContext(mockContext);
        appender.setName("TEST");
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        appender.setQueueSize(1);
        appender.setReconnectionDelay(new Duration(0));

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports itself as started.
        assertTrue("Appender should be started", appender.isStarted());

        // Verify that a task was submitted to the executor service.
        Mockito.verify(mockExecutor).submit(Mockito.<Runnable>any());
    }
}
