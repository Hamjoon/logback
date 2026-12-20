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

/**
 * Tests the {@code removeRecoveryListener} method of {@link ResilientOutputStreamBase}.
 */
public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    @Test
    public void testRemoveRecoveryListener() throws IOException {
        // Create a minimal concrete instance of the abstract class.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openFile() throws IOException {
                // no‑op
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // no‑op
            }

            @Override
            public void write(int b) throws IOException {
                // no‑op
            }

            @Override
            public void write(byte[] b) throws IOException {
                // no‑op
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                // no‑op
            }

            @Override
            public void flush() throws IOException {
                // no‑op
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }
        };

        // Mock a RecoveryListener.
        RecoveryListener listener = Mockito.mock(RecoveryListener.class);

        // Register the listener, then remove it.
        ros.addRecoveryListener(listener);
        ros.removeRecoveryListener(listener);

        // Trigger a recovery event that would normally notify listeners.
        File dummyFile = new File("dummy.log");
        Exception dummyException = new Exception("dummy");
        ros.fireOnOpenFailure(dummyFile, dummyException);

        // Verify that the listener was *not* invoked after removal.
        Mockito.verify(listener, Mockito.never())
                .onOpenFailure(Mockito.any(File.class), Mockito.any(Exception.class));
        Mockito.verify(listener, Mockito.never())
                .onCloseFailure(Mockito.any(File.class), Mockito.any(Exception.class));
        Mockito.verify(listener, Mockito.never())
                .onWriteFailure(Mockito.any(File.class), Mockito.any(Exception.class));
    }
}
