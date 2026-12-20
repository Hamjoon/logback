package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that
     * supplies the abstract {@code openNewOutputStream()} method and
     * exposes the protected fire‑methods for the test.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /** a dummy underlying stream – never really used in this test */
        private final OutputStream dummy = new ByteArrayOutputStream();

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Return a harmless stream; the test never writes to it.
            return dummy;
        }

        @Override
        public void write(int b) {
            // No‑op – we are only interested in the listener callbacks.
        }

        // expose the protected fire methods for the test
        void triggerOpen() {
            fireOnOpen();
        }

        void triggerClose() {
            fireOnClose();
        }

        void triggerError(IOException e) {
            fireOnError(e);
        }
    }

    @Test
    public void testRemoveRecoveryListener() throws Exception {
        // Arrange: create the test stream and a mock listener
        TestResilientOutputStreamBase stream = new TestResilientOutputStreamBase();
        RecoveryListener mockListener = mock(RecoveryListener.class);

        // Add the listener and verify it receives an event
        stream.addRecoveryListener(mockListener);
        stream.triggerOpen();
        verify(mockListener, times(1)).onOpen(stream);
        reset(mockListener);

        // Act: remove the listener
        stream.removeRecoveryListener(mockListener);

        // Assert: the removed listener must not receive any further events
        stream.triggerOpen();
        stream.triggerClose();
        stream.triggerError(new IOException("test"));
        verifyNoInteractions(mockListener);
    }
}
