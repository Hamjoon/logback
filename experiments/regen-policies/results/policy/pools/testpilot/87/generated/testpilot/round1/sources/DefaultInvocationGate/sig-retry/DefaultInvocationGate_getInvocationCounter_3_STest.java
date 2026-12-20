package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link DefaultInvocationGate#getInvocationCounter()}.
 *
 * The original test failed because the {@code isOpen()} and {@code close()}
 * methods are not visible (they are package‑private in the version of
 * Logback used for the kata).  To keep the test independent of the method
 * visibility we invoke them via reflection.
 */
public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() throws Exception {
        // -----------------------------------------------------------------
        // Prepare reflective access to the gate's API
        // -----------------------------------------------------------------
        Method isOpenMethod = DefaultInvocationGate.class.getDeclaredMethod("isOpen");
        Method closeMethod = DefaultInvocationGate.class.getDeclaredMethod("close");
        isOpenMethod.setAccessible(true);
        closeMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // Create a fresh gate – the counter should start at 0
        // -----------------------------------------------------------------
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Initial counter must be zero", 0L, gate.getInvocationCounter());

        // -----------------------------------------------------------------
        // Each successful call to isOpen() must increment the counter by one
        // -----------------------------------------------------------------
        for (int i = 1; i <= 5; i++) {
            // invoke isOpen() reflectively
            Boolean open = (Boolean) isOpenMethod.invoke(gate);
            assertTrue("Gate should be open before it is closed", open);
            assertEquals(
                    "Counter should reflect number of successful isOpen() calls",
                    (long) i,
                    gate.getInvocationCounter()
            );
        }

        // -----------------------------------------------------------------
        // Close the gate – further calls to isOpen() must return false and
        // must NOT increment the counter
        // -----------------------------------------------------------------
        closeMethod.invoke(gate);
        Boolean stillOpen = (Boolean) isOpenMethod.invoke(gate);
        assertFalse("Gate must be closed after close()", stillOpen);

        long counterAfterClose = gate.getInvocationCounter();

        // Even if we call isOpen() again (it will return false), the counter
        // must stay unchanged
        Boolean againOpen = (Boolean) isOpenMethod.invoke(gate);
        assertFalse("Gate remains closed on subsequent checks", againOpen);
        assertEquals(
                "Counter must not increase after the gate is closed",
                counterAfterClose,
                gate.getInvocationCounter()
        );
    }
}
