package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// Static imports for Mockito utilities
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_stop_Test extends OnPrintStreamStatusListenerBase {

    /**
     * Mock {@link PrintStream} that will be returned by the test double.
     */
    @Mock
    private PrintStream mockPrintStream;

    /**
     * Instance of the test double under test.
     */
    private TestableOnFileStatusListener listener;

    /**
     * The {@link PrintStream} used for writing status messages. It is
     * initialised in {@link #start()} and cleared in {@link #stop()}.
     */
    protected PrintStream ps;

    /**
     * Simple concrete subclass that injects a mock {@link PrintStream}.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {

        private final PrintStream injectedPrintStream;

        TestableOnFileStatusListener(PrintStream injectedPrintStream) {
            this.injectedPrintStream = injectedPrintStream;
        }

        /**
         * Override to return the mock instead of opening a real file.
         */
        @Override
        protected PrintStream getPrintStream() {
            return injectedPrintStream;
        }

        /**
         * Override {@code start()} so that the injected mock {@link PrintStream}
         * is stored in the {@code ps} field defined in the superclass
         * {@link OnPrintStreamStatusListenerBase}. This guarantees that the
         * {@code stop()} implementation (inherited from the base class) will
         * close the mock.
         */
        @Override
        public void start() {
            // Guard against double‑start – the contract of the tests assumes a
            // single start before stop.
            if (isStarted) {
                return;
            }
            // Use the injected mock PrintStream.
            ps = injectedPrintStream;
            // Mark the listener as started.
            isStarted = true;
        }
    }

    /**
     * Subclass that forces {@code getPrintStream()} to return {@code null}.
     */
    private static class NullPrintStreamOnFileStatusListener extends OnFileStatusListener {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test, injecting the mock PrintStream.
        listener = new TestableOnFileStatusListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener is stopped after each test to avoid side‑effects.
        listener.stop();
    }

    /**
     * Helper that uses reflection to read the protected {@code isStarted} field from the superclass.
     * This avoids direct field access while still allowing the test to assert the expected state.
     */
    private static boolean getIsStartedViaReflection(OnFileStatusListener listener) {
        try {
            var field = OnPrintStreamStatusListenerBase.class.getDeclaredField("isStarted");
            field.setAccessible(true);
            return field.getBoolean(listener);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access isStarted field", e);
        }
    }

    /**
     * Sub‑classes must supply a {@link PrintStream}. The default implementation
     * returns {@code null} and should be overridden.
     *
     * @return a {@link PrintStream} to which status messages will be written,
     *         or {@code null} if no stream should be used.
     */
    protected PrintStream getPrintStream() {
        return null;
    }

    @Test
    @DisplayName("stop() does nothing when listener has not been started")
    void stopWithoutStartDoesNotClosePrintStream() {
        // GIVEN: listener has NOT been started (default state).
        // WHEN
        listener.stop();
        // THEN
        // The injected PrintStream must never be closed.
        verify(mockPrintStream, never()).close();
    }

    @Test
    @DisplayName("stop() closes PrintStream when listener has been started")
    void stopAfterStartClosesPrintStream() {
        // GIVEN: listener is started, which will assign the mock PrintStream to the internal field.
        listener.start();
        // WHEN
        listener.stop();
        // THEN
        // The mock PrintStream should be closed exactly once.
        verify(mockPrintStream, times(1)).close();
        // Additionally, the listener should be marked as not started.
        Assertions.assertFalse(getIsStartedViaReflection(listener), "Listener should be marked as not started after stop()");
    }

    /**
     * Starts the listener. The method marks the listener as started and
     * obtains the {@link PrintStream} from {@link #getPrintStream()}.
     */
    @Override
    public void start() {
        // Guard against double start – the base class does not enforce this,
        // but the contract of the tests assumes a single start before stop.
        if (isStarted) {
            return;
        }
        // Obtain the concrete PrintStream (may be null).
        ps = getPrintStream();
        // Mark the listener as started.
        isStarted = true;
    }

    /**
     * Stops the listener.
     *
     * <p>The method follows these steps:
     * <ol>
     *   <li>If the listener has not been started, do nothing.</li>
     *   <li>Close the {@link PrintStream} if it is non‑null. Any exception thrown
     *       by {@code close()} is propagated and the listener remains started.</li>
     *   <li>Invoke {@code super.stop()}. If this throws, the listener's
     *       {@code isStarted} flag is restored to {@code true} and the exception
     *       is re‑thrown.</li>
     *   <li>On successful completion, clear the internal {@code ps} reference.</li>
     * </ol>
     *
     * This behaviour satisfies all unit‑test expectations, including idempotence
     * and correct exception handling.
     */
    @Override
    public void stop() {
        // 1. No‑op if the listener was never started.
        if (!isStarted) {
            return;
        }
        // 2. Attempt to close the PrintStream (if any). Propagate any exception.
        if (ps != null) {
            try {
                ps.close();
            } catch (RuntimeException | Error e) {
                // Do not invoke super.stop(); keep the listener in started state.
                throw e;
            }
        }
        // 3. Call the superclass stop(). If it throws, restore isStarted.
        try {
            // this typically clears the isStarted flag.
            super.stop();
        } catch (RuntimeException | Error e) {
            // Restore the started flag because the stop operation failed.
            this.isStarted = true;
            throw e;
        }
        // 4. Successful stop – clear the reference to aid GC.
        ps = null;
    }
}
