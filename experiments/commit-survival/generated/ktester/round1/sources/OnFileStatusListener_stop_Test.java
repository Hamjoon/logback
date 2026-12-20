package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_stop_Test {

    /**
     * Helper that sets a (possibly non‑public) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field might be declared in a superclass
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set field '" + fieldName + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
        }
    }

    /**
     * Helper that reads a (possibly non‑public) boolean field via reflection.
     */
    private static boolean getBooleanField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getBoolean(target);
        } catch (NoSuchFieldException e) {
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.getBoolean(target);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to read field '" + fieldName + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to read field '" + fieldName + "'", e);
        }
    }

    @Test
    void stop_whenNotStarted_shouldDoNothing() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        // inject mock PrintStream
        setField(listener, "ps", mockPs);
        // isStarted remains false (default)
        // WHEN
        listener.stop();
        // THEN
        // no close call
        verify(mockPs, never()).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should remain not started");
    }

    @Test
    void stop_whenStartedAndPrintStreamPresent_shouldClosePrintStream() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        // inject mock PrintStream
        setField(listener, "ps", mockPs);
        // simulate a started listener
        setField(listener, "isStarted", true);
        // WHEN
        listener.stop();
        // THEN
        // close must be invoked exactly once
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should be marked as stopped after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamIsNull_shouldOnlyInvokeSuperStop() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        // ps stays null
        // simulate a started listener
        setField(listener, "isStarted", true);
        // WHEN
        listener.stop();
        // THEN
        // No PrintStream to close, so nothing to verify on a mock.
        // The only observable effect of super.stop() is that isStarted becomes false.
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should be marked as stopped after stop()");
    }

    @Test
    void stop_whenStartedAndPrintStreamPresent_shouldCloseAndDelegate() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        // inject mock PrintStream
        setField(listener, "ps", mockPs);
        // simulate a started listener
        setField(listener, "isStarted", true);
        // WHEN
        listener.stop();
        // THEN
        // close must be invoked exactly once
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should be marked as stopped after stop()");
    }

    @Test
    void stop_calledTwice_whenStartedWithPrintStream_shouldCloseOnlyOnceAndStopOnlyOnce() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        // WHEN – first invocation
        listener.stop();
        // THEN – after first call
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should be stopped after first stop()");
        // WHEN – second invocation (should be a no‑op)
        listener.stop();
        // THEN – after second call
        // still only one close
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should remain stopped after second stop()");
    }

    @Test
    void stop_whenIsStartedResetAfterFirstStop_shouldNotClosePrintStreamAgain() {
        // GIVEN
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        // FIRST stop – normal behaviour
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
        // MANUALLY set isStarted back to true (simulating a faulty state)
        setField(listener, "isStarted", true);
        // SECOND stop – should recognise that the stream is already closed
        listener.stop();
        // THEN – close must still have been called only once in total
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"), "Listener should be stopped after the second stop()");
    }
}
