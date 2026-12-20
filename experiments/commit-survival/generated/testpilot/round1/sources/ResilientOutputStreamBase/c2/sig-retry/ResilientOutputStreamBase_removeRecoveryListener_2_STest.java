package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#removeRecoveryListener(RecoveryListener)}.
 */
public class ResilientOutputStreamBase_removeRecoveryListener_2_STest {

    /**
     * Verifies that a listener removed via {@code removeRecoveryListener} is no longer
     * invoked when a write‑failure event is fired.
     */
    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // ----- arrange -------------------------------------------------------
        // concrete subclass that implements the only abstract method and
        // exposes the protected fireOnWriteFailure method for testing
        class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
            @Override
            protected OutputStream openNewOutputStream() throws java.io.IOException {
                // a harmless in‑memory stream – we never actually write to it in this test
                return new ByteArrayOutputStream();
            }

            // expose the protected fire method for testing
            public void triggerWriteFailure(Exception e) {
                super.fireOnWriteFailure(e);
            }
        }

        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        // mock Context and its StatusManager (required by the base class)
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);

        // mock a RecoveryListener
        ResilientOutputStreamBase.RecoveryListener listener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // add the listener, then remove it
        ros.addRecoveryListener(listener);
        ros.removeRecoveryListener(listener);

        // ----- act -----------------------------------------------------------
        // fire a write‑failure event; the removed listener must not be called
        ros.triggerWriteFailure(new RuntimeException("simulated write failure"));

        // ----- assert ---------------------------------------------------------
        // verify that the listener's onWriteFailure method was never invoked
        Mockito.verify(listener, Mockito.never())
               .onWriteFailure(Mockito.any(Exception.class));

        // also verify that no other callback methods were invoked
        Mockito.verify(listener, Mockito.never())
               .onOpenFailure(Mockito.any(Exception.class));
        Mockito.verify(listener, Mockito.never())
               .onCloseFailure(Mockito.any(Exception.class));
    }
}
