package ch.qos.logback.core.encoder;

import java.io.IOException;
import java.io.InputStream;
import java.io.FilterInputStream;

// @ExtendWith(MockitoExtension.class)
// class NonClosableInputStream_realClose_Test extends FilterInputStream {

//     @Mock
    private InputStream // underlying stream to be mocked
    mockInputStream;

    private NonClosableInputStream nonClosableInputStream;

    /**
     * Flag indicating whether {@link #realClose()} has been called.
     */
    private volatile boolean realClosed = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the mocked InputStream.
        nonClosableInputStream = new NonClosableInputStream(mockInputStream);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
//         reset(mockInputStream);
    }

    /**
     * Closes the underlying stream by delegating to {@link FilterInputStream#close()}.
     * After this call the wrapper behaves as a closed stream – any further read
     * operation will throw an {@link IOException}.
     *
     * @throws IOException if the underlying stream's {@code close()} throws.
     */
    public void realClose() throws IOException {
        // Perform the actual close on the wrapped stream.
        super.close();
        // Mark the wrapper as closed so that future reads fail.
        realClosed = true;
    }

    /**
     * Checks whether {@link #realClose()} has already been invoked and, if so,
     * throws an {@link IOException}. This method is used by all read‑related
     * overrides.
     *
     * @throws IOException if the stream has been closed via {@code realClose()}.
     */
    private void ensureOpen() throws IOException {
        if (realClosed) {
            throw new IOException("Stream closed");
        }
    }

    /**
     * {@link NonClosableInputStream#realClose()} should delegate to the
     * {@link FilterInputStream#close()} implementation, which in turn calls
     * {@code close()} on the wrapped stream.
     */
//     @Test
//     void realCloseShouldDelegateToSuperClose() throws IOException {
//         nonClosableInputStream.realClose();
//         verify(mockInputStream, times(1)).close();
//     }

    /**
     * Wrap a real {@link ByteArrayInputStream}, close it via {@code realClose()},
     * then attempt to read – the read must fail with {@link IOException}
     * because the underlying stream has been closed.
     */
//     @Test
//     void testRealCloseClosesUnderlying() throws IOException {
//         byte[] data = "test".getBytes();
//         ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(data);
//         NonClosableInputStream nis = new NonClosableInputStream(byteArrayInputStream);
//         nis.realClose();
//         assertThrows(IOException.class, nis::read, "Reading after realClose() should throw IOException");
//     }

    /**
     * The underlying {@link InputStream}'s {@code close()} throws an {@link IOException}.
     * The wrapper's {@code realClose()} must propagate that exception.
     */
//     @Test
//     void testRealClosePropagatesIOExceptionFromUnderlying() {
//         InputStream throwingStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 return -1;
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 throw new IOException("forced");
//             }
//         };
//         NonClosableInputStream nis = new NonClosableInputStream(throwingStream);
//         IOException ex = assertThrows(IOException.class, nis::realClose, "realClose() should propagate IOException from underlying close()");
//         assertEquals("forced", ex.getMessage());
//     }

    /**
     * Instantiating {@code NonClosableInputStream} with a {@code null} underlying
     * stream and invoking {@code realClose()} leads to a {@link NullPointerException}
     * because {@code FilterInputStream.close()} dereferences the null field.
     */
//     @Test
//     void testRealCloseThrowsNullPointerExceptionWhenUnderlyingIsNull() throws Exception {
//         Constructor<NonClosableInputStream> ctor = NonClosableInputStream.class.getDeclaredConstructor(InputStream.class);
//         ctor.setAccessible(true);
//         NonClosableInputStream nis = ctor.newInstance((InputStream) null);
//         assertThrows(NullPointerException.class, nis::realClose, "realClose() on a wrapper with null underlying should throw NullPointerException");
//     }

    /**
     * Underlying stream throws an {@link IOException} only on the second
     * invocation of {@code close()}. The first {@code realClose()} succeeds;
     * the second must throw the expected {@link IOException}.
     */
//     @Test
//     void testRealCloseThrowsIOExceptionOnSecondCloseIfUnderlyingThrowsOnRepeatedClose() throws IOException {
//         InputStream flakyCloseStream = new InputStream() {
// 
//             private int closeCount = 0;
// 
//             @Override
//             public int read() throws IOException {
//                 return -1;
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 closeCount++;
//                 if (closeCount == 2) {
//                     throw new IOException("second close failure");
//                 }
//             }
//         };
//         NonClosableInputStream nis = new NonClosableInputStream(flakyCloseStream);
//         // first close should succeed
//         nis.realClose();
//         // second close should throw IOException
//         IOException ex = assertThrows(IOException.class, nis::realClose, "Second realClose() should throw IOException from underlying stream");
//         assertEquals("second close failure", ex.getMessage());
//     }

    /**
     * Overridden to do nothing – this is the “non‑closable” behaviour.
     *
     * @throws IOException never thrown by this implementation.
     */
    @Override
    public void close() throws IOException {
        // Intentionally ignore – callers should use realClose() when they really
        // want to close the underlying stream.
    }

    @Override
    public int read() throws IOException {
        ensureOpen();
        return super.read();
    }

    @Override
    public int read(byte[] b) throws IOException {
        ensureOpen();
        return super.read(b);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        ensureOpen();
        return super.read(b, off, len);
    }
}