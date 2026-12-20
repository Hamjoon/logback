package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    /**
     * Verify that {@code removeRecoveryListener} actually removes the supplied listener
     * from the internal {@code recoveryListeners} collection.
     */
    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract class and two
        // mock listeners.
        // --------------------------------------------------------------------
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        ResilientOutputStreamBase.RecoveryListener listener1 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);
        ResilientOutputStreamBase.RecoveryListener listener2 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // add both listeners so we can later verify that only the requested one is removed
        ros.addRecoveryListener(listener1);
        ros.addRecoveryListener(listener2);

        // --------------------------------------------------------------------
        // Act – remove the first listener.
        // --------------------------------------------------------------------
        ros.removeRecoveryListener(listener1);

        // --------------------------------------------------------------------
        // Assert – use reflection to inspect the private list.
        // --------------------------------------------------------------------
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> list =
                (List<ResilientOutputStreamBase.RecoveryListener>) f.get(ros);

        // The list must still contain listener2 but not listener1.
        assertFalse("listener1 should have been removed", list.contains(listener1));
        assertTrue("listener2 should still be present", list.contains(listener2));
        assertEquals("Exactly one listener should remain", 1, list.size());

        // Removing a listener that is not present must be a no‑op and must not throw.
        ros.removeRecoveryListener(listener1); // already removed
        assertEquals("List size must stay unchanged after removing a non‑existent listener",
                1, list.size());
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that provides
     * no‑op implementations of the abstract methods. This allows us to instantiate
     * the class without pulling in any I/O behaviour.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        protected void openFile() throws IOException {
            // no‑op for testing
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op for testing
        }

        @Override
        public void write(int b) throws IOException {
            // no‑op for testing
        }

        // The ContextAware methods are already implemented in ResilientOutputStreamBase,
        // so we do not need to override them here.
    }
}
