package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.Status;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_close_Test {

    @Mock
    private OutputStream mockOs;

    private TestResilientOutputStream testInstance;

    /**
     * Minimal concrete implementation of the abstract class so that we can
     * instantiate it and exercise the {@code close()} method.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        public String getDescription() {
            return "test-resilient-output-stream";
        }

        @Override
        public OutputStream openNewOutputStream() throws IOException {
            // Not needed for the close() tests.
            return null;
        }

        @Override
        public void setContext(Context context) {
            // No‑op for this test.
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // No‑op for this test.
        }

        @Override
        public void write(int b) {
            // No‑op for this test.
        }

        @Override
        public void write(byte[] b, int off, int len) {
            // No‑op for this test.
        }

        @Override
        public void flush() {
            // No‑op for this test.
        }

        @Override
        public void postIOFailure(IOException e) {
            // No‑op for this test.
        }

        @Override
        public void attemptRecovery() {
            // No‑op for this test.
        }

        @Override
        public void addRecoveryListener(RecoveryListener listener) {
            // No‑op for this test.
        }

        @Override
        public void removeRecoveryListener(RecoveryListener listener) {
            // No‑op for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        testInstance = new TestResilientOutputStream();
        // Inject the mocked OutputStream into the protected field.
        testInstance.os = mockOs;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(mockOs);
    }

    @Test
    void closeShouldDelegateToUnderlyingOutputStream() throws IOException {
        // GIVEN – the mock OutputStream is already injected in setupBeforeEach()
        // WHEN
        testInstance.close();
        // THEN
        verify(mockOs, times(1)).close();
    }

    @Test
    void closeWhenUnderlyingStreamIsNullDoesNothing() throws IOException {
        // GIVEN
        // explicitly make the field null
        testInstance.os = null;
        // WHEN – should not throw any exception
        testInstance.close();
        // THEN – nothing to verify; just ensure no exception was thrown.
        // (If an exception were thrown the test would fail automatically.)
    }

    /**
     * If the wrapped {@link OutputStream} throws an {@link IOException} during
     * {@code close()}, the exception must propagate out of the
     * {@code ResilientOutputStreamBase.close()} method.
     */
    @Test
    void closePropagatesIOExceptionFromUnderlyingStream() throws IOException {
        // GIVEN – configure the mock to throw on close()
        doThrow(new IOException("simulated failure")).when(mockOs).close();
        // WHEN / THEN – assert that the exception propagates
        assertThrows(IOException.class, () -> testInstance.close(), "Expected IOException to be propagated from underlying stream");
        // Verify that close() was indeed invoked exactly once despite the exception.
        verify(mockOs, times(1)).close();
    }
}
