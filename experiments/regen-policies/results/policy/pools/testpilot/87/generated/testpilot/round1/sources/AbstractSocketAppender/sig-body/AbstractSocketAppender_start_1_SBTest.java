package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Test for {@link AbstractSocketAppender#start()}.
 */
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
        protected void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        @Override
        protected void addWarn(String msg) {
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
        protected void closeOutputStream() {
            // no‑op
        }

        @Override
        protected void connectSocketAndDispatchEvents() {
            // no‑op – we do not actually open a socket in the test
        }

        @Override
        protected Object createConnector(InetAddress address, int port,
                                         int reconnectionAttempts, long reconnectionDelay) {
            // Return a dummy connector; the start() method does not use it further.
            return new Object();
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
        appender.setQueueSize(1);               // valid queue size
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
        assertNotNull("Task should have been created", appender.task);
        // Give the executor a moment to finish the submitted runnable.
        executor.shutdown();
        assertTrue("Executor should terminate", executor.awaitTermination(2, TimeUnit.SECONDS));
    }
}
