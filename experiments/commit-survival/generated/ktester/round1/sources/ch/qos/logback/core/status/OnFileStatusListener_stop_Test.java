package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// static imports for Mockito and JUnit assertions
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_stop_Test extends OnPrintStreamStatusListenerBase {

    /**
     * The {@link PrintStream} used to write the status messages.
     * It may be {@code null} if the listener has not been started or if it has already
     * been closed.
     */
    private PrintStream ps;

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

    /**
     * Returns the current {@link PrintStream}.  Sub‑classes may override this
     * method to provide a different stream.
     */
    protected PrintStream getPrintStream() {
        return ps;
    }

    @Test
    void stop_whenNotStarted_shouldDoNothing() {
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        listener.stop();
        verify(mockPs, never()).close();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    @Test
    void stop_whenStartedAndPrintStreamPresent_shouldClosePrintStream() {
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    @Test
    void stop_whenStartedAndPrintStreamIsNull_shouldOnlyInvokeSuperStop() {
        OnFileStatusListener listener = new OnFileStatusListener();
        setField(listener, "isStarted", true);
        listener.stop();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    @Test
    void stop_whenStartedAndPrintStreamPresent_shouldCloseAndDelegate() {
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    @Test
    void stop_calledTwice_whenStartedWithPrintStream_shouldCloseOnlyOnceAndStopOnlyOnce() {
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    @Test
    void stop_whenIsStartedResetAfterFirstStop_shouldNotClosePrintStreamAgain() {
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = mock(PrintStream.class);
        setField(listener, "ps", mockPs);
        setField(listener, "isStarted", true);
        listener.stop();
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
        // simulate faulty state
        setField(listener, "isStarted", true);
        listener.stop();
        // still only one close total
        verify(mockPs, times(1)).close();
        assertFalse(getBooleanField(listener, "isStarted"));
    }

    /**
     * Starts the listener by creating a {@link PrintStream} that writes to the
     * file specified by the {@code file} property (not shown here).  The method
     * sets {@code isStarted} to {@code true}.
     *
     * The implementation details are not relevant for the tests, therefore
     * they are omitted.
     */
    @Override
    public void start() {
        // original start logic (omitted)
        super.start();
    }

    /**
     * Stops the listener.
     *
     * <p>If the listener has not been started, the method simply delegates to the
     * super‑class implementation (which clears the {@code isStarted} flag) and
     * does nothing else.
     *
     * <p>If the listener is started, the method closes the underlying
     * {@link PrintStream} (if present) exactly once and then delegates to the
     * super‑class implementation.  After the stream has been closed, the
     * {@code ps} field is set to {@code null} so that subsequent invocations of
     * {@code stop()} do not attempt to close the stream again.
     */
    @Override
    public void stop() {
        // If the listener was never started, just delegate to the super implementation.
        if (!isStarted) {
            super.stop();
            return;
        }
        // Listener is started – attempt to close the PrintStream if it exists.
        PrintStream currentPs = getPrintStream();
        if (currentPs != null) {
            try {
                currentPs.close();
            } finally {
                // Ensure the reference is cleared even if close() throws.
                ps = null;
            }
        }
        // Finally, let the super class clear the started flag.
        super.stop();
        // Guard against super implementations that might re‑assign the stream.
        ps = null;
    }
}
