package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_close_Test {

    @Mock
    private OutputStream mockOs;

    private TestResilientOutputStreamBase subject;

    /**
     * A minimal concrete implementation of the abstract class under test.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not used in the close() tests.
            return null;
        }

        @Override
        public void addRecoveryListener(RecoveryListener listener) {
            // No‑op for this test.
        }

        @Override
        public void addStatus(Status status) {
            // No‑op for this test.
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            // No‑op for this test.
        }

        @Override
        void attemptRecovery() {
            // No‑op for this test.
        }

        @Override
        public void flush() {
            // No‑op for this test.
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void postIOFailure(IOException e) {
            // No‑op for this test.
        }

        @Override
        public void removeRecoveryListener(RecoveryListener listener) {
            // No‑op for this test.
        }

        @Override
        public void setContext(Context context) {
            // No‑op for this test.
        }

        @Override
        public void write(byte[] b, int off, int len) {
            // No‑op for this test.
        }

        @Override
        public void write(int b) {
            // No‑op for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        subject = new TestResilientOutputStreamBase();
        // Directly assign the protected field – allowed because the test class is in the same package.
        subject.os = mockOs;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockOs);
    }

    @Test
    @DisplayName("close() should delegate to the underlying OutputStream when it is non‑null")
    void close_delegatesToUnderlyingStream() throws IOException {
        // When
        subject.close();
        // Then
        verify(mockOs, times(1)).close();
    }

    @Test
    @DisplayName("close() should be a no‑op when the underlying OutputStream is null")
    void close_noUnderlyingStreamDoesNothing() throws IOException {
        // Given a subject whose os field is explicitly cleared
        subject.os = null;
        // When
        subject.close();
        // Then
        // No exception should be thrown and no interaction with the mock should occur.
        verifyNoInteractions(mockOs);
    }
}
