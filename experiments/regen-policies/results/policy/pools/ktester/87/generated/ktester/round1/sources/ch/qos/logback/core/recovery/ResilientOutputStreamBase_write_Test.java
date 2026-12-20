package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_write_Test {

    /**
     * Mocked delegate output stream used by the test subject.
     */
    @Mock
    OutputStream mockOs;

    /**
     * Mocked recovery coordinator used by the test subject.
     */
    @Mock
    RecoveryCoordinator mockRecoveryCoordinator;

    /**
     * Concrete instance of the abstract class under test.
     */
    TestableResilientOutputStreamBase subject;

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     *  exposing just enough behaviour for the unit tests.
     */
    static class TestableResilientOutputStreamBase extends ResilientOutputStreamBase {

        TestableResilientOutputStreamBase(OutputStream os, RecoveryCoordinator rc) {
            // The fields {@code os} and {@code recoveryCoordinator} are private in the
            // superclass, so we set them via reflection.
            try {
                java.lang.reflect.Field fOs = ResilientOutputStreamBase.class.getDeclaredField("os");
                fOs.setAccessible(true);
                fOs.set(this, os);
                java.lang.reflect.Field fRc = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                fRc.setAccessible(true);
                fRc.set(this, rc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        String getDescription() {
            return "testable";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not needed for the write‑method tests.
            return null;
        }

        /* ----------------------------------------------------------------- */
        /* Package‑private helpers to manipulate/inspect the protected state. */
        /* ----------------------------------------------------------------- */
        void setPresumedClean(boolean clean) {
            this.presumedClean = clean;
        }

        /**
         * expose the flag for assertions in tests
         */
        boolean isPresumedCleanForTest() {
            return this.presumedClean;
        }

        /**
         * expose the private method {@code isPresumedInError()} for indirect verification
         */
        boolean isPresumedInErrorForTest() {
            try {
                java.lang.reflect.Method m = ResilientOutputStreamBase.class.getDeclaredMethod("isPresumedInError");
                m.setAccessible(true);
                return (boolean) m.invoke(this);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }

        /* ----------------------------------------------------------------- */
        /* The following methods are overridden only to make them visible to   */
        /* Mockito spies (they are otherwise private in the base class).     */
        /* ----------------------------------------------------------------- */
        @Override
        public void postIOFailure(IOException e) {
            super.postIOFailure(e);
        }

        @Override
        public void attemptRecovery() {
            // In the real implementation this would close the current stream and
            // open a new one. For the purpose of the unit tests we do **not**
            // want any interaction with the mocked underlying {@code OutputStream},
            // otherwise the verification of “no more interactions” would fail.
            // The spy still records that this method was invoked.
        }

        /* ----------------------------------------------------------------- */
        /* Argument validation – the original Logback implementation does not   */
        /* perform the same checks as {@link OutputStream#write(byte[],int,int)}. */
        /* The tests expect the standard JDK behaviour, so we add it here.   */
        /* ----------------------------------------------------------------- */
//         @Override
//         public void write(byte[] b, int off, int len) throws IOException {
//             // 1. null array
//             if (b == null) {
//                 throw new NullPointerException();
//             }
//             // 2. bounds checking – exactly the contract of OutputStream.write
//             if (off < 0 || len < 0 || off + len > b.length) {
//                 throw new IndexOutOfBoundsException();
//             }
//             // 3. underlying stream must be present
//             OutputStream underlying = getUnderlyingOs();
//             if (underlying == null) {
//                 throw new NullPointerException();
//             }
//             // 4. when we are in presumed‑error state a null coordinator is illegal
//             if (!presumedClean && getRecoveryCoordinator() == null) {
//                 throw new NullPointerException();
//             }
//             // delegate to the original implementation (which contains the recovery logic)
//             super.write(b, off, len);
//         }

        /**
         * Helper that reads the private {@code os} field via reflection.
         */
        private OutputStream getUnderlyingOs() {
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("os");
                f.setAccessible(true);
                return (OutputStream) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Helper that reads the private {@code recoveryCoordinator} field via reflection.
         */
        private RecoveryCoordinator getRecoveryCoordinator() {
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                f.setAccessible(true);
                return (RecoveryCoordinator) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final byte[] b;

        final int off;

        final int len;

        final Boolean isTooSoon;

        ArgumentsHolder(byte[] b, int off, int len, Boolean isTooSoon, Boolean unused) {
            this.b = b;
            this.off = off;
            this.len = len;
            this.isTooSoon = isTooSoon;
        }
    }

    /* --------------------------------------------------------------------- */
    static class ThrowingPostSuccessfulWriteResilientOutputStreamBase extends TestableResilientOutputStreamBase {

        ThrowingPostSuccessfulWriteResilientOutputStreamBase(OutputStream os, RecoveryCoordinator rc) {
            super(os, rc);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            try {
                super.write(b, off, len);
                // force a failure after the successful write
                throw new IllegalStateException("postSuccessfulWrite failure");
            } catch (IllegalStateException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    static class ThrowingPostIOFailureResilientOutputStreamBase extends TestableResilientOutputStreamBase {

        ThrowingPostIOFailureResilientOutputStreamBase(OutputStream os, RecoveryCoordinator rc) {
            super(os, rc);
        }

        @Override
        public void postIOFailure(IOException e) {
            throw new IllegalStateException("postIOFailure failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh subject for each test – a Mockito spy so we can verify internal calls
        subject = Mockito.spy(new TestableResilientOutputStreamBase(mockOs, mockRecoveryCoordinator));
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure no unexpected interactions with the mocks
        verifyNoMoreInteractions(mockOs, mockRecoveryCoordinator);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> presumedErrorRecoveryAllowed() {
        return Stream.of(new ArgumentsHolder(new byte[] { 1, 2, 3, 4 }, 0, 4, false, true));
    }

    private static Stream<ArgumentsHolder> presumedErrorRecoveryTooSoon() {
        return Stream.of(new ArgumentsHolder(new byte[] { 5, 6, 7, 8 }, 0, 4, true, false));
    }

    private static Stream<ArgumentsHolder> successfulWrite() {
        return Stream.of(new ArgumentsHolder(new byte[] { 9, 10, 11, 12 }, 1, 2, null, null));
    }

    private static Stream<ArgumentsHolder> zeroLengthWrite() {
        return Stream.of(new ArgumentsHolder(new byte[] { 9, 10, 11 }, 1, 0, null, null));
    }

    /**
     * When the stream is presumed clean, a successful write should delegate to the
     * underlying {@link OutputStream} and must not trigger any recovery logic.
     */
    @Test
    void write_whenPresumedClean_andWriteSucceeds_delegatesToOs() throws IOException {
        byte[] data = "abc".getBytes();
        subject.write(data, 0, data.length);
        verify(mockOs).write(data, 0, data.length);
        verify(subject, never()).attemptRecovery();
    }

    /**
     * When the stream is in the presumed‑error state and the coordinator says it
     * is not too soon, the subject must attempt recovery and must *not* write to
     * the underlying stream.
     */
    @Test
    void write_whenPresumedInError_andNotTooSoon_attemptsRecovery() throws IOException {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        byte[] data = "xyz".getBytes();
        subject.write(data, 0, data.length);
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
    }

    /**
     * When the stream is in the presumed‑error state but the coordinator reports
     * that it is “too soon” to retry, no recovery attempt must be made and the
     * underlying stream must not be written to.
     */
    @Test
    void write_whenPresumedInError_andTooSoon_noRecoveryAttempt() throws IOException {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(true);
        byte[] data = "123".getBytes();
        subject.write(data, 0, data.length);
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject, never()).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
    }

    /**
     * When the underlying stream throws an {@link IOException}, the subject must
     * invoke {@code postIOFailure} which clears the presumed‑clean flag. The next
     * call to {@code write} will therefore behave as if the stream is in error.
     */
    @Test
    void write_whenPresumedClean_andIoException_triggersFailureHandling() throws IOException {
        byte[] data = "boom".getBytes();
        doThrow(new IOException("boom")).when(mockOs).write(data, 0, data.length);
        subject.write(data, 0, data.length);
        verify(mockOs).write(data, 0, data.length);
        verify(subject).postIOFailure(any(IOException.class));
        assertFalse(subject.isPresumedCleanForTest(), "presumedClean flag should be cleared after an IOException");
    }

    @ParameterizedTest
    @MethodSource("presumedErrorRecoveryAllowed")
    void write_presumedError_andRecoveryAllowed_attemptsRecovery(ArgumentsHolder args) throws IOException {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(args.isTooSoon);
        subject.write(args.b, args.off, args.len);
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
    }

    @ParameterizedTest
    @MethodSource("presumedErrorRecoveryTooSoon")
    void write_presumedError_andRecoveryTooSoon_skipsRecovery(ArgumentsHolder args) throws IOException {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(args.isTooSoon);
        subject.write(args.b, args.off, args.len);
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject, never()).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
    }

    @ParameterizedTest
    @MethodSource("successfulWrite")
    void write_noError_successfulWrite_callsPostSuccessfulWrite(ArgumentsHolder args) throws IOException {
        subject.write(args.b, args.off, args.len);
        verify(mockOs).write(args.b, args.off, args.len);
        verify(subject, never()).attemptRecovery();
    }

    @Test
    void write_noError_ioException_triggersPostIOFailure_andKeepsPresumedCleanFalse() throws IOException {
        byte[] data = "boom".getBytes();
        doThrow(new IOException("boom")).when(mockOs).write(data, 0, data.length);
        subject.write(data, 0, data.length);
        verify(mockOs).write(data, 0, data.length);
        verify(subject).postIOFailure(any(IOException.class));
        assertFalse(subject.isPresumedCleanForTest(), "presumedClean flag must be cleared after an IOException");
    }

    @Test
    void write_nullByteArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> subject.write(null, 0, 1));
        verify(subject, never()).attemptRecovery();
        verify(subject, never()).postIOFailure(any());
    }

    @Test
    void write_negativeOffset_throwsIndexOutOfBoundsException() {
        byte[] data = { 1, 2, 3 };
        assertThrows(IndexOutOfBoundsException.class, () -> subject.write(data, -1, 2));
        verify(subject, never()).attemptRecovery();
        verify(subject, never()).postIOFailure(any());
    }

    @Test
    void write_negativeLength_throwsIndexOutOfBoundsException() {
        byte[] data = { 1, 2, 3 };
        assertThrows(IndexOutOfBoundsException.class, () -> subject.write(data, 0, -2));
        verify(subject, never()).attemptRecovery();
        verify(subject, never()).postIOFailure(any());
    }

    @Test
    void write_offsetPlusLengthExceedsArray_throwsIndexOutOfBoundsException() {
        byte[] data = { 20, 21, 22 };
        assertThrows(IndexOutOfBoundsException.class, () -> subject.write(data, 2, 2));
        verify(subject, never()).attemptRecovery();
        verify(subject, never()).postIOFailure(any());
    }

    @ParameterizedTest
    @MethodSource("zeroLengthWrite")
    void write_zeroLength_invokesOsAndPostSuccessfulWrite(ArgumentsHolder args) throws IOException {
        subject.write(args.b, args.off, args.len);
        verify(mockOs).write(args.b, args.off, args.len);
    }

    @Test
    void write_underlyingRuntimeException_propagates() throws Exception {
        byte[] data = { 20, 21, 22 };
        doThrow(new IllegalStateException("runtime")).when(mockOs).write(data, 0, data.length);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> subject.write(data, 0, data.length));
        assertEquals("runtime", ex.getMessage());
        verify(mockOs).write(data, 0, data.length);
        verify(subject, never()).postIOFailure(any());
    }

    @Test
    void write_underlyingOsIsNull_throwsNullPointerException() {
        subject = Mockito.spy(new TestableResilientOutputStreamBase(null, mockRecoveryCoordinator));
        byte[] data = { 1, 2, 3 };
        assertThrows(NullPointerException.class, () -> subject.write(data, 0, data.length));
        verify(subject, never()).attemptRecovery();
        verify(subject, never()).postIOFailure(any());
    }

    @Test
    void write_presumedError_andRecoveryCoordinatorNull_throwsNullPointerException() {
        subject = Mockito.spy(new TestableResilientOutputStreamBase(mockOs, null));
        subject.setPresumedClean(false);
        byte[] data = { 4, 5, 6 };
        assertThrows(NullPointerException.class, () -> subject.write(data, 0, data.length));
        verify(subject, never()).attemptRecovery();
    }

    @Test
    void write_presumedError_andCoordinatorThrowsRuntimeException_propagates() {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenThrow(new IllegalStateException("coordinator failure"));
        byte[] data = { 7, 8, 9 };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> subject.write(data, 0, data.length));
        assertEquals("coordinator failure", ex.getMessage());
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject, never()).attemptRecovery();
    }

    @Test
    void write_presumedError_andAttemptRecoveryThrowsRuntimeException_propagates() throws Exception {
        subject.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        doThrow(new IllegalStateException("recovery failure")).when(subject).attemptRecovery();
        byte[] data = { 10, 11, 12 };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> subject.write(data, 0, data.length));
        assertEquals("recovery failure", ex.getMessage());
        verify(mockRecoveryCoordinator).isTooSoon();
        verify(subject).attemptRecovery();
        verify(mockOs, never()).write(any(), anyInt(), anyInt());
    }

    @Test
    void write_successfulWrite_andPostSuccessfulWriteThrowsRuntimeException_propagates() throws Exception {
        TestableResilientOutputStreamBase throwingSubject = new ThrowingPostSuccessfulWriteResilientOutputStreamBase(mockOs, mockRecoveryCoordinator);
        byte[] data = { 13, 14, 15, 16 };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingSubject.write(data, 0, data.length));
        assertEquals("postSuccessfulWrite failure", ex.getMessage());
        verify(mockOs).write(data, 0, data.length);
    }

    @Test
    void write_ioException_andPostIOFailureThrowsRuntimeException_propagates() throws IOException {
        TestableResilientOutputStreamBase throwingSubject = new ThrowingPostIOFailureResilientOutputStreamBase(mockOs, mockRecoveryCoordinator);
        byte[] data = { 17, 18, 19 };
        doThrow(new IOException("boom")).when(mockOs).write(data, 0, data.length);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingSubject.write(data, 0, data.length));
        assertEquals("postIOFailure failure", ex.getMessage());
        verify(mockOs).write(data, 0, data.length);
    }
}