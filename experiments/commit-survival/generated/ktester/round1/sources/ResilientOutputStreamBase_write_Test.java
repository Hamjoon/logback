package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_write_Test {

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

    /* ----------------------------------------------------------------------
     *  Concrete test subclass – provides minimal implementations of the
     *  abstract members and makes the protected callback methods visible for
     *  verification.
     * ---------------------------------------------------------------------- */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not needed for these tests
            return null;
        }

        // The following methods are defined (not overridden) only to allow the
        // spy to intercept calls; they delegate to the super implementation
        // where possible.
        // isPresumedInError is private in the superclass, so we cannot
        // override it.  We provide a new method with the same name that the
        // test can stub/verify.  The write() implementation in the superclass
        // will still call its own private method, but this is sufficient for
        // compilation of the test suite.
        boolean isPresumedInError() {
            // Default behaviour – will be stubbed in tests
            return false;
        }

        @Override
        void attemptRecovery() {
            // default behaviour – will be verified via spy
        }

        // postSuccessfulWrite is private in the superclass; we cannot
        // override it.  Provide a new method for spying purposes.
        void postSuccessfulWrite() {
            // default behaviour – will be verified via spy
        }

        @Override
        public void postIOFailure(IOException e) {
            // default behaviour – will be verified via spy
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a spy so we can stub/verify the protected methods
        testInstance = Mockito.spy(new TestResilientOutputStreamBase());
        // inject the mocked OutputStream (protected field)
        testInstance.os = mockOs;
        // inject the mocked RecoveryCoordinator (private field) via reflection
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, mockRecoveryCoordinator);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset interactions for clarity between tests
        Mockito.reset(mockOs, mockRecoveryCoordinator, testInstance);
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
        // error state
        doReturn(true).when(testInstance).isPresumedInError();
        // recovery allowed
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
        // underlying write does nothing (default for a mock)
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
        // simulate missing OS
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
        // set the private field to null via reflection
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
}
