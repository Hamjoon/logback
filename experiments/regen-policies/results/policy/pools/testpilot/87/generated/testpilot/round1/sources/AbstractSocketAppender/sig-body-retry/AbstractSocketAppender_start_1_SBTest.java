package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that records error / warning messages for verification.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        TestAppender() {
            setName("TEST");
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg);
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        protected Object buildEvent(Object eventObject) {
            return eventObject;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected Object postProcessEvent(Object eventObject) {
            // no‑op – simply return the event unchanged
            return eventObject;
        }

        List<String> getErrors() {
            return errors;
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Mock a Context that supplies an ExecutorService which runs tasks synchronously.
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Mockito.when(mockContext.getExecutorService()).thenReturn(executor);

        // Create and configure the appender.
        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);                     // valid queue size
        appender.setReconnectionDelay(new Duration(0)); // avoid delay

        // Invoke start().
        appender.start();

        // Verify that the appender reports as started.
        assertTrue("Appender should be started", appender.isStarted());

        // No errors should have been recorded.
        assertTrue("No errors expected", appender.getErrors().isEmpty());

        // No warnings should have been recorded for a valid configuration.
        assertTrue("No warnings expected", appender.getWarnings().isEmpty());

        // The internal task should have been created and submitted.
        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        Object task = taskField.get(appender);
        assertNotNull("Task should have been created", task);

        // Give the executor a moment to finish the submitted runnable.
        executor.shutdown();
        assertTrue("Executor should terminate", executor.awaitTermination(2, TimeUnit.SECONDS));
    }
}
