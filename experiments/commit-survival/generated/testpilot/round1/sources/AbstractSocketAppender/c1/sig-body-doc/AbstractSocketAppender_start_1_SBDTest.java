package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.QueueFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * supplies the abstract {@code createConnector} and {@code getContext}
     * methods.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final Context context;
        private final ExecutorService executorService;

        TestAppender(Context context, ExecutorService executorService) {
            this.context = context;
            this.executorService = executorService;
        }

        @Override
        protected ConnectorBase createConnector(InetAddress address,
                                                int port,
                                                int timeout,
                                                long reconnectionDelay) {
            // For the purpose of this test we do not need a real connector.
            return null;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not used in this test.
        }
    }

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock the Logback context and its executor service.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        Future<?> dummyFuture = Mockito.mock(Future.class);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(dummyFuture);
        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        // --------------------------------------------------------------------
        // Create the appender and configure it with valid parameters.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender(mockContext, mockExecutor);
        // Use reflection to set protected fields that have no public setters.
        setField(appender, "remoteHost", "localhost");
        setField(appender, "port", 12345);
        setField(appender, "queueSize", 1);
        // reconnectionDelay defaults to 30 seconds; we keep the default.
        // Ensure a non‑null QueueFactory (the default constructor is fine).
        setField(appender, "queueFactory", new QueueFactory());

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // Assert – the appender should be started and a task should have been
        // submitted to the executor service.
        // --------------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // The task field is protected; verify it is non‑null via reflection.
        Object task = getField(appender, "task");
        assertNotNull("A task should have been submitted", task);

        // The deque field should have been created.
        Object deque = getField(appender, "deque");
        assertNotNull("Deque should have been created", deque);
        assertTrue(deque instanceof LinkedBlockingDeque);

        // The address field should have been resolved to an InetAddress.
        Object address = getField(appender, "address");
        assertNotNull("InetAddress should have been resolved", address);
        assertTrue(address instanceof InetAddress);
    }

    // ------------------------------------------------------------------------
    // Helper reflection utilities (kept private to avoid polluting the test API)
    // ------------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
