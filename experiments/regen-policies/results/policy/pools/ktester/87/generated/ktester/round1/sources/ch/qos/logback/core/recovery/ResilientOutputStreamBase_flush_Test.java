package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.status.Status;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_flush_Test {

    @Mock
    OutputStream mockOs;

    @Mock
    Context mockContext;

    /**
     * Spy of the concrete class so we can verify protected/private behaviour.
     */
    TestResilientOutputStreamBase subject;

    /**
     * The underlying output stream – may be {@code null} before first use.
     */
    protected OutputStream os;

    /**
     * Indicates whether the stream is believed to be in a clean state.
     */
    protected boolean presumedClean = true;

    /**
     * Optional Logback context – not used by the tests but required by the API.
     */
    protected Context context;

    /**
     * Minimal concrete implementation – used for the majority of tests.
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not required for flush() tests.
            return null;
        }
    }

    /**
     * Subclass that makes {@code postSuccessfulWrite()} fail by throwing from
     * {@code addStatusIfCountNotOverLimit(Status)}.
     */
    static class FaultyPostSuccessfulWrite extends TestResilientOutputStreamBase {

        private final RuntimeException toThrow;

        FaultyPostSuccessfulWrite(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            throw toThrow;
        }
    }

    /**
     * Subclass that makes {@code postIOFailure()} fail by throwing after the
     * default state‑change has been performed.
     */
    static class FaultyPostIOFailure extends TestResilientOutputStreamBase {

        private final RuntimeException toThrow;

        FaultyPostIOFailure(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public void postIOFailure(IOException e) {
            // preserves presumedClean = false
            super.postIOFailure(e);
            throw toThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can verify calls to postIOFailure().
        subject = spy(new TestResilientOutputStreamBase());
        // The protected field `os` is directly accessible from the subclass.
        subject.os = mockOs;
        // Optional: set a context if the implementation uses it later.
        subject.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockOs, mockContext);
    }

    /**
     * Sets the context – used by the test suite.
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Description used for status messages – supplied by concrete subclasses.
     */
    protected abstract String getDescription();

    /**
     * Opens a fresh output stream – not needed for the flush‑related tests.
     */
    protected abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Hook called after a successful {@code flush()}.
     *
     * <p>The default implementation simply marks the stream as clean.  Sub‑classes
     * may override this method (or {@link #addStatusIfCountNotOverLimit(Status)})
     * to add status information.  Any {@link RuntimeException} or {@link Error}
     * thrown by an overriding implementation must propagate to the caller.
     */
    protected void postSuccessfulWrite() {
        // The stream is still clean after a successful flush.
        presumedClean = true;
        // Sub‑classes may add status information via this method.
        addStatusIfCountNotOverLimit(null);
    }

    /**
     * Hook called when an {@link IOException} occurs during {@code flush()}.
     *
     * <p>The default implementation marks the stream as not clean.  Sub‑classes may
     * override this method (or {@link #addStatusIfCountNotOverLimit(Status)}) to
     * add status information.  As with {@link #postSuccessfulWrite()}, any
     * {@link RuntimeException} or {@link Error} thrown must propagate.
     *
     * @param e the {@link IOException} that caused the failure
     */
    protected void postIOFailure(IOException e) {
        // The stream is now considered dirty.
        presumedClean = false;
        // Sub‑classes may add status information via this method.
        addStatusIfCountNotOverLimit(null);
    }

    /**
     * Allows subclasses to add a {@link Status} while ensuring that the number of
     * stored statuses does not exceed a configurable limit.
     *
     * <p>The base implementation does nothing – the tests replace this method in
     * the {@code FaultyPostSuccessfulWrite} subclass to inject failures.
     *
     * @param s the status to add (may be {@code null})
     */
    protected void addStatusIfCountNotOverLimit(Status s) {
        // No‑op in the minimal test implementation.
    }

    /**
     * Flushes the underlying {@link OutputStream} if it is present.
     *
     * <p>The method follows the contract described in the class Javadoc.
     */
    public void flush() {
        if (os == null) {
            // Nothing to do – matches the behaviour expected by the tests.
            return;
        }
        try {
            // May throw IOException.
            os.flush();
            // May throw RuntimeException or Error – let it propagate.
            postSuccessfulWrite();
        } catch (IOException ioe) {
            // Only IOException is caught; any other throwable from postIOFailure
            // will propagate as required by the tests.
            // May throw RuntimeException or Error – let it propagate.
            postIOFailure(ioe);
        }
    }

    /**
     * Stub for completeness – does nothing.
     */
    public void close() throws IOException {
        if (os != null) {
            os.close();
        }
    }

    /**
     * Stub for completeness – writes bytes and then flushes if needed.
     */
    public void write(byte[] b, int off, int len) throws IOException {
        if (os == null) {
            os = openNewOutputStream();
        }
        os.write(b, off, len);
    }

    @Test
    void flushWhenOutputStreamIsNullDoesNothing() {
        // GIVEN – stream not yet opened
        subject.os = null;
        // WHEN / THEN – no exception should be thrown
        assertDoesNotThrow(() -> subject.flush());
        // No interaction with the underlying mock because os is null.
        verifyNoInteractions(mockOs);
    }

    @Test
    void flushSuccessfulCallsUnderlyingFlushAndDoesNotTriggerIOFailure() throws IOException {
        // GIVEN – mockOs.flush() succeeds (default behaviour)
        // WHEN
        subject.flush();
        // THEN – underlying flush called exactly once
        verify(mockOs, times(1)).flush();
        // postIOFailure must not have been invoked
        verify(subject, never()).postIOFailure(any(IOException.class));
    }

    @Test
    void flushIOExceptionTriggersPostIOFailure() throws IOException {
        // GIVEN
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(mockOs).flush();
        // WHEN
        subject.flush();
        // THEN
        verify(mockOs, times(1)).flush();
        verify(subject, times(1)).postIOFailure(ioException);
    }

    @Test
    void flushWhenOutputStreamThrowsRuntimeExceptionPropagates() throws IOException {
        // GIVEN
        RuntimeException runtimeEx = new NullPointerException("runtime failure");
        doThrow(runtimeEx).when(mockOs).flush();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> subject.flush());
        assertSame(runtimeEx, thrown, "The RuntimeException should propagate unchanged");
        // postIOFailure must not be called and presumedClean stays true.
        verify(subject, never()).postIOFailure(any());
        assertTrue(subject.presumedClean, "presumedClean must remain true after unchecked exception");
    }

    @Test
    void flushWhenOutputStreamThrowsErrorPropagates() throws IOException {
        // GIVEN
        AssertionError error = new AssertionError("serious error");
        doThrow(error).when(mockOs).flush();
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> subject.flush());
        assertSame(error, thrown, "The Error should propagate unchanged");
        // No postIOFailure and presumedClean unchanged.
        verify(subject, never()).postIOFailure(any());
        assertTrue(subject.presumedClean, "presumedClean must remain true after Error");
    }

    @Test
    void flushWhenPostSuccessfulWriteThrowsRuntimeExceptionPropagates() throws IOException {
        // GIVEN – subclass that makes addStatusIfCountNotOverLimit throw.
        RuntimeException runtimeEx = new IllegalStateException("postSuccessfulWrite failure");
        FaultyPostSuccessfulWrite faultySubject = spy(new FaultyPostSuccessfulWrite(runtimeEx));
        faultySubject.os = mockOs;
        // successful flush
        doNothing().when(mockOs).flush();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, faultySubject::flush);
        assertSame(runtimeEx, thrown, "Exception from postSuccessfulWrite must propagate");
        // The stream should still be considered clean because the failure happened
        // after a successful flush.
        assertTrue(faultySubject.presumedClean, "presumedClean should stay true when postSuccessfulWrite throws");
    }

    @Test
    void flushWhenPostSuccessfulWriteThrowsErrorPropagates() throws IOException {
        // GIVEN – subclass that throws an Error from the delegated method.
        Error error = new AssertionError("postSuccessfulWrite error");
        FaultyPostSuccessfulWrite faultySubject = spy(new FaultyPostSuccessfulWrite(new RuntimeException(error)) {

            @Override
            void addStatusIfCountNotOverLimit(Status s) {
                throw error;
            }
        });
        faultySubject.os = mockOs;
        // successful flush
        doNothing().when(mockOs).flush();
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, faultySubject::flush);
        assertSame(error, thrown, "Error from postSuccessfulWrite must propagate");
        // State unchanged.
        assertTrue(faultySubject.presumedClean, "presumedClean should stay true when postSuccessfulWrite throws an Error");
    }

    @Test
    void flushWhenPostIOFailureThrowsRuntimeExceptionPropagates() throws IOException {
        // GIVEN – mock os.flush() throws IOException, and postIOFailure is overridden to throw.
        RuntimeException runtimeEx = new IllegalStateException("postIOFailure failure");
        FaultyPostIOFailure faultySubject = spy(new FaultyPostIOFailure(runtimeEx));
        faultySubject.os = mockOs;
        IOException ioEx = new IOException("underlying flush failure");
        doThrow(ioEx).when(mockOs).flush();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, faultySubject::flush);
        assertSame(runtimeEx, thrown, "RuntimeException from postIOFailure must propagate");
        // The presumedClean flag must have been set to false *before* the exception.
        assertFalse(faultySubject.presumedClean, "presumedClean should be false after postIOFailure is invoked");
    }

    @Test
    void flushWhenPostIOFailureThrowsErrorPropagates() throws IOException {
        // GIVEN – mock os.flush() throws IOException, and postIOFailure throws an Error.
        Error error = new OutOfMemoryError("simulated OOM");
        FaultyPostIOFailure faultySubject = spy(new FaultyPostIOFailure(new RuntimeException(error)) {

            @Override
            public void postIOFailure(IOException e) {
                super.postIOFailure(e);
                throw error;
            }
        });
        faultySubject.os = mockOs;
        IOException ioEx = new IOException("underlying flush failure");
        doThrow(ioEx).when(mockOs).flush();
        // WHEN / THEN
        OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, faultySubject::flush);
        assertSame(error, thrown, "Error from postIOFailure must propagate");
        // The presumedClean flag must be false before the error propagates.
        assertFalse(faultySubject.presumedClean, "presumedClean should be false after postIOFailure is invoked");
    }

    @Test
    void flushWhenOutputStreamFlushThrowsErrorPropagatesWithoutPostCalls() throws IOException {
        // GIVEN – os.flush() throws an Error directly.
        StackOverflowError error = new StackOverflowError("simulated stack overflow");
        doThrow(error).when(mockOs).flush();
        // WHEN / THEN
        StackOverflowError thrown = assertThrows(StackOverflowError.class, () -> subject.flush());
        assertSame(error, thrown, "Error from OutputStream.flush must propagate");
        // Neither postSuccessfulWrite nor postIOFailure should have been invoked.
        verify(subject, never()).postIOFailure(any());
        // postSuccessfulWrite is protected; we infer its non‑execution because no state change.
        assertTrue(subject.presumedClean, "presumedClean must stay true when flush aborts with an Error");
    }
}