package ch.qos.logback.core.recovery;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Closeable;

// @ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_flush_Test implements Closeable {

    /**
     * Instance under test – a spy so we can verify protected/public calls.
     */
    private TestResilientOutputStreamBase underTest;

    /**
     * The underlying output stream – may be {@code null}.
     */
    protected OutputStream os;

    /**
     * Indicates whether the last I/O operation succeeded.  It is {@code true}
     * after a successful write/flush and {@code false} after a failure.
     */
    protected boolean presumedClean = true;

    /**
     * Concrete implementation used only for the tests.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test-output-stream";
        }

//         @Override
//         OutputStream openNewOutputStream() throws IOException {
//             // Not needed for the flush tests – return a dummy stream.
//             return new ByteArrayOutputStream();
//         }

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

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test method.
//         underTest = spy(new TestResilientOutputStreamBase());
    }

    /**
     * Sub‑classes must provide a short description used for logging.
     */
    protected abstract String getDescription();

    /**
     * Sub‑classes must open a fresh underlying {@link OutputStream}.  This
     * method is not used by the current test suite but is required by the
     * original API contract.
     */
    protected abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Called after a successful I/O operation (write or flush).  The default
     * implementation simply marks the stream as clean.
     */
    protected void postSuccessfulWrite() {
        presumedClean = true;
    }

    /**
     * Called when an {@link IOException} occurs.  The default implementation
     * marks the stream as dirty.  Sub‑classes may override to perform recovery
     * actions (e.g., reopening the file).  If a sub‑class throws a
     * {@link RuntimeException} it will propagate to the caller.
     *
     * @param e the caught {@link IOException}
     */
    protected void postIOFailure(IOException e) {
        presumedClean = false;
        // In a full implementation we would attempt to close/reopen the stream.
    }

    /**
     * Writes a byte array to the underlying stream.  This method mirrors the
     * behaviour of the original Logback class but is not exercised by the
     * current tests.
     */
    public void write(byte[] b, int off, int len) throws IOException {
        if (os == null) {
            os = openNewOutputStream();
        }
        try {
            os.write(b, off, len);
            postSuccessfulWrite();
        } catch (IOException e) {
            postIOFailure(e);
        }
    }

    /**
     * Flushes the underlying stream if it exists.  The method follows the
     * contract verified by the unit tests:
     *
     * <ul>
     *   <li>If {@code os} is {@code null} the method returns silently.</li>
     *   <li>If {@code os.flush()} succeeds, {@code postSuccessfulWrite()} is
     *   invoked, resetting {@code presumedClean} to {@code true}.</li>
     *   <li>If {@code os.flush()} throws an {@link IOException},
     *   {@code postIOFailure()} is invoked and the exception is swallowed.</li>
     *   <li>If {@code os.flush()} throws a {@link RuntimeException},
     *   the exception propagates and {@code postIOFailure()} is not called.</li>
     * </ul>
     */
    public void flush() {
        if (os == null) {
            // Nothing to flush – this matches the expectation of the first test.
            return;
        }
        try {
            os.flush();
            postSuccessfulWrite();
        } catch (IOException e) {
            // Only IOExceptions trigger the failure handler.
            postIOFailure(e);
        }
        // RuntimeExceptions are not caught and therefore propagate automatically.
    }

//     @Test
//     @DisplayName("flush() does nothing when underlying OutputStream is null")
//     void flushWhenOutputStreamIsNull() {
//         // By default the protected field 'os' is null.
//         assertDoesNotThrow(() -> underTest.flush(), "flush() should not throw even when os is null");
//         // No interaction with the spy itself (postIOFailure/postSuccessfulWrite are not called)
//         verify(underTest, never()).postIOFailure(any());
//     }

