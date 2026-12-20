package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_write_2_Test {

    @Mock
    OutputStream mockOs;

    @Mock
    RecoveryCoordinator mockCoordinator;

    @Mock
    Context mockContext;

    TestResilientOutputStreamBase testInstance;

    /**
     * Concrete subclass used only for the tests – it records which hooks are called.
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        // flags that allow the test to verify which protected/package‑private methods were invoked
        boolean recoveryAttempted = false;

        boolean successfulWriteCalled = false;

        boolean ioFailureCalled = false;

        IOException ioFailureException = null;

        TestResilientOutputStreamBase(OutputStream os) {
            this.os = os;
        }

        @Override
        protected String getDescription() {
            return "test-output-stream";
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // not used in these tests
            return os;
        }

        // The superclass defines this method (protected) – we override it to record the call.
//         @Override
//         protected void attemptRecovery() throws IOException {
//             recoveryAttempted = true;
//         }

        // The superclass defines this method (protected) – we override it to record the call.
//         @Override
//         protected void postSuccessfulWrite() {
//             successfulWriteCalled = true;
//         }

        // In ResilientOutputStreamBase the method is public, therefore we must keep the
        // same (or broader) visibility when overriding.
        @Override
        public void postIOFailure(IOException e) {
            ioFailureCalled = true;
            ioFailureException = e;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create the concrete test instance with a mocked underlying OutputStream
        testInstance = new TestResilientOutputStreamBase(mockOs);
        // inject the mocked RecoveryCoordinator (field is private)
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, mockCoordinator);
        // inject a mocked Context (optional – only needed if the implementation uses it)
        testInstance.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset the flags for the next test
        testInstance.recoveryAttempted = false;
        testInstance.successfulWriteCalled = false;
        testInstance.ioFailureCalled = false;
        testInstance.ioFailureException = null;
    }

    /**
     * Scenario: the stream is presumed to be in error and the coordinator says it is
     * not too soon to try recovery. The method should invoke {@code attemptRecovery()}
     * and then return without writing.
     */
    @Test
    void write_presumedInError_recoveryNotTooSoon_attemptsRecovery() throws Exception {
        // make the stream think it is in error
        // protected field, can be set directly
        testInstance.presumedClean = false;
        // coordinator says we can try recovery now
        when(mockCoordinator.isTooSoon()).thenReturn(false);
        testInstance.write(0x5A);
        assertTrue(testInstance.recoveryAttempted, "attemptRecovery() should have been called when in error and not too soon");
        // ensure no write was delegated to the underlying stream
        verifyNoInteractions(mockOs);
    }

    /**
     * Scenario: the stream is presumed to be in error but the coordinator says it is
     * too soon to attempt recovery. No recovery attempt should be made and no write
     * should be performed.
     */
    @Test
    void write_presumedInError_recoveryTooSoon_noRecovery() throws Exception {
        testInstance.presumedClean = false;
        when(mockCoordinator.isTooSoon()).thenReturn(true);
        testInstance.write(0x5A);
        assertFalse(testInstance.recoveryAttempted, "attemptRecovery() must NOT be called when recovery is too soon");
        verifyNoInteractions(mockOs);
    }

    /**
     * Scenario: the stream is *not* in error. The underlying OutputStream writes successfully.
     * The method should delegate the write and then call {@code postSuccessfulWrite()}.
     */
    @Test
    void write_notInError_successfulWrite_delegatesAndCallsPostSuccessfulWrite() throws Exception {
        // stream is considered clean
        testInstance.presumedClean = true;
        // os.write should succeed (default Mockito behaviour does nothing)
        testInstance.write(0x7F);
        // verify delegation
        verify(mockOs, times(1)).write(0x7F);
        // verify post‑write hook
        assertTrue(testInstance.successfulWriteCalled, "postSuccessfulWrite() should be invoked after a successful write");
        // no recovery attempt nor IO‑failure handling
        assertFalse(testInstance.recoveryAttempted);
        assertFalse(testInstance.ioFailureCalled);
    }

    /**
     * Scenario: the stream is *not* in error but the underlying OutputStream throws an
     * {@link IOException}. The method must catch the exception and invoke {@code postIOFailure()}.
     */
    @Test
    void write_notInError_ioException_callsPostIOFailure() throws Exception {
        testInstance.presumedClean = true;
        IOException ioEx = new IOException("simulated write failure");
        doThrow(ioEx).when(mockOs).write(anyInt());
        testInstance.write(0x01);
        // verify that the underlying stream was indeed called
        verify(mockOs, times(1)).write(0x01);
        // verify that the failure hook was called with the same exception
        assertTrue(testInstance.ioFailureCalled, "postIOFailure() should be called on IOException");
        assertSame(ioEx, testInstance.ioFailureException, "postIOFailure() should receive the original IOException");
        // no successful‑write hook should be triggered
        assertFalse(testInstance.successfulWriteCalled);
    }

    /**
     * When the underlying {@code OutputStream} reference is {@code null} and the
     * stream is *not* presumed to be in error, a {@link NullPointerException}
     * should propagate out of {@code write(int)}.
     */
    @Test
    void write_nullUnderlyingOutputStream_throwsNPE() throws Exception {
        // make the stream healthy
        testInstance.presumedClean = true;
        // force the protected field to null
        testInstance.os = null;
        assertThrows(NullPointerException.class, () -> testInstance.write(0), "NPE should be thrown when os is null and write is attempted");
    }

    /**
     * When {@code recoveryCoordinator} is {@code null} and the stream is
     * presumed to be in error, accessing {@code isTooSoon()} must throw a
     * {@link NullPointerException}.
     */
    @Test
    void write_nullRecoveryCoordinator_throwsNPE() throws Exception {
        // stream is in error
        testInstance.presumedClean = false;
        // remove the coordinator via reflection
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(testInstance, null);
        assertThrows(NullPointerException.class, () -> testInstance.write(1), "NPE should be thrown when recoveryCoordinator is null and isPresumedInError() is true");
    }

    /**
     * If {@code attemptRecovery()} throws a runtime exception, it must propagate
     * out of {@code write(int)} unchanged.
     */
    @Test
    void write_attemptRecoveryThrowsRuntimeException_propagates() throws Exception {
        testInstance.presumedClean = false;
        when(mockCoordinator.isTooSoon()).thenReturn(false);
        // spy the test instance so we can stub attemptRecovery()
        TestResilientOutputStreamBase spy = spy(testInstance);
        doThrow(new IllegalStateException("recovery failed")).when(spy).attemptRecovery();
        // re‑inject the coordinator into the spy (the field is private)
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(spy, mockCoordinator);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.write(2), "RuntimeException from attemptRecovery() must propagate");
        assertEquals("recovery failed", ex.getMessage());
    }

    /**
     * If {@code postSuccessfulWrite()} throws a runtime exception after a
     * successful underlying write, the exception must propagate.
     */
    @Test
    void write_postSuccessfulWriteThrowsRuntimeException_propagates() throws Exception {
        testInstance.presumedClean = true;
        // spy and stub postSuccessfulWrite()
        TestResilientOutputStreamBase spy = spy(testInstance);
        doThrow(new IllegalStateException("post-success hook failed")).when(spy).postSuccessfulWrite();
        // underlying write should succeed (default mock behaviour)
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.write(3), "RuntimeException from postSuccessfulWrite() must propagate");
        assertEquals("post-success hook failed", ex.getMessage());
        // verify that the underlying stream was indeed called
        verify(mockOs, times(1)).write(3);
    }

    /**
     * If {@code postIOFailure()} throws a runtime exception after catching an
     * {@link IOException}, the runtime exception must propagate.
     */
    @Test
    void write_postIOFailureThrowsRuntimeException_propagates() throws Exception {
        testInstance.presumedClean = true;
        IOException ioEx = new IOException("simulated write failure");
        doThrow(ioEx).when(mockOs).write(anyInt());
        // spy and stub postIOFailure()
        TestResilientOutputStreamBase spy = spy(testInstance);
        doThrow(new IllegalStateException("post-failure hook failed")).when(spy).postIOFailure(any(IOException.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.write(4), "RuntimeException from postIOFailure() must propagate");
        assertEquals("post-failure hook failed", ex.getMessage());
        // verify that the underlying write was attempted
        verify(mockOs, times(1)).write(4);
    }

    /**
     * Parameterized test for normal operation with different byte values
     * (covers the boundary case 255).
     */
    @ParameterizedTest
    @ValueSource(ints = { 65, 255 })
    void write_normalOperation_successfulWrite(int b) throws Exception {
        // healthy stream
        testInstance.presumedClean = true;
        testInstance.write(b);
        verify(mockOs, times(1)).write(b);
        assertTrue(testInstance.successfulWriteCalled, "postSuccessfulWrite() should be called for successful write of byte " + b);
        assertFalse(testInstance.recoveryAttempted);
        assertFalse(testInstance.ioFailureCalled);
    }
}