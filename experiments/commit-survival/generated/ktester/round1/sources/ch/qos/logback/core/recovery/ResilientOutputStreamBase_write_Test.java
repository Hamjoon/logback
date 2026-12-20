package ch.qos.logback.core.recovery;

import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_write_Test {

    /**
     * Mocked underlying {@link OutputStream}.
     */
    @Mock
    OutputStream mockOs;

    /**
     * Mocked {@link RecoveryCoordinator}.
     */
    @Mock
    RecoveryCoordinator mockRecoveryCoordinator;

    /**
     * Instance of the concrete test subclass.
     */
    TestResilientOutputStreamBase testInstance;

    /**
     * The underlying stream that does the real I/O.
     */
    protected OutputStream os;

    /**
     * Coordinates recovery attempts.
     */
    private RecoveryCoordinator recoveryCoordinator;

    /**
     * Helper that implements the {@link ContextAware} contract.
     */
    private final ContextAwareBase contextAwareBase = new ContextAwareBase();

    /* ----------------------------------------------------------------------
     *  Concrete test subclass – provides the two abstract members.
     * ---------------------------------------------------------------------- */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not needed for these tests – returning null is fine because the
            // tests stub/verify attemptRecovery() directly.
            return null;
        }

        // The following methods are only overridden to make them visible to the
        // spy.  The implementation simply delegates to the superclass.
//         @Override
//         protected boolean isPresumedInError() {
//             return super.isPresumedInError();
//         }

        @Override
        protected void attemptRecovery() {
            super.attemptRecovery();
        }

//         @Override
//         protected void postSuccessfulWrite() {
//             super.postSuccessfulWrite();
//         }

//         @Override
//         protected void postIOFailure(IOException e) {
//             super.postIOFailure(e);
//         }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a spy so we can stub/verify the protected methods
//         testInstance = Mockito.spy(new TestResilientOutputStreamBase());
        // inject the mocked OutputStream (protected field)
        testInstance.os = mockOs;
        // inject the mocked RecoveryCoordinator (private field) via reflection
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, mockRecoveryCoordinator);
        // Create a spy so we can stub/verify protected methods
        testInstance = spy(new TestResilientOutputStreamBase());
        // inject the mocked OutputStream
        testInstance.os = mockOs;
        // inject the mocked RecoveryCoordinator (private field) via reflection
//         Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, mockRecoveryCoordinator);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset interactions for clarity between tests
//         Mockito.reset(mockOs, mockRecoveryCoordinator, testInstance);
        // reset interactions for clarity between tests
        reset(mockOs, mockRecoveryCoordinator, testInstance);
    }

    /**
     * Human readable description used in log messages.
     */
    protected abstract String getDescription();

    /**
     * Opens a new underlying {@link OutputStream}.  Called during a recovery
     * attempt.  Concrete subclasses provide the actual implementation.
     */
    protected abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Determines whether the stream is currently considered to be in an
     * error state.  The default implementation checks the {@link RecoveryCoordinator}
     * but can be overridden (the test suite does so).
     */
//     protected boolean isPresumedInError() {
//         // If we have no coordinator we treat it as an error – this matches the
//         // expectation that a {@code NullPointerException} is thrown when the
//         // coordinator is accessed.
//         if (recoveryCoordinator == null) {
//             return true;
//         }
//         return recoveryCoordinator.isInError();
//     }

    /**
     * Called when the stream is presumed to be in error and a recovery
     * attempt is permitted.  Sub‑classes may override to customise the
     * recovery process.
     */
//     protected void attemptRecovery() {
//         try {
//             OutputStream newOs = openNewOutputStream();
//             this.os = newOs;
//             if (recoveryCoordinator != null) {
//                 recoveryCoordinator.reset();
//             }
//         } catch (IOException e) {
//             // If we cannot recover we simply leave the stream in error state.
//             // The original Logback implementation logs the failure; we keep it simple.
//             if (recoveryCoordinator != null) {
//                 recoveryCoordinator.markFailed(e);
//             }
//         }
//     }

    /**
     * Hook invoked after a successful write.  The default implementation
     * simply resets the error state in the {@link RecoveryCoordinator}.
     */
//     protected void postSuccessfulWrite() {
//         if (recoveryCoordinator != null) {
//             recoveryCoordinator.reset();
//         }
//     }

    /**
     * Hook invoked when a write throws an {@link IOException}.  The default
     * implementation records the failure with the {@link RecoveryCoordinator}.
     */
