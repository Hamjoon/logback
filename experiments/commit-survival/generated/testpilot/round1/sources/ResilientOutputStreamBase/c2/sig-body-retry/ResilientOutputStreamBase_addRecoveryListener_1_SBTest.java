package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.recovery.RecoveryListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_SBTest {

    @Test
    public void testAddRecoveryListener() throws Exception {
        // Create a minimal concrete instance of the abstract ResilientOutputStreamBase
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op
            }

            @Override
            public void write(byte[] b) {
                // no‑op
            }

            @Override
            public void write(byte[] b, int off, int len) {
                // no‑op
            }

            @Override
            public void flush() {
                // no‑op
            }

            @Override
            public void close() {
                // no‑op
            }

            @Override
            protected OutputStream openNewOutputStream() {
                // Return a dummy output stream; the test does not use it.
                return new ByteArrayOutputStream();
            }
        };

        // Mock a RecoveryListener
        RecoveryListener listener = Mockito.mock(RecoveryListener.class);

        // Invoke the method under test
        ros.addRecoveryListener(listener);

        // Use reflection to inspect the private 'recoveryListeners' field
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> listeners = (List<RecoveryListener>) field.get(ros);

        // Verify that the listener was added
        assertEquals("Listener list size should be 1 after adding a listener", 1, listeners.size());
        assertSame("The added listener should be the same instance that was passed", listener, listeners.get(0));
    }
}
