package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    /**
     * Verify that {@code removeRecoveryListener} correctly removes a previously
     * registered listener and that removing a non‑registered listener has no effect.
     */
    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete instance of the abstract class.
        // --------------------------------------------------------------------
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openNewOutputStream() throws IOException {
                // no‑op for the test
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // no‑op for the test
            }
        };

        // --------------------------------------------------------------------
        // 2. Obtain the runtime class of the nested RecoveryListener interface.
        // --------------------------------------------------------------------
        Class<?> listenerClass = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryListener");

        // --------------------------------------------------------------------
        // 3. Create three mock listeners (two will be added, one will stay unused).
        // --------------------------------------------------------------------
        Object listener1 = Mockito.mock(listenerClass);
        Object listener2 = Mockito.mock(listenerClass);
        Object listener3 = Mockito.mock(listenerClass);

        // --------------------------------------------------------------------
        // 4. Use reflection to invoke the public addRecoveryListener method.
        // --------------------------------------------------------------------
        Method addMethod = ResilientOutputStreamBase.class
                .getMethod("addRecoveryListener", listenerClass);
        addMethod.invoke(ros, listener1);
        addMethod.invoke(ros, listener2);

        // --------------------------------------------------------------------
        // 5. Access the internal list of listeners via reflection.
        // --------------------------------------------------------------------
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> listeners = (List<Object>) f.get(ros);

        // --------------------------------------------------------------------
        // 6. Verify that both listeners are present.
        // --------------------------------------------------------------------
        assertEquals("Two listeners should be registered", 2, listeners.size());
        assertTrue("listener1 should be present", listeners.contains(listener1));
        assertTrue("listener2 should be present", listeners.contains(listener2));

        // --------------------------------------------------------------------
        // 7. Remove listener1 and verify the list is updated.
        // --------------------------------------------------------------------
        Method removeMethod = ResilientOutputStreamBase.class
                .getMethod("removeRecoveryListener", listenerClass);
        removeMethod.invoke(ros, listener1);

        assertEquals("One listener should remain after removal", 1, listeners.size());
        assertFalse("listener1 should have been removed", listeners.contains(listener1));
        assertTrue("listener2 should still be present", listeners.contains(listener2));

        // --------------------------------------------------------------------
        // 8. Attempt to remove a listener that was never added; list size must stay unchanged.
        // --------------------------------------------------------------------
        removeMethod.invoke(ros, listener3);
        assertEquals("Removing a non‑registered listener must not change size", 1, listeners.size());
        assertTrue("listener2 must still be present", listeners.contains(listener2));
    }
}
