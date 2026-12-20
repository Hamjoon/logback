package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractSocketAppender_start_1_SBDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} that
     * records error messages and supplies a dummy {@link AbstractSocketAppender.Connector}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final List<String> errorMessages = new ArrayList<>();

        TestAppender() {
            // give the appender a name so that error messages contain it
            setName("TEST");
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing event handling
        }

        @Override
        protected Connector createConnector(InetAddress address,
                                            int port,
                                            int reconnectionAttempts,
                                            long reconnectionDelay) {
            // return a dummy connector – its behaviour is irrelevant for this test
            return Mockito.mock(Connector.class);
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * The concrete implementation does not need a PatternLayoutEncoder for this test,
         * therefore we simply return {@code null}.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        @Override
        public void addError(String msg) {
            super.addError(msg);
            errorMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ---------- successful start ----------
        // mock Context and its ExecutorService
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = (Future<?>) Mockito.mock(Future.class);
        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        Mockito.when(mockExecutor.submit(Mockito.any(Runnable.class))).thenReturn(mockFuture);

        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setQueueSize(1);
        appender.setReconnectionDelay(new Duration(0L));

        // invoke start()
        appender.start();

        // verify that the appender is started
        assertTrue("Appender should be started", appender.isStarted());

        // verify that a task was submitted to the executor
        Mockito.verify(mockExecutor, Mockito.times(1))
                .submit(Mockito.any(Runnable.class));

        // no errors should have been recorded
        assertThat(appender.getErrorMessages(), is(empty()));

        // ---------- failure start (missing port) ----------
        TestAppender badAppender = new TestAppender();
        badAppender.setContext(mockContext);
        badAppender.setRemoteHost("localhost");
        badAppender.setPort(0);               // illegal port
        badAppender.setQueueSize(1);
        badAppender.setReconnectionDelay(new Duration(0L));

        badAppender.start();

        // should not be started
        assertFalse("Appender with illegal port must not start", badAppender.isStarted());

        // an appropriate error message must have been recorded
        List<String> errors = badAppender.getErrorMessages();
        assertThat(errors, hasSize(greaterThanOrEqualTo(1)));
        assertThat(errors.get(0), containsString("No port was configured"));
    }
}
