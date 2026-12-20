package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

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
    }

    @Test
    public void testStart() {
        // Mock the Logback Context and its ExecutorService.
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        Future<?> mockFuture = Mockito.mock(Future.class);

        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);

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
        Mockito.verify(mockExecutor).submit(Mockito.any(Runnable.class));
    }
}
