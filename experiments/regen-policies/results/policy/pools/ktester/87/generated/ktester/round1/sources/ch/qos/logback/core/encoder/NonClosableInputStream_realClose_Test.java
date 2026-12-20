import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NonClosableInputStream_realClose_Test {

    @Mock
    private InputStream mockInputStream;

//     private NonClosableInputStream nonClosableInputStream;

    class CloseableTestInputStream extends InputStream {

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("stream closed");
            }
            return 'a';
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /**
     * Simple {@link InputStream} that can be closed and will throw an {@link IOException}
     * when {@code read()} is called after it has been closed.
     */
//     class CloseableTestInputStream extends InputStream {

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("stream closed");
            }
            return 'a';
        }

        @Override
        public void close() {
            closed = true;
        }
    }

//     class CloseableTestInputStream extends InputStream {

        private boolean closed = false;

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("stream closed");
            }
            return 'a';
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /**
     * Simple InputStream that can be closed and will throw an IOException when read after close.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a mocked InputStream.
        // Some test methods will replace this instance with a different one.
//         nonClosableInputStream = new NonClosableInputStream(mockInputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the mock.
        verifyNoMoreInteractions(mockInputStream);
    }

    @Test
    void realCloseShouldDelegateToUnderlyingStream() throws IOException {
        // When
        nonClosableInputStream.realClose();
        // Then
        verify(mockInputStream, times(1)).close();
    }

    @Test
    void realClosePropagatesIOExceptionFromUnderlyingStream() throws IOException {
        // Given
        doThrow(new IOException("underlying stream failure")).when(mockInputStream).close();
        // When / Then
        IOException thrown = assertThrows(IOException.class, () -> nonClosableInputStream.realClose(), "Expected realClose() to throw, but it didn't");
        assertEquals("underlying stream failure", thrown.getMessage());
        verify(mockInputStream, times(1)).close();
    }

    @Test
    void realCloseInvokedTwiceCallsUnderlyingCloseTwice() throws IOException {
        // First call
        nonClosableInputStream.realClose();
        // Second call
        nonClosableInputStream.realClose();
        // Underlying stream should have been closed exactly twice
        verify(mockInputStream, times(2)).close();
    }

    @Test
    void realCloseSecondInvocationPropagatesIOException() throws IOException {
        // First close succeeds, second close throws
        doNothing().doThrow(new IOException("second close failure")).when(mockInputStream).close();
        // First call succeeds
        nonClosableInputStream.realClose();
        // Second call should propagate the IOException
        IOException thrown = assertThrows(IOException.class, () -> nonClosableInputStream.realClose(), "Expected IOException on second realClose()");
        assertEquals("second close failure", thrown.getMessage());
        verify(mockInputStream, times(2)).close();
    }

    @Test
    void overriddenCloseDoesNotCloseUnderlyingStream() throws IOException {
        // The overridden close() is expected to be a no‑op.
        nonClosableInputStream.close();
        // Verify that the underlying stream's close() was never called.
        verify(mockInputStream, never()).close();
    }

    @Test
    void closeThenRealCloseClosesUnderlyingExactlyOnce() throws IOException {
        // Call the overridden close() first (should do nothing)
        nonClosableInputStream.close();
        // Now call realClose()
        nonClosableInputStream.realClose();
        // Underlying close() should have been invoked exactly once.
        verify(mockInputStream, times(1)).close();
    }

    @Test
    void closeThenRealClosePropagatesIOExceptionFromUnderlying() throws IOException {
        // Underlying stream always throws on close()
        doThrow(new IOException("always fails")).when(mockInputStream).close();
        // Overridden close() does nothing, so no exception here.
        nonClosableInputStream.close();
        // realClose() should propagate the IOException.
        IOException thrown = assertThrows(IOException.class, () -> nonClosableInputStream.realClose(), "Expected IOException from realClose()");
        assertEquals("always fails", thrown.getMessage());
        verify(mockInputStream, times(1)).close();
    }

//     @Test
//     void readAfterRealCloseThrowsIOExceptionWhenUnderlyingIsClosed() throws IOException {
//         // Custom InputStream that becomes unreadable after close()
//         class CloseableTestInputStream extends InputStream {
// 
//             private boolean closed = false;
// 
//             @Override
//             public int read() throws IOException {
//                 if (closed) {
//                     throw new IOException("stream closed");
//                 }
//                 return 'a';
//             }
// 
//             @Override
//             public void close() {
//                 closed = true;
//             }
//         }
//         InputStream delegate = new CloseableTestInputStream();
//         nonClosableInputStream = new NonClosableInputStream(delegate);
//         // Close the underlying stream via realClose()
//         nonClosableInputStream.realClose();
//         // Subsequent read should fail
//         IOException thrown = assertThrows(IOException.class, () -> nonClosableInputStream.read(), "Expected IOException after realClose()");
//         assertEquals("stream closed", thrown.getMessage());
//     }

//     @Test
//     void readAfterRealCloseContinuesWhenUnderlyingCloseIsNoOp() throws IOException {
//         // ByteArrayInputStream's close() is a no‑op, so reads should still work.
//         byte[] data = "hello".getBytes();
//         InputStream delegate = new ByteArrayInputStream(data);
//         nonClosableInputStream = new NonClosableInputStream(delegate);
//         // Invoke realClose()
//         nonClosableInputStream.realClose();
//         // Read all bytes; should succeed.
//         byte[] buffer = new byte[5];
//         int read = nonClosableInputStream.read(buffer);
//         assertEquals(5, read);
//         assertArrayEquals(data, buffer);
//     }

//     @Test
//     void realCloseWithNullUnderlyingThrowsNullPointerException() {
//         NonClosableInputStream nis = new NonClosableInputStream(null);
//         assertThrows(NullPointerException.class, nis::realClose, "Expected NPE when underlying InputStream is null");
//     }

    @Test
    void realClosePropagatesUncheckedIllegalStateException() {
        doThrow(new IllegalStateException("illegal state")).when(mockInputStream).close();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> nonClosableInputStream.realClose(), "Expected IllegalStateException to propagate");
        assertEquals("illegal state", thrown.getMessage());
        verify(mockInputStream, times(1)).close();
    }

    @Test
    void realClosePropagatesErrorAssertionError() {
        doThrow(new AssertionError("assertion failed")).when(mockInputStream).close();
        AssertionError thrown = assertThrows(AssertionError.class, () -> nonClosableInputStream.realClose(), "Expected AssertionError to propagate");
        assertEquals("assertion failed", thrown.getMessage());
        verify(mockInputStream, times(1)).close();
    }
}