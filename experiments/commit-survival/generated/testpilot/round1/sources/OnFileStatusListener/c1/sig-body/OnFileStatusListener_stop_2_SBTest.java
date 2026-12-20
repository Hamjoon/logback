package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import java.io.PrintStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnFileStatusListener_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create the listener instance
        OnFileStatusListener listener = new OnFileStatusListener();

        // ---- Scenario 1: listener is started and has a PrintStream ----
        // Mock a PrintStream
        PrintStream mockPs = mock(PrintStream.class);

        // Use reflection to set the private fields 'isStarted' and 'ps'
        Field startedField = OnFileStatusListener.class.getDeclaredField("isStarted");
        startedField.setAccessible(true);
        startedField.setBoolean(listener, true);

        Field psField = OnFileStatusListener.class.getDeclaredField("ps");
        psField.setAccessible(true);
        psField.set(listener, mockPs);

        // Invoke stop()
        listener.stop();

        // Verify that the PrintStream was closed and the listener is no longer started
        verify(mockPs, times(1)).close();
        assertFalse("Listener should be stopped (isStarted = false)", startedField.getBoolean(listener));

        // ---- Scenario 2: listener is NOT started (early‑return) ----
        // Reset mock interactions
        reset(mockPs);

        // Set isStarted to false again, keep the same mock PrintStream
        startedField.setBoolean(listener, false);
        psField.set(listener, mockPs);

        // Invoke stop() – should return immediately without closing the stream
        listener.stop();

        // Verify that close() was NOT called
        verify(mockPs, never()).close();
        // isStarted should remain false
        assertFalse("Listener should remain stopped (isStarted = false)", startedField.getBoolean(listener));
    }
}
