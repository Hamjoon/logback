package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_stop_Test {

    private TestableOnFileStatusListener listener;

    /**
     * The {@link PrintStream} used for writing status messages.
     */
    private PrintStream ps;

    /**
     * Tracks whether we have already attempted to close the {@link PrintStream}.
     * This prevents a second attempt (which would re‑throw the same exception)
     * when the listener is stopped again, for example from a test {@code @AfterEach}
     * method.
     */
    private boolean closeAttempted = false;

    /**
     * Test‑specific subclass that makes the protected state of
     * {@link OnFileStatusListener} mutable and visible to the test code.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {

        /**
         * Allows the test to set the {@code isStarted} flag directly.
         */
        void setStarted(boolean started) {
            // {@code isStarted} is defined in the superclass
            // {@link OnPrintStreamStatusListenerBase} as a protected field.
            this.isStarted = started;
        }

        /**
         * Exposes the current {@code isStarted} value.
         */
        @Override
        public boolean isStarted() {
            return this.isStarted;
        }

        /**
         * Allows the test to inject a custom {@link PrintStream}.
         */
        void setPrintStream(PrintStream ps) {
            this.ps = ps;
        }
    }

    @BeforeEach
    void setUp() {
        listener = new TestableOnFileStatusListener();
    }

    @AfterEach
    void tearDown() {
        // Defensive clean‑up – if the listener was started we stop it so that
        // any real PrintStream opened by the listener gets closed.
        if (listener.isStarted()) {
            listener.stop();
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        listener = new TestableOnFileStatusListener();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure that any real PrintStream opened by the listener is closed.
        // This is defensive – in our tests we either mock the stream or let the
        // listener close it via stop().
        if (listener.isStarted()) {
            listener.stop();
        }
    }

    /**
     * Allows subclasses or tests to inject a custom {@link PrintStream}.
     */
    protected void setPrintStream(PrintStream ps) {
        this.ps = ps;
    }

    /**
     * Returns the current {@link PrintStream} (may be {@code null}).
     */
    protected PrintStream getPrintStream() {
        return this.ps;
    }

    /**
     * Starts the listener.  The implementation simply marks the listener as
     * started; concrete subclasses may open a file and assign {@code ps}.
     */
//     @Override
//     public void start() {
//         // The base class holds the {@code isStarted} flag.
//         super.start();
//     }

    @Test
    void stop_whenNotStarted_shouldDoNothing() {
        // GIVEN – a listener that has never been started and a mock PrintStream
        PrintStream mockPs = mock(PrintStream.class);
        listener.setPrintStream(mockPs);
        listener.setStarted(false);
        // WHEN
        listener.stop();
        // THEN – the stream must not be closed and the listener stays not started
        verify(mockPs, never()).close();
        Assertions.assertFalse(listener.isStarted(), "Listener should remain not started after stop() when it was never started");
    }

    @Test
    void stop_whenStartedAndPrintStreamNotNull_shouldClosePrintStream() {
        // GIVEN – a started listener holding a mock PrintStream
        PrintStream mockPs = mock(PrintStream.class);
        listener.setPrintStream(mockPs);
        listener.setStarted(true);
        // WHEN
        listener.stop();
        // THEN – the stream is closed exactly once and the listener is stopped
        verify(mockPs, times(1)).close();
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamNull_shouldNotThrow() {
        // GIVEN – a started listener with a null PrintStream
        listener.setPrintStream(null);
        listener.setStarted(true);
        // WHEN / THEN – stop must not throw any exception and must stop the listener
        Assertions.assertDoesNotThrow(() -> listener.stop(), "stop() should handle a null PrintStream gracefully");
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamCloseThrowsRuntimeException_shouldPropagateAndNotStopListener() {
        // GIVEN – a started listener whose PrintStream.close() throws IllegalStateException
        PrintStream mockPs = mock(PrintStream.class);
        doThrow(new IllegalStateException("close failed")).when(mockPs).close();
        listener.setPrintStream(mockPs);
        listener.setStarted(true);
        // WHEN / THEN – the exception propagates and the listener remains started
        IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, () -> listener.stop(), "stop() should propagate IllegalStateException from PrintStream.close()");
        Assertions.assertEquals("close failed", thrown.getMessage());
        // Verify that close() was attempted exactly once
        verify(mockPs, times(1)).close();
        // Because super.stop() must not have been executed, the started flag stays true
        Assertions.assertTrue(listener.isStarted(), "Listener must remain started (isStarted == true) when close() throws");
    }
}