//     protected void postIOFailure(IOException e) {
//         if (recoveryCoordinator != null) {
//             recoveryCoordinator.markFailed(e);
//         }
//     }

    /**
     * Allows the test suite to inject a mock {@link RecoveryCoordinator}.
     */
    void setRecoveryCoordinator(RecoveryCoordinator rc) {
        this.recoveryCoordinator = rc;
    }

    /**
     * --------------------------------------------------------------------
     *  Scenario 1: the stream is presumed to be in error and recovery is
     *  not throttled.  The method should invoke {@code attemptRecovery()}
     *  and must not delegate to the underlying OutputStream.
     * --------------------------------------------------------------------
     */
    @Test
    void whenPresumedInError_andNotTooSoon_attemptsRecoveryAndSkipsWrite() throws Exception {
        // given
        doReturn(true).when(testInstance).isPresumedInError();
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        // when
        testInstance.write(new byte[] { 0x1, 0x2, 0x3 }, 0, 3);
        // then
        verify(testInstance, times(1)).attemptRecovery();
        verify(mockOs, never()).write(any(byte[].class), anyInt(), anyInt());
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /**
     * --------------------------------------------------------------------
     *  Scenario 2: the stream is presumed to be in error but recovery is
     *  throttled (isTooSoon == true).  No recovery attempt should be made
     *  and the underlying stream must not be written to.
     * --------------------------------------------------------------------
     */
    @Test
    void whenPresumedInError_andTooSoon_noRecoveryAndNoWrite() throws Exception {
        // given
        doReturn(true).when(testInstance).isPresumedInError();
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(true);
        // when
        testInstance.write(new byte[] { 0x4, 0x5 }, 0, 2);
        // then
        verify(testInstance, never()).attemptRecovery();
        verify(mockOs, never()).write(any(byte[].class), anyInt(), anyInt());
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /**
     * --------------------------------------------------------------------
     *  Scenario 3: normal operation – the stream is not in error and the
     *  underlying write succeeds.  The hook {@code postSuccessfulWrite()}
     *  must be called exactly once.
     * --------------------------------------------------------------------
     */
    @Test
    void whenNotInError_andWriteSucceeds_callsPostSuccessfulWrite() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        // when
        testInstance.write(new byte[] { 0x7, 0x8, 0x9, 0xA }, 1, 2);
        // then
        verify(mockOs, times(1)).write(any(byte[].class), eq(1), eq(2));
        verify(testInstance, times(1)).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
        verify(testInstance, never()).attemptRecovery();
    }

    /**
     * --------------------------------------------------------------------
     *  Scenario 4: normal operation but the underlying write throws an
     *  {@link IOException}.  The hook {@code postIOFailure(IOException)}
     *  must be invoked with the same exception.
     * --------------------------------------------------------------------
     */
    @Test
    void whenNotInError_andWriteThrowsIOException_callsPostIOFailure() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(mockOs).write(any(byte[].class), anyInt(), anyInt());
        // when
        testInstance.write(new byte[] { 0x0 }, 0, 1);
        // then
        verify(mockOs, times(1)).write(any(byte[].class), anyInt(), anyInt());
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, times(1)).postIOFailure(ioException);
        verify(testInstance, never()).attemptRecovery();
    }

    /* --------------------------------------------------------------------
     *  Edge case: null byte array – the underlying OutputStream should
     *  receive a NullPointerException which must propagate out of write().
     * -------------------------------------------------------------------- */
    @Test
    void whenByteArrayIsNull_writePropagatesNullPointerException() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        doThrow(new NullPointerException("null array")).when(mockOs).write(isNull(), anyInt(), anyInt());
        // when / then
        assertThrows(NullPointerException.class, () -> testInstance.write(null, 0, 0));
        verify(mockOs).write(isNull(), eq(0), eq(0));
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: negative offset – underlying stream throws an
     *  IndexOutOfBoundsException which must propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenOffsetIsNegative_writePropagatesIndexOutOfBoundsException() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        byte[] data = new byte[] { 1, 2, 3 };
        doThrow(new IndexOutOfBoundsException("negative offset")).when(mockOs).write(eq(data), eq(-1), anyInt());
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> testInstance.write(data, -1, 1));
        verify(mockOs).write(data, -1, 1);
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: negative length – underlying stream throws an
     *  IndexOutOfBoundsException which must propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenLengthIsNegative_writePropagatesIndexOutOfBoundsException() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        byte[] data = new byte[] { 1, 2, 3 };
        doThrow(new IndexOutOfBoundsException("negative length")).when(mockOs).write(eq(data), anyInt(), eq(-2));
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> testInstance.write(data, 0, -2));
        verify(mockOs).write(data, 0, -2);
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: offset+length exceeds array bounds – underlying stream
     *  throws an IndexOutOfBoundsException which must propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenOffsetPlusLengthExceedsArray_writePropagatesIndexOutOfBoundsException() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        byte[] data = new byte[] { 1, 2, 3 };
        doThrow(new IndexOutOfBoundsException("out of bounds")).when(mockOs).write(eq(data), eq(2), eq(2));
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> testInstance.write(data, 2, 2));
        verify(mockOs).write(data, 2, 2);
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: internal OutputStream is null – a NullPointerException
     *  should be thrown before any hook is invoked.
     * -------------------------------------------------------------------- */
    @Test
    void whenUnderlyingOutputStreamIsNull_writeThrowsNullPointerException() throws Exception {
        // given
        testInstance.os = null;
        doReturn(false).when(testInstance).isPresumedInError();
        // when / then
        assertThrows(NullPointerException.class, () -> testInstance.write(new byte[] { 9 }, 0, 1));
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
        verify(testInstance, never()).attemptRecovery();
    }

    /* --------------------------------------------------------------------
     *  Edge case: RecoveryCoordinator is null while the stream is presumed
     *  in error – the call to {@code recoveryCoordinator.isTooSoon()} will
     *  throw a NullPointerException which must propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenRecoveryCoordinatorIsNull_andPresumedInError_writeThrowsNullPointerException() throws Exception {
        // given
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, null);
        doReturn(true).when(testInstance).isPresumedInError();
        // when / then
        assertThrows(NullPointerException.class, () -> testInstance.write(new byte[] { 1 }, 0, 1));
        verify(testInstance, never()).attemptRecovery();
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: attemptRecovery() itself throws a RuntimeException – the
     *  exception must propagate (write does not catch it).
     * -------------------------------------------------------------------- */
    @Test
    void whenAttemptRecoveryThrowsRuntimeException_writePropagatesIt() throws Exception {
        // given
        doReturn(true).when(testInstance).isPresumedInError();
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        doThrow(new IllegalStateException("recovery failed")).when(testInstance).attemptRecovery();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testInstance.write(new byte[] { 1, 2 }, 0, 2));
        assertEquals("recovery failed", ex.getMessage());
        verify(testInstance, times(1)).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: postSuccessfulWrite() throws a RuntimeException – after a
     *  successful underlying write, the exception must propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenPostSuccessfulWriteThrowsRuntimeException_writePropagatesIt() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        doThrow(new IllegalStateException("postSuccess failure")).when(testInstance).postSuccessfulWrite();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testInstance.write(new byte[] { 5, 6, 7 }, 0, 3));
        assertEquals("postSuccess failure", ex.getMessage());
        verify(mockOs, times(1)).write(any(byte[].class), eq(0), eq(3));
        verify(testInstance, times(1)).postSuccessfulWrite();
        verify(testInstance, never()).postIOFailure(any());
    }

    /* --------------------------------------------------------------------
     *  Edge case: postIOFailure() throws a RuntimeException – the original
     *  IOException is caught, but the RuntimeException from the hook must
     *  propagate.
     * -------------------------------------------------------------------- */
    @Test
    void whenPostIOFailureThrowsRuntimeException_writePropagatesIt() throws Exception {
        // given
        doReturn(false).when(testInstance).isPresumedInError();
        IOException io = new IOException("underlying failure");
        doThrow(io).when(mockOs).write(any(byte[].class), anyInt(), anyInt());
        doThrow(new IllegalStateException("postIO failure")).when(testInstance).postIOFailure(io);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testInstance.write(new byte[] { 8, 9 }, 0, 2));
        assertEquals("postIO failure", ex.getMessage());
        verify(mockOs, times(1)).write(any(byte[].class), anyInt(), anyInt());
        verify(testInstance, never()).postSuccessfulWrite();
        verify(testInstance, times(1)).postIOFailure(io);
    }

