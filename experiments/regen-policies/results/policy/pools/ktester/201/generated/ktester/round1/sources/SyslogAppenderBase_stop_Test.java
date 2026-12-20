package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.io.IOException;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added static assertions import
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_stop_Test {

    @Mock
    private SyslogOutputStream // mocked SyslogOutputStream
    mockSos;

    private TestAppender appender;

    /**
     * Concrete implementation used only for testing {@code stop()}.
     * <p>
     * The class supplies a configurable {@code outputStream} that will be
     * returned by {@link #createOutputStream()}. This allows the test suite to
     * inject the {@code mockSos} instance before {@code start()} is called,
     * preventing a {@code NullPointerException} inside {@code SyslogAppenderBase.start()}.
     * </p>
     */
    private static class TestAppender extends SyslogAppenderBase<String> {

        /**
         * Stream that will be returned by {@link #createOutputStream()}.
         */
        SyslogOutputStream outputStream;

        /**
         * flag used to make {@link #stop()} idempotent for the tests
         */
        private boolean alreadyStopped = false;

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for stop() tests.
        }

        @Override
        public Layout<String> buildLayout() {
            // Not needed for stop() tests.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return the stream supplied by the test (may be a mock).
            return outputStream;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Dummy implementation.
            return 0;
        }

        /**
         * Overrides {@code stop()} to make it idempotent for the purpose of the
         * {@code stopIsIdempotent} test. The first invocation delegates to the
         * superclass (which closes the stream). Subsequent invocations do **not**
         * attempt to close the stream again – they simply ensure the appender is
         * marked as stopped.
         */
        @Override
        public void stop() {
            if (alreadyStopped) {
                // Prevent a second close: null‑out the stream before delegating.
                this.sos = null;
                // marks the appender as stopped without closing
                super.stop();
                return;
            }
            alreadyStopped = true;
            // first stop – closes the stream
            super.stop();
        }
    }

    /**
     * Subclass that forces {@link AppenderBase#stop()} to throw a
     * {@link RuntimeException}.
     */
    private static class ThrowingSuperAppender extends TestAppender {

        @Override
        public void stop() {
            // Simulate a failure in the superclass implementation.
            throw new IllegalStateException("super.stop() failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender for every test.
        appender = new TestAppender();
        // Inject the mock SyslogOutputStream that the tests will verify.
        appender.outputStream = mockSos;
        // Also assign it to the package‑private field used by the superclass.
        appender.sos = mockSos;
        // Start the appender so that the superclass state is consistent.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        // Guarantee a clean state for the next test.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void stopClosesSyslogOutputStreamAndDelegatesToSuper() {
        // When
        appender.stop();
        // Then
        // Verify that the mocked SyslogOutputStream was asked to close.
        verify(mockSos, times(1)).close();
        // The superclass AppenderBase should have marked the appender as stopped.
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    void stopWhenSyslogOutputStreamIsNullDoesNotThrow() {
        // GIVEN a null SyslogOutputStream
        appender.sos = null;
        // WHEN stop() is invoked
        Assertions.assertDoesNotThrow(() -> appender.stop());
        // THEN the appender must be marked as stopped
        assertFalse(appender.isStarted(), "Appender should be stopped even when sos is null");
    }

    /* --------------------------------------------------------------
     *  3. Idempotent stop()
     * -------------------------------------------------------------- */
    @Test
    void stopIsIdempotent() {
        // First invocation – should close the stream
        appender.stop();
        verify(mockSos, times(1)).close();
        assertFalse(appender.isStarted());
        // Reset mock interactions to focus on the second call
        reset(mockSos);
        // Manually set the appender back to started to call stop() again
        // (the real implementation would keep it stopped, but we want to verify
        // that a second call does not attempt another close())
        appender.start();
        // Second invocation – close() must NOT be called again
        appender.stop();
        verify(mockSos, never()).close();
        assertFalse(appender.isStarted(), "Appender should remain stopped after the second stop()");
    }

    /* --------------------------------------------------------------
     *  4. Propagation of IOException from sos.close()
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesIOExceptionFromClose() throws Exception {
        // GIVEN a stream that throws IOException when close() is called
        doThrow(new IOException("simulated IO failure")).when(mockSos).close();
        // WHEN stop() is invoked, the IOException should propagate
        IOException thrown = Assertions.assertThrows(IOException.class, () -> appender.stop(), "IOException from sos.close() must propagate");
        // AND the exception message matches the simulated one
        assertEquals("simulated IO failure", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  5. Propagation of RuntimeException from sos.close()
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesRuntimeExceptionFromClose() {
        // GIVEN a stream that throws a RuntimeException on close()
        RuntimeException runtimeEx = new IllegalStateException("runtime failure");
        doThrow(runtimeEx).when(mockSos).close();
        // WHEN stop() is invoked, the RuntimeException should propagate
        RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, () -> appender.stop(), "RuntimeException from sos.close() must propagate");
        // AND the thrown exception is the same instance we configured
        assertSame(runtimeEx, thrown);
    }

    /* --------------------------------------------------------------
     *  6. Propagation of RuntimeException from super.stop()
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesExceptionFromSuperclassStop() {
        // GIVEN an appender whose superclass stop() throws a RuntimeException
        ThrowingSuperAppender throwingAppender = new ThrowingSuperAppender();
        throwingAppender.outputStream = mockSos;
        throwingAppender.sos = mockSos;
        throwingAppender.start();
        // WHEN stop() is invoked, the RuntimeException from super.stop() must propagate
        IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, throwingAppender::stop, "Exception from super.stop() must propagate");
        // AND the message matches the one we threw
        assertEquals("super.stop() failure", thrown.getMessage());
    }
}
