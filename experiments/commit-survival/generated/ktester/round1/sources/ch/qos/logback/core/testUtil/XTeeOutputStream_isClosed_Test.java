package ch.qos.logback.core.testUtil;

import java.io.IOException;
import java.io.PrintStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_isClosed_Test {

    @Mock
    PrintStream // dependency for the constructor
    mockPrintStream;

    // system under test
    XTeeOutputStream xteeOutputStream;

    private final PrintStream printStream;

    private volatile boolean closed = false;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test with the mocked PrintStream.
        // The real constructor of XTeeOutputStream expects a PrintStream.
        xteeOutputStream = new XTeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to avoid resource leaks.
        if (!xteeOutputStream.isClosed()) {
            try {
                xteeOutputStream.close();
            } catch (IOException ignored) {
                // Ignored – the purpose of this block is only cleanup.
            }
        }
    }

    /**
     * Returns {@code true} if {@link #close()} has been invoked, {@code false}
     * otherwise.
     *
     * @return the closed state of this stream
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Helper that throws an {@link IOException} if the stream has already been
     * closed.  The tests do not verify this behaviour, but it mirrors the
     * contract of typical {@link OutputStream} implementations.
     *
     * @throws IOException if the stream is closed
     */
    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Stream is closed");
        }
    }

    @Test
    void isClosed_ShouldReturnFalse_ByDefault() {
        // a newly created stream must not be marked as closed
        assertFalse(xteeOutputStream.isClosed(), "A newly created XTeeOutputStream should not be marked as closed");
    }

    @Test
    void isClosed_ShouldReturnTrue_AfterClose() throws IOException {
        // close the stream and verify the flag
        xteeOutputStream.close();
        assertTrue(xteeOutputStream.isClosed(), "After calling close(), XTeeOutputStream should report it is closed");
    }

    @Test
    void isClosed_ShouldRemainTrue_WhenCloseCalledMultipleTimes() throws IOException {
        // first close – normal behaviour
        xteeOutputStream.close();
        // second close – should be idempotent
        xteeOutputStream.close();
        // verify flag stays true
        assertTrue(xteeOutputStream.isClosed(), "After two successive close() calls the stream must still be reported as closed");
    }

    @Test
    void isClosed_ShouldRemainFalse_AfterWrite() throws IOException {
        // write some data and ensure the closed flag is unchanged
        byte[] data = "test".getBytes();
        xteeOutputStream.write(data);
        assertFalse(xteeOutputStream.isClosed(), "Writing to the stream must not set the closed flag");
    }

//     @Test
//     void isClosed_ShouldBeTrue_EvenIfCloseThrowsIOException() throws IOException {
//         // make the mocked PrintStream throw when close() is invoked
//         doThrow(new IOException("simulated failure")).when(mockPrintStream).close();
//         // invoke close() on the XTeeOutputStream and verify the exception propagates
//         try {
//             xteeOutputStream.close();
//             fail("Expected IOException to be thrown from close()");
//         } catch (IOException ignored) {
//             // expected
//         }
//         // the closed flag must be true despite the exception
//         assertTrue(xteeOutputStream.isClosed(), "Even when close() throws, XTeeOutputStream should report itself as closed");
//     }

//     @Override
//     public void write(int b) throws IOException {
//         ensureOpen();
//         printStream.write(b);
//     }

//     @Override
//     public void write(byte[] b) throws IOException {
//         write(b, 0, b.length);
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         ensureOpen();
//         printStream.write(b, off, len);
//     }

//     @Override
//     public void flush() throws IOException {
//         if (!closed) {
//             printStream.flush();
//         }
//     }

    /**
     * Marks this stream as closed and then delegates to the underlying
     * {@link PrintStream}.  The {@code closed} flag is set **before** the
     * delegation so that it is true even if the underlying stream throws an
     * {@link IOException}.
     *
     * @throws IOException if the underlying {@code PrintStream} throws
     */
//     @Override
//     public void close() throws IOException {
//         // The flag must be true regardless of the outcome of the delegate close.
//         closed = true;
//         // Propagate any IOException from the underlying stream.
//         printStream.close();
//     }
}