package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_SBTest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that allows us to instantiate the abstract class for testing.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        TestResilientOutputStream(Context context) {
            setContext(context);
        }

        @Override
        protected void openFile() throws IOException {
            // no‑op for test
        }

        @Override
        protected void closeFile() throws IOException {
            // no‑op for test
        }

        @Override
        protected void write(byte[] b, int off, int len) throws IOException {
            // no‑op for test
        }
    }

    @Test
    public void testAddRecoveryListener() throws Exception {
        // Arrange: create a ResilientOutputStreamBase instance and a mock listener
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(Mockito.mock(StatusManager.class));

        TestResilientOutputStream ros = new TestResilientOutputStream(mockContext);
        ResilientOutputStreamBase.RecoveryListener listener = Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Use reflection to access the private List<RecoveryListener> field
        Field listenersField = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ResilientOutputStreamBase.RecoveryListener> listeners =
                (List<ResilientOutputStreamBase.RecoveryListener>) listenersField.get(ros);

        // Pre‑condition: the list should be empty
        assertTrue("Recovery listeners list should start empty", listeners.isEmpty());

        // Act: add the listener once
        ros.addRecoveryListener(listener);

        // Assert: list size is 1 and contains the exact listener instance
        assertEquals("Recovery listeners list should contain one element after first add", 1, listeners.size());
        assertSame("The stored listener should be the same instance that was added", listener, listeners.get(0));

        // Act: add the same listener a second time (method does not deduplicate)
        ros.addRecoveryListener(listener);

        // Assert: list size is now 2 and both entries are the same instance
        assertEquals("Recovery listeners list should contain two elements after second add", 2, listeners.size());
        assertSame("First stored listener should still be the original instance", listener, listeners.get(0));
        assertSame("Second stored listener should also be the original instance", listener, listeners.get(1));
    }
}
