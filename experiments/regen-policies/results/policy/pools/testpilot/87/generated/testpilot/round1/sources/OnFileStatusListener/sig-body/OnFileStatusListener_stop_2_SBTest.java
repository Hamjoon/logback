package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@code stop()} method of {@link OnFileStatusListener}.
 * The test verifies that:
 * <ul>
 *   <li>When the listener is not started, {@code stop()} does nothing (no stream is closed).</li>
 *   <li>When the listener is started, {@code stop()} closes the underlying {@link PrintStream}
 *       and marks the listener as not started.</li>
 * </ul>
 */
public class OnFileStatusListener_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // Mock an OutputStream so we can verify close() is invoked
        OutputStream mockedOut = Mockito.mock(OutputStream.class);
        PrintStream ps = new PrintStream(mockedOut);

        // Use reflection to inject the PrintStream into the private field 'ps'
        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, ps);

        // Helper to set the internal started flag (field name may be 'isStarted' or 'started')
        Field startedField;
        try {
            startedField = OnFileStatusListener.class.getSuperclass().getDeclaredField("isStarted");
        } catch (NoSuchFieldException e) {
            startedField = OnFileStatusListener.class.getSuperclass().getDeclaredField("started");
        }
        startedField.setAccessible(true);

        // -------------------------------------------------
        // 1. Listener NOT started – stop() should be a no‑op
        // -------------------------------------------------
        startedField.setBoolean(listener, false);
        listener.stop();

        // Verify that the underlying stream was NOT closed
        Mockito.verify(mockedOut, Mockito.never()).close();

        // -------------------------------------------------
        // 2. Listener started – stop() should close stream and clear flag
        // -------------------------------------------------
        startedField.setBoolean(listener, true);
        listener.stop();

        // Verify that the underlying stream was closed exactly once
        Mockito.verify(mockedOut, Mockito.times(1)).close();

        // Verify that the listener is now marked as not started
        boolean isStartedAfterStop = startedField.getBoolean(listener);
        assertThat(isStartedAfterStop, Matchers.is(false));
    }
}
