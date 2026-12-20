package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link ResilientOutputStreamBase#removeRecoveryListener(RecoveryListener)}.
 */
public class ResilientOutputStreamBase_removeRecoveryListener_2_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that exposes the protected {@code fireOnError} method via {@code triggerError}.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        protected void openFile() throws IOException {
            // no‑op for testing
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op for testing
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            // no‑op for testing
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // return a harmless stream – it will never be used in this test
            return new ByteArrayOutputStream();
        }

        /**
         * Helper that forwards to the protected {@code fireOnError} method.
         *
         * @param e the exception to fire
         */
        void triggerError(IOException e) {
            fireOnError(e);
        }
    }

    @Test
    public void testRemoveRecoveryListener() throws IOException {
        // Arrange: create the test subject and a mock listener
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ResilientOutputStreamBase.RecoveryListener listener =
                Mockito.mock(ResilientOutputStreamBase.RecoveryListener.class);

        // Act: add the listener, then remove it
        ros.addRecoveryListener(listener);
        ros.removeRecoveryListener(listener);

        // Trigger an error – the removed listener must not be notified
        ros.triggerError(new IOException("simulated failure"));

        // Assert: the mock listener received no interactions
        verifyNoInteractions(listener);
    }
}
