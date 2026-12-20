package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase.RecoveryListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    /**
     * Verify that {@code removeRecoveryListener} correctly removes a previously
     * registered listener and that removing a non‑registered listener has no effect.
     */
    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            // No‑op implementations of the abstract members.
            @Override
            protected void openFile() { /* nothing */ }

            @Override
            protected void closeOutputStream() { /* nothing */ }

            @Override
            public void write(int b) { /* nothing */ }
        };

        // Mock two listeners that will be added.
        RecoveryListener listener1 = Mockito.mock(RecoveryListener.class);
        RecoveryListener listener2 = Mockito.mock(RecoveryListener.class);
        // A third listener that will never be added.
        RecoveryListener listener3 = Mockito.mock(RecoveryListener.class);

        // Register the first two listeners.
        ros.addRecoveryListener(listener1);
        ros.addRecoveryListener(listener2);

        // Use reflection to obtain the internal list of listeners.
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> listeners = (List<RecoveryListener>) f.get(ros);

        // Verify that both listeners are present.
        assertEquals("Two listeners should be registered", 2, listeners.size());
        assertTrue("listener1 should be present", listeners.contains(listener1));
        assertTrue("listener2 should be present", listeners.contains(listener2));

        // Remove listener1 and verify the list is updated.
        ros.removeRecoveryListener(listener1);
        assertEquals("One listener should remain after removal", 1, listeners.size());
        assertFalse("listener1 should have been removed", listeners.contains(listener1));
        assertTrue("listener2 should still be present", listeners.contains(listener2));

        // Attempt to remove a listener that was never added; list size must stay unchanged.
        ros.removeRecoveryListener(listener3);
        assertEquals("Removing a non‑registered listener must not change size", 1, listeners.size());
        assertTrue("listener2 must still be present", listeners.contains(listener2));
    }
}
