package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addRecoveryListener_1_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase} so that we can
     * instantiate it and exercise {@code addRecoveryListener}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        /**
         * The base class expects a concrete {@link OutputStream} to be returned.
         * For the purpose of this test we return a dummy stream that simply discards
         * any bytes written to it.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return new OutputStream() {
                @Override
                public void write(int b) {
                    // discard
                }
            };
        }

        /**
         * The {@code write(int)} method in {@link ResilientOutputStreamBase} does **not**
         * declare {@code throws IOException}, therefore the overriding method must match
         * that signature exactly.
         */
        @Override
        public void write(int b) {
            // no‑op for the test
        }
    }

    @Test
    public void testAddRecoveryListener() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ResilientOutputStreamBase instance with a mock
        // Context/StatusManager so that internal logging does not interfere.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext); // ContextAwareBase method

        // -----------------------------------------------------------------
        // Verify the internal listener collection is initially null (the
        // implementation lazily creates it on first add).
        // -----------------------------------------------------------------
        Field listenersField = ResilientOutputStreamBase.class
                .getDeclaredField("recoveryListeners");
        listenersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> before = (List<RecoveryListener>) listenersField.get(ros);
        assertNull("listener list should be null before any add", before);

        // -----------------------------------------------------------------
        // Act – add a mock RecoveryListener.
        // -----------------------------------------------------------------
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);
        ros.addRecoveryListener(mockListener);

        // -----------------------------------------------------------------
        // Assert – the internal list is now non‑null and contains the listener.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<RecoveryListener> after = (List<RecoveryListener>) listenersField.get(ros);
        assertNotNull("listener list should be instantiated after add", after);
        assertEquals("listener list should contain exactly one element", 1, after.size());
        assertSame("the stored listener should be the one we added", mockListener, after.get(0));

        // -----------------------------------------------------------------
        // Additionally verify that adding a listener does not generate any
        // status messages (i.e., no error or info statuses are added).
        // -----------------------------------------------------------------
        Mockito.verifyNoInteractions(mockStatusManager);
    }
}
