package ch.qos.logback.core.testUtil;

import java.io.PrintStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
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

    /**
     * The underlying {@link PrintStream} supplied by the test.
     */
    private final PrintStream delegate;

    /**
     * Flag that indicates whether {@code close()} has been invoked.
     */
    private boolean closed = false;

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

    /**
     * Returns {@code true} if {@link #close()} has been called at least once.
     *
     * @return {@code true} if the stream is considered closed
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Helper that throws an {@link IOException} if an operation is attempted
     * after the stream has been closed.
     *
     * @throws IOException if {@code closed} is {@code true}
     */
//     private void ensureOpen() throws IOException {
//         if (closed) {
//             throw new IOException("Stream already closed");
//         }
//     }

//     @Test
//     void close_setsClosedFlagAndDelegatesToSuper() throws IOException {
//         // WHEN
//         xtee.close();
//         // THEN
//         assertTrue(xtee.isClosed(), "The closed flag should be set to true after close()");
//         verify(mockPrintStream, times(1)).close();
//     }

//     @Test
//     void close_isIdempotent() throws IOException {
//         // first call
//         xtee.close();
//         // second call – should not cause extra interactions
//         xtee.close();
//         // THEN
//         assertTrue(xtee.isClosed(), "The closed flag should remain true after repeated close() calls");
//         // The underlying stream should still be closed only once (or at most once, depending on implementation)
//         verify(mockPrintStream, atMostOnce()).close();
//     }

    /**
     * Superclass close() throws a checked IOException.
     * The flag must be set before the exception propagates.
     */
//     @Test
//     void close_superCloseThrowsIOException_flagSetBeforePropagation() throws IOException {
//         // GIVEN – mockPrintStream.close() throws IOException
//         doThrow(new java.io.IOException("forced IO error")).when(mockPrintStream).close();
//         // WHEN / THEN – IOException is propagated but flag is already true
//         java.io.IOException ex = assertThrows(java.io.IOException.class, () -> xtee.close(), "Expected IOException to be thrown from super.close()");
//         assertEquals("forced IO error", ex.getMessage());
//         // Flag must be true even though close failed
//         assertTrue(xtee.isClosed(), "Closed flag should be true even when super.close() throws IOException");
//     }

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
//     @Test
//     void close_normalOperation_noExceptionAndFlagTrue() throws IOException {
//         // WHEN
//         xtee.close();
//         // THEN
//         assertTrue(xtee.isClosed(), "Closed flag should be true after successful close()");
//         // Verify that the underlying stream was closed exactly once
//         verify(mockPrintStream, times(1)).close();
//     }

    /**
     * Second invocation after a successful close, where the second super.close()
     * throws IOException. The flag must stay true and the IOException should propagate.
     */
//     @Test
//     void close_secondInvocationAfterAlreadyClosed_superCloseThrowsIOException() throws IOException {
//         // GIVEN – first call succeeds, second call throws IOException
//         doNothing().doThrow(new java.io.IOException("second close failure")).when(mockPrintStream).close();
//         // first close – should succeed
//         xtee.close();
//         assertTrue(xtee.isClosed(), "Closed flag should be true after first successful close()");
//         // WHEN / THEN – second close propagates IOException
//         java.io.IOException ex = assertThrows(java.io.IOException.class, () -> xtee.close(), "Expected IOException on second close() call");
//         assertEquals("second close failure", ex.getMessage());
//         // Flag must remain true
//         assertTrue(xtee.isClosed(), "Closed flag should remain true after second close() that throws IOException");
//         // Verify that close() on the underlying stream was invoked twice
//         verify(mockPrintStream, times(2)).close();
//     }

    /**
     * Writes a single byte to the underlying {@link PrintStream}.
     *
     * @param b the byte to write
     * @throws IOException if the stream has already been closed
     */
//     @Override
//     public void write(int b) throws IOException {
//         ensureOpen();
//         delegate.write(b);
//     }

    /**
     * Writes an entire byte array to the underlying {@link PrintStream}.
     *
     * @param b the data to write
     * @throws IOException if the stream has already been closed
     */
//     @Override
//     public void write(byte[] b) throws IOException {
//         ensureOpen();
//         delegate.write(b);
//     }

    /**
     * Writes {@code len} bytes from the specified array starting at offset {@code off}
     * to the underlying {@link PrintStream}.
     *
     * @param b   the data to write
     * @param off the start offset in the data
     * @param len the number of bytes to write
     * @throws IOException if the stream has already been closed
     */
//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         ensureOpen();
//         delegate.write(b, off, len);
//     }

    /**
     * Marks the stream as closed and forwards the call to the underlying
     * {@link PrintStream}.  The flag is set *before* the delegation so that,
     * even if the delegated {@code close()} throws, the {@code closed}
     * state is already recorded.
     *
     * @throws IOException if the underlying {@link PrintStream} throws it
     */
//     @Override
//     public void close() throws IOException {
//         // The flag must be set before any possible exception is thrown.
//         closed = true;
//         // Delegate the actual close operation.  Any exception (checked or
//         // unchecked) is allowed to propagate.
//         delegate.close();
//     }
}