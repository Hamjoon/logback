package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SBTest {

    /**
     * Verify that {@link AbstractSocketAppender#start()} correctly
     *  – resolves the remote host,
     *  – creates a connector,
     *  – submits the background task to the executor,
     *  – and finally marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a concrete subclass that supplies a dummy connector
        class TestSocketAppender extends AbstractSocketAppender<String> {
            @Override
            protected ConnectorBase createConnector(InetAddress address, int port,
                                                    int timeout, long reconnectionDelay) {
                return Mockito.mock(ConnectorBase.class);
            }

            // prevent the background thread from doing anything
            @Override
            protected void connectSocketAndDispatchEvents() {
                // no‑op
            }
        }

        // spy so we can verify that no error was added
        TestSocketAppender appender = Mockito.spy(new TestSocketAppender());

        // configure a minimal, valid setup
        appender.setName("TEST");
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);                     // non‑zero, non‑negative
        appender.setReconnectionDelay(Duration.buildDuration("0")); // immediate reconnection

        // mock the Logback context and its executor service
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture = (Future<Object>) Mockito.mock(Future.class);
        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);
        appender.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert --------------------------------------------------------
        // the appender must be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // the remote host must have been resolved to a non‑null InetAddress
        Field addressField = AbstractSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress address = (InetAddress) addressField.get(appender);
        assertNotNull("Address should have been resolved", address);
        assertEquals("localhost", address.getHostName());

        // a task must have been submitted to the executor
        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        Future<?> task = (Future<?>) taskField.get(appender);
        assertSame("Submitted task should be stored in the appender", mockFuture, task);

        // no error should have been reported during start()
        Mockito.verify(appender, Mockito.never()).addError(Mockito.anyString());
    }
}
