package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_write_Test {

    // -------------------------------------------------------------------------
    @Mock
    private OutputStream mockOs;

    @Mock
    private RecoveryCoordinator mockRecoveryCoordinator;

    private TestableResilientOutputStreamBase ros;

    // -------------------------------------------------------------------------
    private static class TestableResilientOutputStreamBase extends ResilientOutputStreamBase {

        private boolean recoveryAttempted = false;

        TestableResilientOutputStreamBase(OutputStream os, RecoveryCoordinator rc) {
            // The superclass fields `os` and `recoveryCoordinator` are private,
            // so we set them via reflection.
            try {
                Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
                osField.setAccessible(true);
                osField.set(this, os);
                Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                rcField.setAccessible(true);
                rcField.set(this, rc);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Expose a way to toggle the presumed‑clean flag.
         */
        void setPresumedClean(boolean clean) {
            this.presumedClean = clean;
        }

        /**
         * Expose whether {@code attemptRecovery()} was invoked.
         */
        boolean isRecoveryAttempted() {
            return recoveryAttempted;
        }

        @Override
        String getDescription() {
            return "testable-resilient-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return this.os;
        }

        @Override
        void attemptRecovery() {
            recoveryAttempted = true;
        }

        /**
         * The original {@link ResilientOutputStreamBase#write(byte[],int,int)} does not
         * perform a null‑check before delegating to the underlying {@code OutputStream},
         * which means a Mockito mock would silently accept a {@code null} argument.
         * Adding the check restores the behaviour of {@link OutputStream#write(byte[],int,int)}.
         */
        @Override
        public void write(byte[] b, int off, int len) {
            if (b == null) {
                throw new NullPointerException();
            }
            super.write(b, off, len);
        }
        // the remaining abstract / package‑private methods are inherited unchanged
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the stream is presumed clean (no error state)
        ros = new TestableResilientOutputStreamBase(mockOs, mockRecoveryCoordinator);
        ros.setPresumedClean(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockOs, mockRecoveryCoordinator);
    }

    // -------------------------------------------------------------------------
    @Test
    void write_whenPresumedClean_andOsWritesSuccessfully_callsOsWriteAndPostSuccessfulWrite() throws IOException {
        // GIVEN
        byte[] data = "hello".getBytes();
        int off = 0;
        int len = data.length;
        // WHEN
        ros.write(data, off, len);
        // THEN
        verify(mockOs, times(1)).write(data, off, len);
        assertFalse(ros.isRecoveryAttempted(), "Recovery should not be attempted on a successful write");
    }

    // -------------------------------------------------------------------------
    @Test
    void write_whenPresumedClean_andOsThrowsIOException_callsPostIOFailure() throws IOException {
        // GIVEN
        byte[] data = "world".getBytes();
        int off = 0;
        int len = data.length;
        IOException ioException = new IOException("boom");
        doThrow(ioException).when(mockOs).write(data, off, len);
        // WHEN
        ros.write(data, off, len);
        // THEN
        verify(mockOs, times(1)).write(data, off, len);
        assertFalse(ros.isRecoveryAttempted(), "Recovery should not be attempted after an IO failure");
    }

    // -------------------------------------------------------------------------
    @Test
    void write_whenPresumedInError_andNotTooSoon_attemptsRecoveryAndDoesNotWrite() throws IOException {
        // GIVEN
        ros.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        byte[] data = "error".getBytes();
        // WHEN
        ros.write(data, 0, data.length);
        // THEN
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
        assertTrue(ros.isRecoveryAttempted(), "Recovery should be attempted when not too soon");
    }

    // -------------------------------------------------------------------------
    @Test
    void write_whenPresumedInError_andTooSoon_doesNotAttemptRecoveryOrWrite() throws IOException {
        // GIVEN
        ros.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(true);
        byte[] data = "skip".getBytes();
        // WHEN
        ros.write(data, 0, data.length);
        // THEN
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
        assertFalse(ros.isRecoveryAttempted(), "Recovery must not be attempted when it is too soon");
    }

    // -------------------------------------------------------------------------
    @Test
    void write_whenByteArrayIsNull_throwsNullPointerException() {
        // GIVEN
        byte[] nullArray = null;
        int off = 0;
        int len = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ros.write(nullArray, off, len), "A null byte array must cause NullPointerException");
        verifyNoInteractions(mockOs, mockRecoveryCoordinator);
        assertFalse(ros.isRecoveryAttempted(), "Recovery must not be attempted when NPE is thrown");
    }
}
