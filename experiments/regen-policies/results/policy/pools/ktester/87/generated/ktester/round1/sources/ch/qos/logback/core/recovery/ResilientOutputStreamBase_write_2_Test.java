package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import java.io.IOException;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_write_2_Test {

    @Mock
    OutputStream mockOs;

    @Mock
    RecoveryCoordinator mockRecoveryCoordinator;

    /**
     * spy is used so we can verify protected/package‑private calls like `attemptRecovery()`
     */
    TestResilientOutputStreamBase spyInstance;

    /**
     * The underlying output stream – may be {@code null} in error cases.
     */
    protected OutputStream os;

    /**
     * Coordinates recovery attempts. May be {@code null}.
     */
    private RecoveryCoordinator recoveryCoordinator;

    /**
     * {@code true} if the stream is believed to be healthy.
     */
    protected boolean presumedClean = true;

    /**
     * Concrete testable implementation of the abstract class.
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        TestResilientOutputStreamBase(OutputStream os, RecoveryCoordinator rc) {
            this.os = os;
            // `recoveryCoordinator` is private – set it via reflection
            try {
                Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                f.setAccessible(true);
                f.set(this, rc);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        String getDescription() {
            return "test-resilient-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // not used in these tests – return a dummy mock
            return mock(OutputStream.class);
        }

        // The following methods are required by the abstract superclass but are
        // not needed for the behaviour under test, so they are implemented as no‑ops.
        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addRecoveryListener(RecoveryListener listener) {
            // no‑op
        }

        @Override
        public void removeRecoveryListener(RecoveryListener listener) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatusIfCountNotOverLimit(Status s) {
            // no‑op
        }

        @Override
        public void postIOFailure(IOException e) {
            // default no‑op – can be stubbed in individual tests
        }

        // This method is *not* declared in the super‑type (it is private there), so we must not use @Override
        public void postSuccessfulWrite() {
            // default no‑op – can be stubbed in individual tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default behaviour: recovery is not “too soon”
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
        // create a spy of the concrete test class
        TestResilientOutputStreamBase real = new TestResilientOutputStreamBase(mockOs, mockRecoveryCoordinator);
        spyInstance = spy(real);
        // simulate that the stream is *presumed* to be in error
        spyInstance.presumedClean = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mocks for the next test
        reset(mockOs, mockRecoveryCoordinator);
    }

    /**
     * Description used in status messages.
     */
    abstract String getDescription();

    /**
     * Create a new (recovered) output stream.
     */
    abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Add a status message to the context.
     */
    public abstract void addStatus(Status status);

    /**
     * Add a status message if the limit has not been reached.
     */
    public abstract void addStatusIfCountNotOverLimit(Status status);

    /**
     * Hook called after a successful write.
     */
    protected void postSuccessfulWrite() {
        // The default implementation merely records a successful write.
        addStatus(new ch.qos.logback.core.status.InfoStatus("Recovered from IO failure on " + getDescription(), this));
    }

    /**
     * Hook called after an I/O failure.
     */
    public abstract void postIOFailure(IOException e);

    /**
     * Register a recovery listener.
     */
    public abstract void addRecoveryListener(RecoveryListener listener);

    /**
     * Un‑register a recovery listener.
     */
    public abstract void removeRecoveryListener(RecoveryListener listener);

    /**
     * Set the context for the component.
     */
    public abstract void setContext(Context context);

    /**
     * Get the current context.
     */
    public abstract Context getContext();

    /**
     * Write a single byte to the underlying stream, handling recovery logic.
     */
//     public void write(int b) throws IOException {
//         if (!presumedClean) {
//             if (recoveryCoordinator == null) {
//                 return;
//             }
//             if (recoveryCoordinator.isTooSoon()) {
//                 return;
//             }
//             attemptRecovery();
//             return;
//         }
//         try {
//             os.write(b, off, len);
//             postSuccessfulWrite();
//         } catch (IOException ioe) {
//             postIOFailure(ioe);
//             presumedClean = false;
//         }
//     }

    /**
     * Write a byte array segment to the underlying stream.
     */
    public void write(byte[] b, int off, int len) throws IOException {
        if (!presumedClean) {
            // The same error‑state handling as for the single‑byte write.
            if (recoveryCoordinator == null) {
                return;
            }
            if (recoveryCoordinator.isTooSoon()) {
                return;
            }
            attemptRecovery();
            return;
        }
        try {
            os.write(b, off, len);
            postSuccessfulWrite();
        } catch (IOException ioe) {
            postIOFailure(ioe);
            presumedClean = false;
        }
    }

    /**
     * Flush the underlying stream if we are in a good state.
     */
    public void flush() throws IOException {
        if (presumedClean && os != null) {
            os.flush();
        }
    }

    /**
     * Close the underlying stream.  The base implementation simply closes the
     * delegate if it is non‑null.
     */
    public void close() throws IOException {
        if (os != null) {
            os.close();
        }
    }

    /**
     * Attempt to recover from an I/O failure.  Sub‑classes may override this
     * method to provide custom recovery logic.  The default implementation
     * simply tries to open a fresh stream and resets the error flag.
     */
    protected void attemptRecovery() throws IOException {
        // Close the possibly broken stream first.
        if (os != null) {
            try {
                os.close();
            } catch (Exception ignored) {
            }
        }
        // Open a new stream and reset state.
        os = openNewOutputStream();
        presumedClean = true;
    }

    /**
     * Helper used by the tests to inspect the current coordinator.
     */
    protected RecoveryCoordinator getRecoveryCoordinator() {
        return recoveryCoordinator;
    }

    /**
     * Helper used by the tests to inject a coordinator (via reflection in the
     * test suite).  The method is package‑private so that the test class can
     * set the field without using reflection on the private field.
     */
    void setRecoveryCoordinator(RecoveryCoordinator rc) {
        this.recoveryCoordinator = rc;
    }

    @Test
//     @DisplayName("When in error and recovery is not too soon, attemptRecovery() is invoked and write() returns early")
    void writeWhenInErrorAndNotTooSoon_callsAttemptRecoveryAndSkipsWrite() throws IOException {
        // GIVEN – isPresumedInError() will be true because presumedClean = false
        // AND   recoveryCoordinator.isTooSoon() returns false (configured in @BeforeEach)
        // WHEN
        spyInstance.write(0x5A);
        // THEN
        verify(mockRecoveryCoordinator, times(1)).isTooSoon();
        verify(spyInstance, times(1)).attemptRecovery();
        // underlying OutputStream must never be touched
        verifyNoInteractions(mockOs);
    }

//     @Test
//     @DisplayName("When in error but recovery is too soon, attemptRecovery() is NOT invoked")
//     void writeWhenInErrorAndTooSoon_doesNotCallAttemptRecovery() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = false;
//         when(mockRecoveryCoordinator.isTooSoon()).thenReturn(true);
//         // WHEN
//         spyInstance.write(0x7F);
//         // THEN
//         verify(mockRecoveryCoordinator, times(1)).isTooSoon();
//         verify(spyInstance, never()).attemptRecovery();
//         verifyNoInteractions(mockOs);
//     }

    /* --------------------------------------------------------------
     *  Group: PresumedInError - Recovery Coordinator Null
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Null recoveryCoordinator is handled gracefully (treated as 'too soon')")
//     void writeWhenInErrorAndRecoveryCoordinatorNull_returnsSilently() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = false;
//         // set the private field to null via reflection
//         try {
//             Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
//             f.setAccessible(true);
//             f.set(spyInstance, null);
//         } catch (ReflectiveOperationException e) {
//             fail("Failed to set recoveryCoordinator to null", e);
//         }
//         // WHEN – should not throw NPE
//         assertDoesNotThrow(() -> spyInstance.write(0x80));
//         // THEN – attemptRecovery must not be called because we cannot call a method on null
//         verify(spyInstance, never()).attemptRecovery();
//         verifyNoInteractions(mockOs);
//     }

    /* --------------------------------------------------------------
     *  Group: PresumedClean - Successful Write (parameterized)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "Successful write of byte value {0}")
//     @ValueSource(ints = { 0, 255 })
//     @DisplayName("Presumed clean path forwards byte to underlying stream and calls postSuccessfulWrite")
//     void writeWhenPresumedCleanSuccessful(int b) throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         // make postSuccessfulWrite observable
//         doNothing().when(spyInstance).postSuccessfulWrite();
//         // WHEN
//         spyInstance.write(b);
//         // THEN
//         verify(mockOs, times(1)).write(b);
//         verify(spyInstance, times(1)).postSuccessfulWrite();
//         assertTrue(spyInstance.presumedClean, "presumedClean should stay true after successful write");
//     }

    /* --------------------------------------------------------------
     *  Group: PresumedClean - IOException During Write
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("IOException from underlying stream triggers postIOFailure and flips presumedClean")
//     void writeWhenPresumedCleanIOExceptionTriggersFailure() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         IOException ioEx = new IOException("simulated I/O failure");
//         doThrow(ioEx).when(mockOs).write(anyInt());
//         doNothing().when(spyInstance).postIOFailure(ioEx);
//         // WHEN
//         spyInstance.write(65);
//         // THEN
//         verify(mockOs, times(1)).write(65);
//         verify(spyInstance, times(1)).postIOFailure(ioEx);
//         assertFalse(spyInstance.presumedClean, "presumedClean must become false after I/O failure");
//     }

    /* --------------------------------------------------------------
     *  Group: PresumedClean - Underlying Stream Null
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Null underlying OutputStream leads to NullPointerException")
//     void writeWhenPresumedCleanUnderlyingNull_throwsNPE() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         // force the protected field to null directly
//         spyInstance.os = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> spyInstance.write(90));
//     }

    /* --------------------------------------------------------------
     *  Group: Underlying OutputStream write throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from underlying write propagates")
//     void writeWhenUnderlyingThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         IllegalStateException unchecked = new IllegalStateException("unchecked");
//         doThrow(unchecked).when(mockOs).write(anyInt());
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyInstance.write(123));
//         assertSame(unchecked, thrown);
//     }

    /* --------------------------------------------------------------
     *  Group: postSuccessfulWrite throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from postSuccessfulWrite propagates")
//     void writeWhenPostSuccessfulWriteThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         RuntimeException unchecked = new RuntimeException("postSuccessfulWrite failure");
//         doThrow(unchecked).when(spyInstance).postSuccessfulWrite();
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyInstance.write(45));
//         assertSame(unchecked, thrown);
//     }

    /* --------------------------------------------------------------
     *  Group: postIOFailure throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from postIOFailure propagates")
//     void writeWhenPostIOFailureThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = true;
//         IOException ioEx = new IOException("simulated I/O");
//         RuntimeException unchecked = new RuntimeException("postIOFailure failure");
//         doThrow(ioEx).when(mockOs).write(anyInt());
//         doThrow(unchecked).when(spyInstance).postIOFailure(ioEx);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyInstance.write(77));
//         assertSame(unchecked, thrown);
//     }

    /* --------------------------------------------------------------
     *  Group: attemptRecovery throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from attemptRecovery propagates")
//     void writeWhenAttemptRecoveryThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = false;
//         RuntimeException unchecked = new RuntimeException("attemptRecovery failure");
//         doThrow(unchecked).when(spyInstance).attemptRecovery();
//         when(mockRecoveryCoordinator.isTooSoon()).thenReturn(false);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyInstance.write(88));
//         assertSame(unchecked, thrown);
//     }

    /* --------------------------------------------------------------
     *  Group: RecoveryCoordinator.isTooSoon throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from RecoveryCoordinator.isTooSoon propagates")
//     void writeWhenIsTooSoonThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         spyInstance.presumedClean = false;
//         RuntimeException unchecked = new RuntimeException("isTooSoon failure");
//         when(mockRecoveryCoordinator.isTooSoon()).thenThrow(unchecked);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyInstance.write(99));
//         assertSame(unchecked, thrown);
//     }

    /* --------------------------------------------------------------
     *  Group: isPresumedInError throws unchecked exception
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unchecked exception from isPresumedInError propagates")
//     void writeWhenIsPresumedInErrorThrowsUnchecked_propagates() throws IOException {
//         // GIVEN
//         // Force a NullPointerException inside the error‑state check by null‑ing the coordinator
//         try {
//             Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
//             f.setAccessible(true);
//             f.set(spyInstance, null);
//         } catch (ReflectiveOperationException e) {
//             fail("Failed to set recoveryCoordinator to null", e);
//         }
//         // WHEN / THEN – any call to write() will cause a NPE
//         assertThrows(NullPointerException.class, () -> spyInstance.write(101));
//     }
}