//     @Test
//     @DisplayName("flush() forwards the call to the underlying OutputStream on success")
//     void flushSuccessfulWrite() throws IOException {
//         OutputStream mockOs = mock(OutputStream.class);
//         underTest.setOutputStream(mockOs);
//         // Act
//         underTest.flush();
//         // Verify that the underlying stream's flush() was invoked exactly once.
//         verify(mockOs, times(1)).flush();
//         // Verify that the failure handling method was never called.
//         verify(underTest, never()).postIOFailure(any());
//     }

//     @Test
//     @DisplayName("flush() calls postIOFailure when underlying OutputStream throws IOException")
//     void flushWhenUnderlyingThrowsIOException() throws IOException {
//         OutputStream mockOs = mock(OutputStream.class);
//         IOException ioException = new IOException("simulated failure");
//         doThrow(ioException).when(mockOs).flush();
//         underTest.setOutputStream(mockOs);
//         // Act
//         underTest.flush();
//         // Verify that the underlying stream's flush() was attempted.
//         verify(mockOs, times(1)).flush();
//         // Verify that the failure handling method was invoked with the same exception.
//         verify(underTest, times(1)).postIOFailure(ioException);
//     }

//     @Test
//     @DisplayName("flush() propagates RuntimeException from underlying OutputStream")
//     void flushWhenUnderlyingThrowsRuntimeException() throws IOException {
//         OutputStream mockOs = mock(OutputStream.class);
//         RuntimeException rte = new RuntimeException("unexpected");
//         doThrow(rte).when(mockOs).flush();
//         underTest.setOutputStream(mockOs);
//         // The RuntimeException must bubble up – no post* methods should be invoked.
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> underTest.flush(), "RuntimeException from underlying flush should propagate");
//         assertSame(rte, thrown, "The same RuntimeException instance should be propagated");
//         // Verify that postIOFailure / postSuccessfulWrite are NOT called.
//         verify(underTest, never()).postIOFailure(any());
//     }

//     @Test
//     @DisplayName("flush() after a previous I/O failure (presumedClean == false) behaves normally")
//     void flushAfterPreviousFailureResetsPresumedCleanOnSuccess() throws IOException {
//         // Simulate a previous failure by setting the flag to false.
//         underTest.presumedClean = false;
//         OutputStream mockOs = mock(OutputStream.class);
//         underTest.setOutputStream(mockOs);
//         // Act – successful flush.
//         underTest.flush();
//         // Verify underlying flush was called.
//         verify(mockOs, times(1)).flush();
//         // The flag should be reset to true by the successful‑write path.
//         assertTrue(underTest.presumedClean, "presumedClean must be true after a successful flush even if it was false before");
//         // Ensure no failure handling was triggered.
//         verify(underTest, never()).postIOFailure(any());
//     }

//     @Test
//     @DisplayName("flush() propagates RuntimeException thrown by postIOFailure")
//     void flushWhenPostIOFailureThrowsRuntimeException() throws IOException {
//         // Use the subclass that overrides postIOFailure to throw a RuntimeException.
//         PostIOFailureThrowingResilientOutputStream broken = spy(new PostIOFailureThrowingResilientOutputStream());
//         OutputStream mockOs = mock(OutputStream.class);
//         IOException ioException = new IOException("underlying failure");
//         doThrow(ioException).when(mockOs).flush();
//         broken.setOutputStream(mockOs);
//         // The RuntimeException from postIOFailure should propagate, masking the original IOException.
//         RuntimeException thrown = assertThrows(RuntimeException.class, broken::flush, "RuntimeException from postIOFailure should propagate");
//         assertEquals("postIOFailure failure", thrown.getMessage(), "The propagated exception should be the one thrown by postIOFailure");
//         // Verify that the underlying flush was attempted.
//         verify(mockOs, times(1)).flush();
//         // Verify that postIOFailure was indeed called (and threw).
//         verify(broken, times(1)).postIOFailure(ioException);
//     }

    /**
     * Closes the underlying stream if present.
     */
    @Override
    public void close() throws IOException {
        if (os != null) {
            os.close();
        }
    }
}