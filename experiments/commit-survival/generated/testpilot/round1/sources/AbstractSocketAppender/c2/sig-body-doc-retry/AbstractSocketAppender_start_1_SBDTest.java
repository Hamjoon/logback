package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.SocketFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that records errors/warnings
     * and supplies a dummy {@link SocketConnector} as well as a mocked {@link Context}
     * with a non‑blocking {@link ExecutorService}.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        final List<String> errors = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final Context mockContext;
        final ExecutorService mockExecutor;
        final Future<?> mockFuture = Mockito.mock(Future.class);

        TestAppender() {
            // mock Context
            mockContext = Mockito.mock(Context.class);
            // mock ExecutorService – submit returns a dummy Future and does NOT run the task
            mockExecutor = Mockito.mock(ExecutorService.class);
            Mockito.<Future<?>>when(mockExecutor.submit(Mockito.any(Runnable.class)))
                    .thenReturn(mockFuture);
            Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);
        }

        @Override
        public String getName() {
            return "TestAppender";
        }

        @Override
        public Context getContext() {
            return mockContext;
        }

        // capture errors / warnings for assertions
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

        // supply a dummy connector – its methods are no‑ops
        @Override
        protected SocketConnector createConnector(InetAddress address,
                                                  int port,
                                                  int timeout,
                                                  long reconnectionDelay) {
            return new SocketConnector() {
                @Override public void start() {}
                @Override public void stop() {}
                @Override public void send(byte[] bytes) {}
                @Override public void setSocketFactory(SocketFactory socketFactory) {}
            };
        }

        // required abstract method from AbstractSocketAppender
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public byte[] transform(String event) {
                    return event == null ? null : event.getBytes();
                }
            };
        }

        // expose recorded messages for the test
        List<String> getErrors() { return errors; }
        List<String> getWarnings() { return warnings; }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Successful start with correct configuration
        // -------------------------------------------------
        TestAppender okAppender = new TestAppender();
        okAppender.setPort(12345);
        okAppender.setRemoteHost("localhost");
        okAppender.setQueueSize(1);
        okAppender.setReconnectionDelay(new Duration(0));

        okAppender.start();

        // no errors or warnings should have been recorded
        assertTrue("Appender should have started", okAppender.isStarted());
        assertTrue("No errors expected", okAppender.getErrors().isEmpty());
        assertTrue("No warnings expected", okAppender.getWarnings().isEmpty());

        // -------------------------------------------------
        // 2. Failure when remoteHost is not set
        // -------------------------------------------------
        TestAppender badAppender = new TestAppender();
        badAppender.setPort(12345);
        // remoteHost left null on purpose
        badAppender.setQueueSize(1);
        badAppender.setReconnectionDelay(new Duration(0));

        badAppender.start();

        // appender must NOT be started and must have recorded an error about missing host
        assertFalse("Appender must not start without remoteHost", badAppender.isStarted());
        assertFalse("Errors list must contain at least one entry", badAppender.getErrors().isEmpty());
        // the specific error message contains the known fragment
        boolean containsHostMsg = badAppender.getErrors().stream()
                .anyMatch(msg -> msg.contains("No remote host was configured"));
        assertTrue("Error message should mention missing remote host", containsHostMsg);
    }
}
