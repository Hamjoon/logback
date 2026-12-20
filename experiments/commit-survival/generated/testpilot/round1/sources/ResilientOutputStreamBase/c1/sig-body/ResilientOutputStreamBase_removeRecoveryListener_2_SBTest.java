package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_removeRecoveryListener_2_SBTest {

    // Minimal concrete subclass exposing the protected fire methods
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        @Override
        protected void openFile() throws IOException {
            // no‑op for testing
        }

        @Override
        protected void closeFile() throws IOException {
            // no‑op for testing
        }

        @Override
        public void write(int b) throws IOException {
            // no‑op for testing
        }

        // expose protected fire methods for the test
        void triggerOpen() {
            super.fireOnOpen();
        }

        void triggerClose() {
            super.fireOnClose();
        }

        void triggerError(IOException e) {
            super.fireOnError(e);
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
