package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for instantiation in the test. All abstract methods are
     * implemented as no‑ops because the test only exercises listener
     * management.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {

        DummyResilientOutputStream(Context context) {
            setContext(context);
        }

        @Override
        protected void openFile() throws IOException {
            // no‑op
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a harmless stream; it will never be used in this test.
            return new ByteArrayOutputStream();
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            // no‑op
        }

        @Override
        public void flush() {
            // no‑op – base class does not declare IOException
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // Arrange – create a dummy ResilientOutputStreamBase and a mock listener
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        DummyResilientOutputStream ros = new DummyResilientOutputStream(mockContext);
        ResilientOutputStreamBase.RecoveryListener listener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Use reflection to obtain the internal listener list
        Field listenersField = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> listeners =
                (List<ResilientOutputStreamBase.RecoveryListener>) listenersField.get(ros);

        // Pre‑condition: list should be empty
        assertTrue(listeners.isEmpty());

        // Act – add the listener and verify it is stored
        ros.addRecoveryListener(listener);
        assertEquals(1, listeners.size());
        assertTrue(listeners.contains(listener));

        // Act – remove the listener and verify the list is empty again
        ros.removeRecoveryListener(listener);
        assertTrue(listeners.isEmpty());

        // Act – attempt to remove a listener that is not present (should be a no‑op, no exception)
        ResilientOutputStreamBase.RecoveryListener anotherListener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);
        ros.removeRecoveryListener(anotherListener);
        // List should remain empty
        assertTrue(listeners.isEmpty());
    }
}
