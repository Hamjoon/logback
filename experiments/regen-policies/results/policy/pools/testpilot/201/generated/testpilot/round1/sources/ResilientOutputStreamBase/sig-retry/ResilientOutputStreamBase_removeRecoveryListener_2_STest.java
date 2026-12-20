package ch.qos.logback.core.recovery;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link ResilientOutputStreamBase#removeRecoveryListener(RecoveryListener)}.
 */
public class ResilientOutputStreamBase_removeRecoveryListener_2_STest {

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that provides
     * no‑op implementations of the abstract methods. This allows us to instantiate
     * the class without dealing with actual I/O.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a dummy OutputStream that simply discards everything.
            return new OutputStream() {
                @Override
                public void write(int b) throws IOException {
                    // discard
                }
            };
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op
        }

        @Override
        public void write(int b) {
            // Keep the original behaviour of ResilientOutputStreamBase but
            // swallow any IOException (there is none in this test scenario).
            try {
                super.write(b);
            } catch (IOException ignored) {
                // ignore for the purpose of the test
            }
        }
    }

    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // Arrange: create the test instance and a mock listener
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ResilientOutputStreamBase.RecoveryListener listener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Act: add the listener
        ros.addRecoveryListener(listener);

        // Use reflection to obtain the internal list of listeners
        Field listenersField = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> listeners =
                (List<ResilientOutputStreamBase.RecoveryListener>) listenersField.get(ros);

        // Assert: the listener is present after addition
        assertTrue("Listener should have been added", listeners.contains(listener));

        // Act: remove the listener
        ros.removeRecoveryListener(listener);

        // Assert: the listener is no longer present
        assertFalse("Listener should have been removed", listeners.contains(listener));

        // Act & Assert: removing the same listener again must be a no‑op and must not throw
        ros.removeRecoveryListener(listener);
        assertTrue("Listener list should remain empty after second removal", listeners.isEmpty());
    }
}
