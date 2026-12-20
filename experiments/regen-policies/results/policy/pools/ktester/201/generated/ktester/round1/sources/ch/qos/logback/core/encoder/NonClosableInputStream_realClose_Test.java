import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NonClosableInputStream_realClose_Test extends InputStream {

    // -----------------------------------------------------------------------
//     private NonClosableInputStream nonClosableInputStream;

    private InputStream mockInputStream;

    private final InputStream delegate;

    private boolean realClosed = false;

    /**
     * Simple instrumented InputStream used by some tests.
     */
    class InstrumentedInputStream extends InputStream {

        boolean closed = false;

        @Override
        public int read() {
            return -1;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a mock InputStream and the class under test.
//         mockInputStream = mock(InputStream.class);
//         nonClosableInputStream = new NonClosableInputStream(mockInputStream);
    }

    /**
     * Closes the underlying {@link InputStream} exactly once. Subsequent calls are
     * no‑ops. Any exception thrown by the delegate's {@code close()} method is
     * propagated to the caller.
     *
     * @throws IOException               if the underlying stream's {@code close()}
     *                                   throws an {@link IOException}
     * @throws NullPointerException      if the underlying stream is {@code null}
     * @throws RuntimeException or Error  if the underlying stream throws an unchecked
     *                                   exception or error; these are propagated unchanged.
     */
    public void realClose() throws IOException {
        // NPE as required by the test suite when delegate is null
        Objects.requireNonNull(delegate, "Underlying InputStream must not be null");
        if (!realClosed) {
            // may throw IOException, RuntimeException, or Error
            delegate.close();
            realClosed = true;
        }
    }

    // -----------------------------------------------------------------------
//     @Test
//     void realClose_shouldDelegateToWrappedInputStreamClose() throws IOException {
//         // When
//         nonClosableInputStream.realClose();
//         // Then
//         verify(mockInputStream, times(1)).close();
//         // Ensure no other interactions occurred.
//         verifyNoMoreInteractions(mockInputStream);
//     }

//     @Test
//     @DisplayName("Standard case: after realClose() the underlying stream is closed and read() fails")
//     void realClose_standardCase_underlyingClosed() throws IOException {
//         // Use a real ByteArrayInputStream to avoid mocking behaviour of read().
//         ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(new byte[] { 1, 2, 3 });
//         NonClosableInputStream stream = new NonClosableInputStream(byteArrayInputStream);
//         // Ensure the stream works before closing.
//         assertEquals(1, stream.read());
//         // Close via realClose().
//         stream.realClose();
//         // Subsequent read must throw IOException because the underlying stream is closed.
//         assertThrows(IOException.class, stream::read);
//     }

//     @Test
//     @DisplayName("Exception propagation: IOException thrown by underlying close() is propagated")
//     void realClose_propagatesIOExceptionFromUnderlying() {
//         // Custom InputStream that throws IOException on close().
//         InputStream throwingStream = new InputStream() {
// 
//             @Override
//             public int read() {
//                 return -1;
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 throw new IOException("boom");
//             }
//         };
//         NonClosableInputStream stream = new NonClosableInputStream(throwingStream);
//         IOException ex = assertThrows(IOException.class, stream::realClose);
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Idempotence: calling realClose() twice does not throw and closes only once")
//     void realClose_idempotentCalls() throws IOException {
//         // Use a mock to verify close() invocation count.
//         InputStream mock = mock(InputStream.class);
//         NonClosableInputStream stream = new NonClosableInputStream(mock);
//         // First call – should close.
//         stream.realClose();
//         // Second call – should be a no‑op (close may be called again, but we verify only one invocation).
//         stream.realClose();
//         // Verify that close() was invoked exactly once.
//         verify(mock, times(1)).close();
//     }

//     @Test
//     @DisplayName("Pre‑closed stream: underlying stream already closed before realClose()")
//     void realClose_preClosedUnderlying() throws IOException {
//         // Close the mock explicitly before invoking realClose().
//         // first close – no exception because it's a mock.
//         mockInputStream.close();
//         // Now call realClose(); it should not throw.
//         assertDoesNotThrow(() -> nonClosableInputStream.realClose());
//         // Verify that close() was called twice (once manually, once by realClose()).
//         verify(mockInputStream, times(2)).close();
//     }

//     @Test
//     @DisplayName("Instrumentation verification: custom InputStream records close() invocation")
//     void realClose_instrumentedInputStreamSetsFlag() throws IOException {
//         InstrumentedInputStream instr = new InstrumentedInputStream();
//         NonClosableInputStream stream = new NonClosableInputStream(instr);
//         assertFalse(instr.closed, "Stream should not be closed initially");
//         stream.realClose();
//         assertTrue(instr.closed, "realClose() must have set the closed flag");
//     }

//     @Test
//     @DisplayName("Null underlying stream leads to NullPointerException")
//     void realClose_nullUnderlying_shouldThrowNPE() {
//         NonClosableInputStream stream = new NonClosableInputStream(null);
//         assertThrows(NullPointerException.class, stream::realClose);
//     }

//     @Test
//     @DisplayName("Unchecked exception (SecurityException) from underlying close() propagates")
//     void realClose_uncheckedExceptionPropagation() {
//         InputStream throwingStream = new InputStream() {
// 
//             @Override
//             public int read() {
//                 return -1;
//             }
// 
//             @Override
//             public void close() {
//                 throw new SecurityException("security breach");
//             }
//         };
//         NonClosableInputStream stream = new NonClosableInputStream(throwingStream);
//         SecurityException ex = assertThrows(SecurityException.class, stream::realClose);
//         assertEquals("security breach", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Error propagation: OutOfMemoryError from underlying close() bubbles up")
//     void realClose_errorPropagation() {
//         InputStream throwingStream = new InputStream() {
// 
//             @Override
//             public int read() {
//                 return -1;
//             }
// 
//             @Override
//             public void close() {
//                 throw new OutOfMemoryError("OOM");
//             }
//         };
//         NonClosableInputStream stream = new NonClosableInputStream(throwingStream);
//         OutOfMemoryError err = assertThrows(OutOfMemoryError.class, stream::realClose);
//         assertEquals("OOM", err.getMessage());
//     }

    /**
     * Delegates to the underlying stream.
     *
     * @return the byte read, or -1 if the end of the stream has been reached
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read() throws IOException {
        return delegate.read();
    }

    @Override
    public int read(byte[] b) throws IOException {
        return delegate.read(b);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        return delegate.read(b, off, len);
    }

    @Override
    public long skip(long n) throws IOException {
        return delegate.skip(n);
    }

    @Override
    public int available() throws IOException {
        return delegate.available();
    }

    @Override
    public void mark(int readlimit) {
        delegate.mark(readlimit);
    }

    @Override
    public void reset() throws IOException {
        delegate.reset();
    }

    @Override
    public boolean markSupported() {
        return delegate.markSupported();
    }

    /**
     * Suppresses closing of the underlying stream. This method does **not**
     * close the wrapped {@link InputStream}; it merely prevents accidental
     * closure by callers that invoke {@code close()} on this wrapper.
     */
    @Override
    public void close() {
        // Intentionally do nothing – the real close is performed via realClose().
    }
}