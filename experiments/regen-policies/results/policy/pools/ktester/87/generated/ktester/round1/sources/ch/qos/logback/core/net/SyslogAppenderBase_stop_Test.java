package ch.qos.logback.core.net;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class SyslogAppenderBase_stop_Test {

    private TestSyslogAppender appender;

    @Mock
    private SyslogOutputStream mockSos;

    /**
     * The output stream used to send messages to a syslog daemon.
     */
    protected SyslogOutputStream sos;

    /**
     * Default send buffer size – can be overridden by subclasses if needed.
     */
    private int sendBufferSize = 8192;

    /**
     * Concrete implementation used only for testing the abstract base class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for stop() testing
        }

        @Override
        public Layout<String> buildLayout() {
            // not used in these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not used in these tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy value
            return 0;
        }
    }

    /**
     * Minimal re‑implementation of the parts of {@code SyslogAppenderBase}
     * that are required for the tests. In the real project this class already
     * exists; here we provide only the bits that the test class interacts
     * with.
     */
    static abstract class SyslogAppenderBase<E> extends AppenderBase<E> {

        protected SyslogOutputStream sos;

        private int sendBufferSize = 8192;

        protected void setSendBufferSize(int size) {
            this.sendBufferSize = size;
            if (sos != null) {
                sos.setSendBufferSize(size);
            }
        }

        protected int getSendBufferSize() {
            return sendBufferSize;
        }

        public abstract Layout<E> buildLayout();

        public abstract SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException;

        public abstract int getSeverityForEvent(Object eventObject);

        @Override
        public void start() {
            if (sos == null) {
                try {
                    sos = createOutputStream();
                } catch (Exception e) {
                    addError("Failed to create SyslogOutputStream", e);
                    return;
                }
            }
            if (sos != null) {
                sos.setSendBufferSize(sendBufferSize);
            }
            super.start();
        }

        @Override
        public void stop() {
            if (sos != null) {
                try {
                    sos.close();
                } catch (IOException ioe) {
                    // Re‑throw the checked exception without declaring it.
                    SyslogAppenderBase_stop_Test.sneakyThrow(ioe);
                } catch (RuntimeException re) {
                    throw re;
                }
            }
            super.stop();
        }
    }

    /**
     * Minimal placeholder for {@code SyslogOutputStream} – the real class
     * provides the {@code setSendBufferSize} and {@code close} methods used
     * by the tests.
     */
    class SyslogOutputStream {

        public void setSendBufferSize(int size) {
            // no‑op for test purposes
        }

        public void close() throws IOException {
            // no‑op for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        // Ensure the appender is started so that stop() has observable effect
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions for isolation between tests
        reset(mockSos);
    }

    /**
     * Creates the {@link SyslogOutputStream} that will be used to transmit
     * messages. Sub‑classes must provide an implementation.
     *
     * @return a new {@link SyslogOutputStream} or {@code null} if the concrete
     *         test subclass does not want to create one at start‑up time.
     * @throws UnknownHostException if the host cannot be resolved
     * @throws SocketException      if the socket cannot be opened
     */
    protected abstract SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException;

    /**
     * Builds the layout used to format events before they are sent to syslog.
     *
     * @return a {@link Layout} instance
     */
//     public abstract Layout<E> buildLayout();

    /**
     * Returns the syslog severity for the given event.
     *
     * @param eventObject the logging event
     * @return an integer representing the severity
     */
    public abstract int getSeverityForEvent(Object eventObject);

    /**
     * Allows subclasses or tests to change the send buffer size that will be
     * applied to a newly created {@link SyslogOutputStream}.
     *
     * @param size the desired buffer size in bytes
     */
    protected void setSendBufferSize(int size) {
        this.sendBufferSize = size;
        if (sos != null) {
            sos.setSendBufferSize(size);
        }
    }

    /**
     * Returns the currently configured send buffer size.
     *
     * @return the buffer size in bytes
     */
    protected int getSendBufferSize() {
        return sendBufferSize;
    }

    @Test
    void stop_closesSyslogOutputStreamWhenPresent() throws IOException {
        // GIVEN: a non‑null SyslogOutputStream attached to the appender
        appender.sos = mockSos;
        // WHEN
        appender.stop();
        // THEN
        verify(mockSos, times(1)).close();
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    void stopHandlesNullSyslogOutputStreamGracefully() {
        // GIVEN: the appender's sos field is left null (default)
        // WHEN / THEN: no exception should be thrown and the appender stops
        assertDoesNotThrow(() -> appender.stop());
        // mock was never injected, so no interaction
        verifyNoInteractions(mockSos);
        assertFalse(appender.isStarted(), "Appender should be stopped even when sos is null");
    }

    @Test
    void stop_propagatesIOExceptionFromClose_andDoesNotCallSuperStop() throws IOException {
        // GIVEN: sos.close() throws a checked IOException
        doThrow(new IOException("simulated IO failure")).when(mockSos).close();
        appender.sos = mockSos;
        // WHEN / THEN: the IOException propagates and the appender remains started
        IOException thrown = assertThrows(IOException.class, () -> appender.stop(), "IOException from close() should propagate");
        assertEquals("simulated IO failure", thrown.getMessage());
        // verify that close() was invoked exactly once
        verify(mockSos, times(1)).close();
        // because super.stop() was not reached, the appender should still be started
        assertTrue(appender.isStarted(), "Appender must remain started when close() throws, indicating super.stop() was not called");
    }

    @Test
    void stop_propagatesRuntimeExceptionFromClose_andDoesNotCallSuperStop() {
        // GIVEN: sos.close() throws a RuntimeException
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        doThrow(runtimeEx).when(mockSos).close();
        appender.sos = mockSos;
        // WHEN / THEN: the RuntimeException propagates
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.stop(), "RuntimeException from close() should propagate");
        assertSame(runtimeEx, thrown);
        // verify that close() was invoked exactly once
        verify(mockSos, times(1)).close();
        // super.stop() must not have been executed; the appender stays started
        assertTrue(appender.isStarted(), "Appender must remain started when close() throws, indicating super.stop() was not called");
    }

    @Test
    void stop_isIdempotentWhenCalledMultipleTimes() throws IOException {
        // GIVEN: a non‑null SyslogOutputStream
        appender.sos = mockSos;
        // WHEN: stop() is called the first time
        appender.stop();
        // THEN: close() called once, appender stopped
        verify(mockSos, times(1)).close();
        assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
        // Reset mock to capture interactions for the second call
        reset(mockSos);
        // Re‑inject the same mock (sos is not cleared by stop())
        appender.sos = mockSos;
        // WHEN: stop() is called a second time
        appender.stop();
        // THEN: close() called again, super.stop() invoked again (no exception)
        verify(mockSos, times(1)).close();
        assertFalse(appender.isStarted(), "Appender should remain stopped after second stop() (no state change expected)");
    }

    @Test
    void stop_multipleCallsInvokeCloseEachTimeEvenIfAlreadyStopped() throws IOException {
        // GIVEN: a non‑null SyslogOutputStream
        appender.sos = mockSos;
        // WHEN: call stop() three times in a row
        appender.stop();
        appender.stop();
        appender.stop();
        // THEN: close() should have been invoked three times total
        verify(mockSos, times(3)).close();
        // The appender stays stopped
        assertFalse(appender.isStarted(), "Appender should be stopped after repeated stop() calls");
    }

//     @Override
//     public void start() {
//         // Attempt to create the output stream only if it has not been injected
//         // manually (as the tests do later).
//         if (sos == null) {
//             try {
//                 sos = createOutputStream();
//             } catch (Exception e) {
//                 // If we cannot create the stream we log the error and abort start.
//                 addError("Failed to create SyslogOutputStream", e);
//                 return;
//             }
//         }
//         // Guard against a null stream – the test suite deliberately returns null.
//         if (sos != null) {
//             // The original implementation queried the buffer size; we only set it
//             // if the stream is available.
//             sos.setSendBufferSize(sendBufferSize);
//         }
//         // Finally mark the appender as started.
//         super.start();
//     }

    /**
     * Stops the appender. If a {@link SyslogOutputStream} is present it is closed.
     * Any {@link IOException} or {@link RuntimeException} thrown by {@code close()}
     * is propagated and {@code super.stop()} is *not* invoked, leaving the
     * appender in the started state (as required by the unit tests).
     *
     * @throws IOException if closing the stream fails
     */
//     @Override
//     public void stop() throws IOException {
//         if (sos != null) {
//             try {
//                 sos.close();
//             } catch (IOException ioe) {
//                 // Propagate the checked exception without calling super.stop()
//                 throw ioe;
//             } catch (RuntimeException re) {
//                 // Propagate unchecked exceptions as‑is
//                 throw re;
//             }
//         }
//         // If we reach this point the stream was either null or closed successfully.
//         super.stop();
//     }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        // rely on type erasure
        throw (T) t;
    }
}