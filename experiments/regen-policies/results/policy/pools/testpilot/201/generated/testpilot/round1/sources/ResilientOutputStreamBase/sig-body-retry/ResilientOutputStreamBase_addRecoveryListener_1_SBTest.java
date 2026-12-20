package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_SBTest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that satisfies the abstract contract without performing any real I/O.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream dummy = new ByteArrayOutputStream();

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a dummy stream – no real file handling.
            return dummy;
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // No‑op for the test.
        }

        @Override
        protected OutputStream getOutputStream() {
            return dummy;
        }

        // The base class already implements Context handling; we just expose it.
        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }
    }

    @Test
    public void testAddRecoveryListener() throws Exception {
        // Arrange: create the object under test
        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        // Obtain the RecoveryListener interface via reflection (it may be package‑private)
        Class<?> listenerInterface = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryListener");

        // Create a mock of the listener interface
        Object listenerMock = Mockito.mock((Class) listenerInterface);

        // Act: invoke addRecoveryListener reflectively (to avoid compile‑time dependency)
        Method addListenerMethod = ResilientOutputStreamBase.class
                .getMethod("addRecoveryListener", listenerInterface);
        addListenerMethod.invoke(ros, listenerMock);

        // Use reflection to obtain the private List holding the listeners
        Field listenersField = ResilientOutputStreamBase.class
                .getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> listeners = (List<Object>) listenersField.get(ros);

        // Assert: the list contains exactly the listener we added
        assertNotNull("Recovery listeners list should not be null", listeners);
        assertEquals("Exactly one listener should have been added", 1, listeners.size());
        assertTrue("The added listener should be present in the list", listeners.contains(listenerMock));
    }
}
