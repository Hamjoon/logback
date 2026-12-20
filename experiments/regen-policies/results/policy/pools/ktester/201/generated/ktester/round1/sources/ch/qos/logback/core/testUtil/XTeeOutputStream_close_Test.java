package ch.qos.logback.core.testUtil;

import java.io.PrintStream;
import java.io.IOException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_close_Test {

    /**
     * Mocked PrintStream that receives data from the XTeeOutputStream.
     */
    private PrintStream mockTargetPrintStream;

    /**
     * Instance under test.
     */
    private XTeeOutputStream xtee;

    /**
     * The target {@link PrintStream} that receives all data.
     */
    private final PrintStream target;

    /**
     * Tracks whether {@link #close()} has been invoked.
     */
    private volatile boolean closed = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockTargetPrintStream = mock(PrintStream.class);
        // Initialise the XTeeOutputStream with the mocked PrintStream.
        xtee = new XTeeOutputStream(mockTargetPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helpful for GC in larger test suites.
        xtee = null;
        mockTargetPrintStream = null;
    }

    /**
     * Returns {@code true} if {@link #close()} has been called at least once.
     *
     * @return {@code true} when the stream has been closed
     */
    public boolean isClosed() {
        return closed;
    }

    @Test
    void close_setsClosedFlagAndClosesUnderlyingPrintStream() throws IOException {
        assertFalse(xtee.isClosed(), "Pre‑condition: closed flag must be false");
        xtee.close();
        assertTrue(xtee.isClosed(), "Closed flag should be true after close()");
        verify(mockTargetPrintStream, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  1. Initial state verification
     * -------------------------------------------------------------- */
    @Test
    void initialState_isClosedReturnsFalse() {
        assertFalse(xtee.isClosed(), "A newly created XTeeOutputStream must report closed == false");
    }

    /* --------------------------------------------------------------
     *  3. IOException propagation from super.close()
     * -------------------------------------------------------------- */
    @Test
    void close_propagatesIOException_andSetsClosedFlag() throws IOException {
        doThrow(new IOException("forced")).when(mockTargetPrintStream).close();
        IOException thrown = assertThrows(IOException.class, () -> xtee.close(), "Expected IOException to be propagated");
        assertEquals("forced", thrown.getMessage());
        assertTrue(xtee.isClosed(), "Closed flag must be true even when delegate.close() throws IOException");
    }

    /* --------------------------------------------------------------
     *  4. Idempotent behavior – multiple close() calls without exception
     * -------------------------------------------------------------- */
    @Test
    void close_idempotent_multipleCalls_noException() throws IOException {
        // First close – should set flag and close underlying stream.
        xtee.close();
        assertTrue(xtee.isClosed(), "Closed flag must be true after first close()");
        // Reset mock interactions to focus on the second call.
        clearInvocations(mockTargetPrintStream);
        // Second close – should not change the flag and must not throw.
        assertDoesNotThrow(() -> xtee.close(), "Second close() should be idempotent and not throw");
        // Flag remains true.
        assertTrue(xtee.isClosed(), "Closed flag must stay true after second close()");
        // Underlying PrintStream's close() may be called again (depends on implementation);
        // we only assert that it was called at least once overall.
        verify(mockTargetPrintStream, atLeastOnce()).close();
    }

    /* --------------------------------------------------------------
     *  5. IOException on second super.close()
     * -------------------------------------------------------------- */
    @Test
    void close_secondCallThrowsIOException_propagatesButFlagRemainsTrue() throws IOException {
        // First call succeeds, second throws IOException.
        doNothing().doThrow(new IOException("second")).when(mockTargetPrintStream).close();
        // First close – should succeed.
        xtee.close();
        assertTrue(xtee.isClosed(), "Closed flag must be true after first close()");
        // Second close – expect IOException.
        IOException thrown = assertThrows(IOException.class, () -> xtee.close(), "Second close() should propagate IOException from delegate.close()");
        assertEquals("second", thrown.getMessage());
        // Flag must still be true.
        assertTrue(xtee.isClosed(), "Flag must still be true after IOException on second close()");
    }

    /* --------------------------------------------------------------
     *  6. Unchecked exception (RuntimeException) from super.close()
     * -------------------------------------------------------------- */
    @Test
    void close_uncheckedException_propagatesAndSetsClosedFlag() {
        doThrow(new IllegalStateException("runtime")).when(mockTargetPrintStream).close();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> xtee.close(), "RuntimeException should be propagated");
        assertEquals("runtime", thrown.getMessage());
        assertTrue(xtee.isClosed(), "Closed flag must be true even when a RuntimeException is thrown");
    }

    /* --------------------------------------------------------------
     *  7. Unchecked exception on second close()
     * -------------------------------------------------------------- */
    @Test
    void close_secondCallUncheckedException_propagatesAndFlagRemainsTrue() {
        // First close succeeds, second throws IllegalStateException.
        doNothing().doThrow(new IllegalStateException("second")).when(mockTargetPrintStream).close();
        // First close – no exception.
        assertDoesNotThrow(() -> xtee.close(), "First close() should succeed");
        assertTrue(xtee.isClosed(), "Closed flag must be true after first close()");
        // Second close – expect IllegalStateException.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> xtee.close(), "Second close() should propagate IllegalStateException");
        assertEquals("second", thrown.getMessage());
        // Flag stays true.
        assertTrue(xtee.isClosed(), "Closed flag must stay true after unchecked exception on second close()");
    }

    /* --------------------------------------------------------------
     *  8. Error propagation (e.g., OutOfMemoryError)
     * -------------------------------------------------------------- */
    @Test
    void close_errorPropagation_setsClosedFlagAndPropagates() {
        doThrow(new OutOfMemoryError("oom")).when(mockTargetPrintStream).close();
        OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, () -> xtee.close(), "Error should be propagated");
        assertEquals("oom", thrown.getMessage());
        // Even though an Error was thrown, the closed flag must be true.
        assertTrue(xtee.isClosed(), "Closed flag must be true even when an Error is thrown");
    }

    /* --------------------------------------------------------------
     *  9. isClosed() after successful close()
     * -------------------------------------------------------------- */
    @Test
    void isClosed_returnsTrueAfterClose() throws IOException {
        assertFalse(xtee.isClosed());
        xtee.close();
        assertTrue(xtee.isClosed(), "isClosed() should return true after close() has been invoked");
    }

    /**
     * Writes a single byte to the underlying {@link PrintStream}.  If the
     * stream has already been closed, an {@link IOException} is thrown – this
     * mirrors the behaviour of most {@link OutputStream} implementations.
     *
     * @param b the byte to write
     * @throws IOException if the stream is already closed
     */
//     @Override
//     public void write(int b) throws IOException {
//         if (closed) {
//             throw new IOException("Stream already closed");
//         }
//         target.write(b);
//     }

    /**
     * Closes this stream.  The {@code closed} flag is set to {@code true}
     * before delegating to the underlying {@link PrintStream}.  Any exception
     * thrown by the delegate is propagated unchanged.
     *
     * @throws IOException if the underlying {@link PrintStream#close()} throws it
     */
//     @Override
//     public void close() throws IOException {
//         // The flag must be true even when an exception occurs.
//         closed = true;
//         try {
//             target.close();
//         } catch (Throwable t) {
//             // Re‑throw the original throwable preserving its type.
//             if (t instanceof IOException) {
//                 throw (IOException) t;
//             }
//             if (t instanceof RuntimeException) {
//                 throw (RuntimeException) t;
//             }
//             if (t instanceof Error) {
//                 throw (Error) t;
//             }
//             // Should never happen, but wrap just in case.
//             throw new RuntimeException(t);
//         }
//     }
}