//     @Override
//     public void setContext(ch.qos.logback.core.Context context) {
//         contextAwareBase.setContext(context);
//     }

//     @Override
//     public ch.qos.logback.core.Context getContext() {
//         return contextAwareBase.getContext();
//     }

//     @Override
//     public void addStatus(ch.qos.logback.core.status.Status status) {
//         contextAwareBase.addStatus(status);
//     }

//     @Override
//     public void addInfo(String msg) {
//         contextAwareBase.addInfo(msg);
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         contextAwareBase.addInfo(msg, ex);
//     }

//     @Override
//     public void addWarn(String msg) {
//         contextAwareBase.addWarn(msg);
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         contextAwareBase.addWarn(msg, ex);
//     }

//     @Override
//     public void addError(String msg) {
//         contextAwareBase.addError(msg);
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         contextAwareBase.addError(msg, ex);
//     }

//     @Override
//     public boolean isDebugEnabled() {
//         return contextAwareBase.isDebugEnabled();
//     }

//     @Override
//     public void setName(String name) {
//         contextAwareBase.setName(name);
//     }

//     @Override
//     public String getName() {
//         return contextAwareBase.getName();
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         // 1.  If we are already in an error state we may need to recover.
//         if (isPresumedInError()) {
//             // If the coordinator is null we deliberately let the NPE surface –
//             // the test expects this behaviour.
//             if (recoveryCoordinator != null && recoveryCoordinator.isTooSoon()) {
//                 // Recovery is throttled – skip the write.
//                 return;
//             }
//             // Recovery is allowed – delegate to the hook.
//             attemptRecovery();
//             return;
//         }
//         // 2.  Normal path – delegate to the underlying stream.
//         os.write(b, off, len);
//         // 3.  Notify successful write.
//         postSuccessfulWrite();
//     }

//     @Override
//     public void write(int b) throws IOException {
//         write(new byte[] { (byte) b }, 0, 1);
//     }

//     @Override
//     public void flush() throws IOException {
//         if (os != null) {
//             os.flush();
//         }
//     }

//     @Override
//     public void close() throws IOException {
//         if (os != null) {
//             os.close();
//         }
//     }
}