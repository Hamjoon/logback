package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link ResilientOutputStreamBase#flush()}.
 */
@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_flush_Test {

    /**
     * Instance under test – a spy so we can verify protected/public calls.
     */
    private TestResilientOutputStreamBase underTest;

    /**
     * Concrete implementation used only for the tests.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not needed for the flush tests – return a dummy stream.
            return new ByteArrayOutputStream();
        }

        /**
         * Helper to inject a mock/real OutputStream.
         */
        void setOutputStream(OutputStream os) {
            this.os = os;
        }
    }

    /**
     * Subclass that forces {@code postIOFailure} to throw a RuntimeException.
     */
    private static class PostIOFailureThrowingResilientOutputStream extends TestResilientOutputStreamBase {

        @Override
        public void postIOFailure(IOException e) {
            throw new RuntimeException("postIOFailure failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test method.
        underTest = spy(new TestResilientOutputStreamBase());
    }

    @Test
    @DisplayName("flush() does nothing when underlying OutputStream is null")
    void flushWhenOutputStreamIsNull() {
        // By default the protected field 'os' is null.
        assertDoesNotThrow(() -> underTest.flush(),
                "flush() should not throw even when os is null");
        // No interaction with the spy itself (postIOFailure/postSuccessfulWrite are not called)
        verify(underTest, never()).postIOFailure(any());
    }

    @Test
    @DisplayName("flush() forwards the call to the underlying OutputStream on success")
    void flushSuccessfulWrite() throws IOException {
        OutputStream mockOs = mock(OutputStream.class);
        underTest.setOutputStream(mockOs);
        // Act
        underTest.flush();
        // Verify that the underlying stream's flush() was invoked exactly once.
        verify(mockOs, times(1)).flush();
        // Verify that the failure handling method was never called.
        verify(underTest, never()).postIOFailure(any());
    }

    @Test
    @DisplayName("flush() calls postIOFailure when underlying OutputStream throws IOException")
    void flushWhenUnderlyingThrowsIOException() throws IOException {
        OutputStream mockOs = mock(OutputStream.class);
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(mockOs).flush();
        underTest.setOutputStream(mockOs);
        // Act
        underTest.flush();
        // Verify that the underlying stream's flush() was attempted.
        verify(mockOs, times(1)).flush();
        // Verify that the failure handling method was invoked with the same exception.
        verify(underTest, times(1)).postIOFailure(ioException);
    }

    @Test
    @DisplayName("flush() propagates RuntimeException from underlying OutputStream")
    void flushWhenUnderlyingThrowsRuntimeException() throws IOException {
        OutputStream mockOs = mock(OutputStream.class);
        RuntimeException rte = new RuntimeException("unexpected");
        doThrow(rte).when(mockOs).flush();
        underTest.setOutputStream(mockOs);
        // The RuntimeException must bubble up – no post* methods should be invoked.
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> underTest.flush(),
                "RuntimeException from underlying flush should propagate");
        assertSame(rte, thrown, "The same RuntimeException instance should be propagated");
        // Verify that postIOFailure / postSuccessfulWrite are NOT called.
        verify(underTest, never()).postIOFailure(any());
    }

    @Test
    @DisplayName("flush() after a previous I/O failure (presumedClean == false) behaves normally")
    void flushAfterPreviousFailureResetsPresumedCleanOnSuccess() throws IOException {
        // Simulate a previous failure by setting the flag to false.
        underTest.presumedClean = false;
        OutputStream mockOs = mock(OutputStream.class);
        underTest.setOutputStream(mockOs);
        // Act – successful flush.
        underTest.flush();
        // Verify underlying flush was called.
        verify(mockOs, times(1)).flush();
        // The flag should be reset to true by the successful‑write path.
        assertTrue(underTest.presumedClean,
                "presumedClean must be true after a successful flush even if it was false before");
        // Ensure no failure handling was triggered.
        verify(underTest, never()).postIOFailure(any());
    }

    @Test
    @DisplayName("flush() propagates RuntimeException thrown by postIOFailure")
    void flushWhenPostIOFailureThrowsRuntimeException() throws IOException {
        // Use the subclass that overrides postIOFailure to throw a RuntimeException.
        PostIOFailureThrowingResilientOutputStream broken = spy(new PostIOFailureThrowingResilientOutputStream());
        OutputStream mockOs = mock(OutputStream.class);
        IOException ioException = new IOException("underlying failure");
        doThrow(ioException).when(mockOs).flush();
        broken.setOutputStream(mockOs);
        // The RuntimeException from postIOFailure should propagate, masking the original IOException.
        RuntimeException thrown = assertThrows(RuntimeException.class,
                broken::flush,
                "RuntimeException from postIOFailure should propagate");
        assertEquals("postIOFailure failure", thrown.getMessage(),
                "The propagated exception should be the one thrown by postIOFailure");
        // Verify that the underlying flush was attempted.
        verify(mockOs, times(1)).flush();
        // Verify that postIOFailure was indeed called (and threw).
        verify(broken, times(1)).postIOFailure(ioException);
    }
}