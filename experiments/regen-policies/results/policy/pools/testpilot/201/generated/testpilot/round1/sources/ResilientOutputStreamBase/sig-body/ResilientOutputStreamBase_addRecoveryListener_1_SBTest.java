package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_SBTest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that satisfies the abstract contract without performing any real I/O.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream dummy = new ByteArrayOutputStream();

        @Override
        protected void openFile() throws IOException {
            // no‑op for the test
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op for the test
        }

        @Override
        protected OutputStream getOutputStream() {
            return dummy;
        }

        // The following methods are optional in newer Logback versions;
        // they are overridden as no‑ops to keep the class concrete.
        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }

        @Override
        public void setStatusManager(StatusManager statusManager) {
            super.setStatusManager(statusManager);
        }
    }

    @Test
    public void testAddRecoveryListener() throws Exception {
        // Arrange: create the object under test and a mock listener
        DummyResilientOutputStream ros = new DummyResilientOutputStream();
        ResilientOutputStreamBase.RecoveryListener listener = Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Act: add the listener
        ros.addRecoveryListener(listener);

        // Use reflection to obtain the private List holding the listeners
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> listeners = (List<ResilientOutputStreamBase.RecoveryListener>) f.get(ros);

        // Assert: the list contains exactly the listener we added
        assertNotNull("Recovery listeners list should not be null", listeners);
        assertEquals("Exactly one listener should have been added", 1, listeners.size());
        assertTrue("The added listener should be present in the list", listeners.contains(listener));
    }
}
