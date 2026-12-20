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
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_write_2_Test {

    @Mock
    OutputStream mockOs;

    @Mock
    RecoveryCoordinator mockRecoveryCoordinator;

    @Mock
    Runnable mockAttemptRecoveryCallback;

    TestResilientOutputStreamBase testInstance;

    /**
     * Concrete test implementation of the abstract class
     */
    static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final Runnable attemptRecoveryCallback;

        TestResilientOutputStreamBase(Runnable attemptRecoveryCallback) {
            this.attemptRecoveryCallback = attemptRecoveryCallback;
        }

        @Override
        String getDescription() {
            return "test";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not used in these tests
            return mock(OutputStream.class);
        }

        /**
         * Expose the protected flag for the tests
         */
        void setPresumedClean(boolean clean) {
            this.presumedClean = clean;
        }

        /**
         * Allow the test to inject a mock {@link RecoveryCoordinator}
         */
        void setRecoveryCoordinator(RecoveryCoordinator rc) {
            try {
                Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                f.setAccessible(true);
                f.set(this, rc);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Override the package‑private method so we can verify it
         */
        @Override
        void attemptRecovery() {
            attemptRecoveryCallback.run();
        }

        /**
         * Expose {@code postIOFailure} for verification in a spy
         */
        @Override
        public void postIOFailure(IOException e) {
            super.postIOFailure(e);
        }

        /**
         * Helper to invoke the private {@code postSuccessfulWrite} via reflection – used only
         *  in tests that need to verify its execution indirectly.
         */
        void invokePostSuccessfulWriteViaReflection() {
            try {
                java.lang.reflect.Method m = ResilientOutputStreamBase.class.getDeclaredMethod("postSuccessfulWrite");
                m.setAccessible(true);
                m.invoke(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test
        testInstance = new TestResilientOutputStreamBase(mockAttemptRecoveryCallback);
        // inject the mocked OutputStream (protected field)
        testInstance.os = mockOs;
        // inject the mocked RecoveryCoordinator (private field)
        testInstance.setRecoveryCoordinator(mockRecoveryCoordinator);
        // default to a clean state
        testInstance.setPresumedClean(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mocks to avoid cross‑test interference
        reset(mockOs, mockRecoveryCoordinator, mockAttemptRecoveryCallback);
    }

    /**
     * Normal path – the stream is presumed clean and the write succeeds
     */
    @Test
    void write_whenPresumedClean_andWriteSucceeds_callsOsWrite() throws IOException {
        // given
        testInstance.setPresumedClean(true);
        // when
        testInstance.write(0x5A);
        // then
        verify(mockOs, times(1)).write(0x5A);
        verifyNoInteractions(mockAttemptRecoveryCallback);
    }

    /**
     * Error path – the stream is in error, recovery is not throttled, recovery should be attempted
     */
    @Test
    void write_whenPresumedInError_andNotTooSoon_attemptsRecovery() throws IOException {
        // given
        testInstance.setPresumedClean(false);
        // <-- defined locally
        boolean tooSoon = false;
        // <-- value to write
        int b = 0x55;
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(tooSoon);
        // when
        testInstance.write(b);
        // then
        if (!tooSoon) {
            verify(mockAttemptRecoveryCallback, times(1)).run();
            verifyNoMoreInteractions(mockOs);
        } else {
            // This branch is not exercised by this parameter set; kept for completeness
            verifyNoInteractions(mockAttemptRecoveryCallback);
            verifyNoMoreInteractions(mockOs);
        }
    }

    /**
     * Error path – the stream is in error but recovery is throttled, no recovery attempt
     */
    @Test
    void write_whenPresumedInError_andTooSoon_doesNotAttemptRecovery() throws IOException {
        // given
        testInstance.setPresumedClean(false);
        when(mockRecoveryCoordinator.isTooSoon()).thenReturn(true);
        // when
        testInstance.write(0x7F);
        // then
        verifyNoInteractions(mockAttemptRecoveryCallback);
        verifyNoMoreInteractions(mockOs);
    }

    /**
     * IOException path – the underlying write throws, postIOFailure should be invoked
     */
    @Test
    void write_whenOsThrowsIOException_callsPostIOFailure() throws IOException {
        // given
        testInstance.setPresumedClean(true);
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(mockOs).write(anyInt());
        // spy the instance so we can verify the protected call
        TestResilientOutputStreamBase spyInstance = spy(testInstance);
        // when
        spyInstance.write(0x33);
        // then
        verify(mockOs, times(1)).write(0x33);
        verify(spyInstance, times(1)).postIOFailure(ioException);
        verifyNoInteractions(mockAttemptRecoveryCallback);
    }

    /* --------------------------------------------------------------
     *  Normal path – presumed clean and write succeeds
     * -------------------------------------------------------------- */
    @Test
    void write_whenPresumedClean_andWriteSucceeds_callsOsWrite_andPostSuccessfulWrite() throws IOException {
        // given: stream is clean (default) and the underlying write will succeed
        // when
        testInstance.write(0x5A);
        // then
        verify(mockOs, times(1)).write(0x5A);
        verifyNoInteractions(mockAttemptRecoveryCallback);
        // postSuccessfulWrite() is private; we verify its effect indirectly by ensuring
        // no failure handling was triggered. A more direct verification would require
        // reflection or a test‑specific hook, which is avoided here to keep the test
        // simple and focused on observable behaviour.
    }

    /* --------------------------------------------------------------
     *  Null underlying OutputStream – NPE expected
     * -------------------------------------------------------------- */
    @Test
    void write_whenUnderlyingOsIsNull_throwsNullPointerException() {
        // given
        testInstance.setPresumedClean(true);
        // simulate missing underlying stream
        testInstance.os = null;
        // when / then
        assertThrows(NullPointerException.class, () -> testInstance.write(100));
    }
}
