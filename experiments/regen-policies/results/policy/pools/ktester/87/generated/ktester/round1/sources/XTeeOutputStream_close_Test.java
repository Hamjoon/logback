package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_close_Test {

    // ---------------------------------------------------------------------
    @Mock
    private PrintStream // dependency of XTeeOutputStream
    mockPrintStream;

    // class under test
    private XTeeOutputStream xtee;

    @BeforeEach
    void setupBeforeEach() {
        // The mockPrintStream is injected by MockitoExtension
        // Create a fresh instance of XTeeOutputStream for each test
        xtee = new XTeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the garbage collector and
        // makes the test class easier to read.
        xtee = null;
    }

    @Test
    void close_setsClosedFlagAndDelegatesToSuper() throws IOException {
        // GIVEN – the XTeeOutputStream instance is freshly created (handled in @BeforeEach)
        // WHEN
        xtee.close();
        // THEN
        // 1. The overridden flag must be true
        assertTrue(xtee.isClosed(), "The closed flag should be set to true after close()");
        // 2. The underlying PrintStream's close() must have been invoked exactly once
        verify(mockPrintStream, times(1)).close();
    }

    @Test
    void close_isIdempotent() throws IOException {
        // GIVEN
        // (instance already created)
        // WHEN
        // first call
        xtee.close();
        // second call – should not cause extra interactions
        xtee.close();
        // THEN
        assertTrue(xtee.isClosed(), "The closed flag should remain true after repeated close() calls");
        // The underlying stream should still be closed only once (or at most once, depending on implementation)
        verify(mockPrintStream, atMostOnce()).close();
    }

    /**
     * Superclass close() throws a checked IOException.
     * The flag must be set before the exception propagates.
     */
    @Test
    void close_superCloseThrowsIOException_flagSetBeforePropagation() throws IOException {
        // GIVEN – mockPrintStream.close() throws IOException
        doThrow(new IOException("forced IO error")).when(mockPrintStream).close();
        // WHEN / THEN – IOException is propagated but flag is already true
        IOException ex = assertThrows(IOException.class, () -> xtee.close(), "Expected IOException to be thrown from super.close()");
        assertEquals("forced IO error", ex.getMessage());
        // Flag must be true even though close failed
        assertTrue(xtee.isClosed(), "Closed flag should be true even when super.close() throws IOException");
    }

    /**
     * Superclass close() throws an unchecked RuntimeException.
     * The flag must be set before the exception propagates.
     */
    @Test
    void close_superCloseThrowsRuntimeException_flagSetBeforePropagation() {
        // GIVEN – mockPrintStream.close() throws RuntimeException
        RuntimeException runtimeEx = new RuntimeException("forced runtime error");
        doThrow(runtimeEx).when(mockPrintStream).close();
        // WHEN / THEN – RuntimeException propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> xtee.close(), "Expected RuntimeException to be thrown from super.close()");
        assertSame(runtimeEx, ex, "The thrown RuntimeException should be the one from the mock");
        // Flag must be true despite the unchecked exception
        assertTrue(xtee.isClosed(), "Closed flag should be true even when super.close() throws RuntimeException");
    }

    /**
     * Superclass close() throws an Error (e.g., AssertionError).
     * The flag must be set before the error propagates.
     */
    @Test
    void close_superCloseThrowsError_flagSetBeforePropagation() {
        // GIVEN – mockPrintStream.close() throws an AssertionError
        AssertionError error = new AssertionError("forced error");
        doThrow(error).when(mockPrintStream).close();
        // WHEN / THEN – Error propagates
        AssertionError ex = assertThrows(AssertionError.class, () -> xtee.close(), "Expected AssertionError to be thrown from super.close()");
        assertSame(error, ex, "The thrown Error should be the one from the mock");
        // Flag must be true even though an Error was thrown
        assertTrue(xtee.isClosed(), "Closed flag should be true even when super.close() throws an Error");
    }

    /**
     * Normal operation – super.close() completes without exception.
     * The flag should be true after close().
     */
    @Test
    void close_normalOperation_noExceptionAndFlagTrue() throws IOException {
        // GIVEN – default mock behavior (doNothing) for close()
        // WHEN
        xtee.close();
        // THEN
        assertTrue(xtee.isClosed(), "Closed flag should be true after successful close()");
        // Verify that the underlying stream was closed exactly once
        verify(mockPrintStream, times(1)).close();
    }

    /**
     * Second invocation after a successful close, where the second super.close()
     * throws IOException. The flag must stay true and the IOException should propagate.
     */
    @Test
    void close_secondInvocationAfterAlreadyClosed_superCloseThrowsIOException() throws IOException {
        // GIVEN – first call succeeds, second call throws IOException
        // first invocation
        doNothing().doThrow(new IOException("second close failure")).when(mockPrintStream).close();
        // first close – should succeed
        xtee.close();
        assertTrue(xtee.isClosed(), "Closed flag should be true after first successful close()");
        // WHEN / THEN – second close propagates IOException
        IOException ex = assertThrows(IOException.class, () -> xtee.close(), "Expected IOException on second close() call");
        assertEquals("second close failure", ex.getMessage());
        // Flag must remain true
        assertTrue(xtee.isClosed(), "Closed flag should remain true after second close() that throws IOException");
        // Verify that close() on the underlying stream was invoked twice
        verify(mockPrintStream, times(2)).close();
    }
}
