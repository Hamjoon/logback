package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_stop_Test {

    private TestableOnFileStatusListener listener;

    /**
     * Test‑specific subclass that exposes the internal mutable state.
     */
    private static class TestableOnFileStatusListener extends OnFileStatusListener {

        void setStarted(boolean started) {
            // {@code isStarted} is defined in the superclass {@code OnPrintStreamStatusListenerBase}
            // as a protected field, therefore it is directly accessible here.
            this.isStarted = started;
        }

        @Override
        public boolean isStarted() {
            return this.isStarted;
        }

        void setPrintStream(PrintStream ps) {
            this.ps = ps;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        listener = new TestableOnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure that any real PrintStream opened by the listener is closed.
        // This is defensive – in our tests we either mock the stream or let the
        // listener close it via stop().
        if (listener.isStarted()) {
            listener.stop();
        }
    }

    @Test
    void stop_whenNotStarted_shouldDoNothing() {
        // GIVEN – listener has never been started and a mock PrintStream is injected
        PrintStream mockPs = mock(PrintStream.class);
        listener.setPrintStream(mockPs);
        listener.setStarted(false);
        // WHEN
        listener.stop();
        // THEN – the PrintStream must not be closed and the listener remains not started
        verify(mockPs, never()).close();
        Assertions.assertFalse(listener.isStarted(), "Listener should remain not started after stop() when it was never started");
    }

    @Test
    void stop_whenStartedAndPrintStreamNotNull_shouldClosePrintStream() {
        // GIVEN – listener is started and holds a mock PrintStream
        PrintStream mockPs = mock(PrintStream.class);
        listener.setPrintStream(mockPs);
        listener.setStarted(true);
        // WHEN
        listener.stop();
        // THEN – the PrintStream must be closed exactly once and the listener is stopped
        verify(mockPs, times(1)).close();
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamNull_shouldNotThrow() {
        // GIVEN – listener is started but the PrintStream is null
        listener.setPrintStream(null);
        listener.setStarted(true);
        // WHEN / THEN – stop must not throw any exception
        Assertions.assertDoesNotThrow(() -> listener.stop(), "stop() should handle a null PrintStream gracefully");
        // The listener should still be stopped (super.stop() is expected to clear the flag)
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamNotNull_shouldClosePrintStreamAndStopListener() {
        // GIVEN – listener is started and holds a mock PrintStream
        PrintStream mockPs = mock(PrintStream.class);
        listener.setPrintStream(mockPs);
        listener.setStarted(true);
        // WHEN
        listener.stop();
        // THEN – the PrintStream is closed once and the listener is stopped (isStarted == false)
        verify(mockPs, times(1)).close();
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after successful stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamNull_shouldNotThrowAndStopListener() {
        // GIVEN – listener is started but the PrintStream is null
        listener.setPrintStream(null);
        listener.setStarted(true);
        // WHEN / THEN – stop must not throw any exception and must stop the listener
        Assertions.assertDoesNotThrow(() -> listener.stop(), "stop() should handle a null PrintStream gracefully");
        Assertions.assertFalse(listener.isStarted(), "Listener should be stopped (isStarted == false) after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamCloseThrowsRuntimeException_shouldPropagateAndNotStopListener() {
        // GIVEN – a started listener with a PrintStream whose close() throws IllegalStateException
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
