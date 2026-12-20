package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the {@code removeRecoveryListener} method of {@link ResilientOutputStreamBase}.
 */
public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    @Test
    public void testRemoveRecoveryListener() throws IOException {
        // Create a minimal concrete instance of the abstract class.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless in‑memory stream.
                return new ByteArrayOutputStream();
            }

            // expose the protected fire method for the test
            public void triggerOpenFailure(File file, Exception e) {
                fireOnOpenFailure(file, e);
            }
        };

        // Mock a RecoveryListener (nested interface inside ResilientOutputStreamBase).
        ResilientOutputStreamBase.RecoveryListener listener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Register the listener, then remove it.
        ros.addRecoveryListener(listener);
        ros.removeRecoveryListener(listener);

        // Trigger a recovery event that would normally notify listeners.
        File dummyFile = new File("dummy.log");
        Exception dummyException = new Exception("dummy");
        ((ResilientOutputStreamBase) ros).triggerOpenFailure(dummyFile, dummyException);

        // Verify that the listener was *not* invoked after removal.
        Mockito.verify(listener, Mockito.never())
                .onOpenFailure(Mockito.any(File.class), Mockito.any(Exception.class));
        Mockito.verify(listener, Mockito.never())
                .onCloseFailure(Mockito.any(File.class), Mockito.any(Exception.class));
        Mockito.verify(listener, Mockito.never())
                .onWriteFailure(Mockito.any(File.class), Mockito.any(Exception.class));
    }
}
