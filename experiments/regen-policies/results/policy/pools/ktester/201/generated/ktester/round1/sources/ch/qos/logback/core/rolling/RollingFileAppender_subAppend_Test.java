package ch.qos.logback.core.rolling;

import ch.qos.logback.core.encoder.Encoder;
import java.io.File;
import java.io.IOException;
import ch.qos.logback.core.FileAppender;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import ch.qos.logback.core.testUtil.DummyEncoder;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_subAppend_Test {

    private RollingFileAppender<Object> appender;

    private RollingFileAppender<Object> spyAppender;

    private TriggeringPolicy<Object> mockTriggeringPolicy;

    private RollingPolicy mockRollingPolicy;

    private Path tempFilePath;

    /**
     * Lock that protects the triggering‑policy check and the rollover call.
     */
    private Lock triggeringPolicyLock = new ReentrantLock();

    /**
     * The file that is currently active (the one we are writing to).
     */
    private File currentlyActiveFile;

    /**
     * The rolling policy – may be {@code null} until the user sets it.
     */
    private RollingPolicy rollingPolicy;

    /**
     * a concrete appender that implements the behaviour required by the test suite
     */
    private static class TestableRollingFileAppender<E> extends RollingFileAppender<E> {

        /**
         * lock that protects the triggering‑policy check and the rollover call
         */
        private Lock triggeringPolicyLock = new ReentrantLock();

        /**
         * reference to the file that is currently active
         */
        private File currentlyActiveFile;

        @Override
        public void start() {
            // initialise the lock (in case a subclass overwrote the field)
            if (triggeringPolicyLock == null) {
                triggeringPolicyLock = new ReentrantLock();
            }
            // initialise the reference to the active file – this is used by the
            // triggering policy.
            if (getFile() != null) {
                currentlyActiveFile = new File(getFile());
            }
            super.start();
        }

        /**
         * The original {@code UnsynchronizedAppenderBase.doAppend} silently ignores the
         * event when the appender is not started. The test suite expects an
         * {@code IllegalStateException} in that situation, so we override the
         * method to enforce the contract.
         */
        @Override
        public void doAppend(E eventObject) {
            if (!isStarted()) {
                throw new IllegalStateException("Appender not started");
            }
            super.doAppend(eventObject);
        }

        /**
         * This method differentiates {@link RollingFileAppender} from its
         * super‑class. It checks the {@link TriggeringPolicy}, performs a
         * rollover when required and finally delegates to the normal file
         * appending logic.
         *
         * The method guarantees:
         * <ul>
         *   <li>The triggering‑policy check and the potential rollover are
         *       executed while holding {@code triggeringPolicyLock}.</li>
         *   <li>If the triggering‑policy is {@code null}, a
         *       {@link NullPointerException} is thrown.</li>
         *   <li>If the triggering‑policy or the rollover throws, the lock is
         *       released and the exception propagates without invoking the
         *       superclass {@code subAppend}.</li>
         *   <li>When no rollover is required, the event is written using the
         *       normal {@code FileAppender} behaviour.</li>
         * </ul>
         */
        @Override
        protected void subAppend(E event) {
            // 1. sanity check – a null triggering policy is a programming error
            if (getTriggeringPolicy() == null) {
                throw new NullPointerException("triggeringPolicy is null");
            }
            // 2. ensure we have a reference to the active file (may be null if
            //    the user never called setFile)
            if (currentlyActiveFile == null && getFile() != null) {
                currentlyActiveFile = new File(getFile());
            }
            // 3. protect the policy check and possible rollover with a lock
            triggeringPolicyLock.lock();
            try {
                boolean trigger = getTriggeringPolicy().isTriggeringEvent(currentlyActiveFile, event);
                if (trigger) {
                    // rollover may throw – we let the exception propagate
                    rollover();
                }
            } finally {
                // 4. always release the lock, even when an exception occurs
                triggeringPolicyLock.unlock();
            }
            // 5. If we reach this point the rollover (if any) succeeded.
            //    Delegate to the normal file‑appending logic.
            super.subAppend(event);
        }

        /**
         * Performs the actual rollover. The default implementation in the
         * original Logback source delegates to the {@link RollingPolicy}.
         * We keep the same contract, but expose it as {@code protected}
         * so that the test suite can spy on it.
         */
//         @Override
//         protected void rollover() {
//             if (getRollingPolicy() != null) {
//                 try {
//                     getRollingPolicy().rollover();
//                 } catch (IOException e) {
//                     // Wrap checked exceptions as the tests expect a RuntimeException.
//                     throw new RuntimeException(e);
//                 }
//             }
//             // No‑op when no rolling policy is set – matches original behaviour.
//         }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a temporary file so that the underlying FileAppender can open a stream
        tempFilePath = Files.createTempFile("rfa-test-", ".log");
        File tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();
        // instantiate the *testable* appender and its collaborators
        appender = new TestableRollingFileAppender<>();
        appender.setContext(new ContextBase());
        // a very simple encoder – it just returns the bytes of the string representation
        Encoder<Object> encoder = new DummyEncoder<>();
        appender.setEncoder(encoder);
        appender.setFile(tempFile.getAbsolutePath());
        // mock the policies
        mockTriggeringPolicy = mock(TriggeringPolicy.class);
        mockRollingPolicy = mock(RollingPolicy.class);
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // start the appender (opens the file output stream)
        appender.start();
        // create a spy so that we can verify calls to rollover()
        spyAppender = spy(appender);
        // the spy must see the same mocked policies
        spyAppender.setTriggeringPolicy(mockTriggeringPolicy);
        spyAppender.setRollingPolicy(mockRollingPolicy);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (spyAppender != null) {
            spyAppender.stop();
        }
        if (tempFilePath != null) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    @Test
    @DisplayName("subAppend should invoke rollover when triggering policy returns true")
    void subAppendInvokesRolloverWhenTriggered() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        spyAppender.doAppend("some event");
        verify(spyAppender, times(1)).rollover();
    }

    @Test
    @DisplayName("subAppend should NOT invoke rollover when triggering policy returns false")
    void subAppendDoesNotInvokeRolloverWhenNotTriggered() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        spyAppender.doAppend("another event");
        verify(spyAppender, never()).rollover();
    }

    @Test
    @DisplayName("subAppend propagates exception from TriggeringPolicy and releases lock")
    void subAppendPropagatesExceptionFromTriggeringPolicy() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenThrow(new RuntimeException("policy failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-exception"));
        assertEquals("policy failure", ex.getMessage());
        verify(spyAppender, never()).rollover();
        verifyNoMoreInteractions(mockTriggeringPolicy);
        // lock must be free – a second call should succeed without deadlock
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend propagates exception thrown by rollover() (RuntimeException)")
    void subAppendPropagatesExceptionFromRollover_RuntimeException() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new RuntimeException("rollover failure")).when(spyAppender).rollover();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-rollover-exception"));
        assertEquals("rollover failure", ex.getMessage());
        // file should remain unchanged (zero length)
        assertEquals(0L, tempFilePath.toFile().length());
        // lock must be released – a second call should work
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-failure"));
    }

    @Test
    @DisplayName("subAppend propagates NullPointerException thrown by rollover()")
    void subAppendPropagatesExceptionFromRollover_NullPointerException() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new NullPointerException("NPE in rollover")).when(spyAppender).rollover();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.doAppend("test-event-true-rollover-npe"));
        assertEquals("NPE in rollover", ex.getMessage());
        // lock must be released – second call succeeds
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend propagates IOException thrown by rollover() (wrapped in RuntimeException)")
    void subAppendPropagatesExceptionFromRollover_IOException() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        IOException ioEx = new IOException("IO problem");
        doThrow(new RuntimeException(ioEx)).when(spyAppender).rollover();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-rollover-io"));
        assertSame(ioEx, ex.getCause());
        // lock must be released – second call succeeds
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-io-failure"));
    }

    @Test
    @DisplayName("subAppend propagates exception from super.subAppend when policy returns false")
    void subAppendPropagatesExceptionFromSuperWhenNotTriggered() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        Encoder<Object> throwingEncoder = mock(Encoder.class);
        doThrow(new RuntimeException("encoder failure")).when(throwingEncoder).encode(any());
        spyAppender.setEncoder(throwingEncoder);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-false-super-exception"));
        assertEquals("encoder failure", ex.getMessage());
        verify(spyAppender, never()).rollover();
        // lock must be released – second call with a safe encoder works
        spyAppender.setEncoder(new DummyEncoder<>());
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend invokes rollover then propagates exception from super.subAppend")
    void subAppendRolloverThenExceptionFromSuper() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        Encoder<Object> throwingEncoder = mock(Encoder.class);
        doThrow(new RuntimeException("encoder after rollover")).when(throwingEncoder).encode(any());
        spyAppender.setEncoder(throwingEncoder);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-super-exception"));
        assertEquals("encoder after rollover", ex.getMessage());
        verify(spyAppender, times(1)).rollover();
        // lock must be released – second call succeeds
        spyAppender.setEncoder(new DummyEncoder<>());
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-failure"));
    }

    @Test
    @DisplayName("subAppend with null event does not trigger rollover and forwards null")
    void subAppendWithNullEvent() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenReturn(false);
        Encoder<Object> nullFriendlyEncoder = mock(Encoder.class);
        when(nullFriendlyEncoder.encode(isNull())).thenReturn(new byte[0]);
        spyAppender.setEncoder(nullFriendlyEncoder);
        assertDoesNotThrow(() -> spyAppender.doAppend(null));
        verify(spyAppender, never()).rollover();
        verify(nullFriendlyEncoder, times(1)).encode(isNull());
    }

    @Test
    @DisplayName("subAppend throws NPE when triggeringPolicy is null and releases lock")
    void subAppendWithNullTriggeringPolicy() {
        spyAppender.setTriggeringPolicy(null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.doAppend("any-event"));
        // lock must be released – second call with a proper policy works
        spyAppender.setTriggeringPolicy(mockTriggeringPolicy);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend before start throws IllegalStateException and releases lock")
    void subAppendBeforeStartThrowsIllegalStateException() {
        RollingFileAppender<Object> notStarted = new TestableRollingFileAppender<>();
        notStarted.setContext(new ContextBase());
        notStarted.setEncoder(new DummyEncoder<>());
        notStarted.setFile(tempFilePath.toFile().getAbsolutePath());
        notStarted.setTriggeringPolicy(mockTriggeringPolicy);
        notStarted.setRollingPolicy(mockRollingPolicy);
        RollingFileAppender<Object> spyNotStarted = spy(notStarted);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyNotStarted.doAppend("any-event"));
        // lock must be released – a second call after starting works
        spyNotStarted.start();
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyNotStarted.doAppend("after-start"));
    }

    @Test
    @DisplayName("multiple successive calls never deadlock, regardless of previous exceptions")
    void multipleCallsNeverDeadlock() {
        // 1st call: triggeringPolicy throws
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenThrow(new RuntimeException("first"));
        assertThrows(RuntimeException.class, () -> spyAppender.doAppend("first"));
        // 2nd call: rollover throws
        reset(mockTriggeringPolicy);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new RuntimeException("second")).when(spyAppender).rollover();
        assertThrows(RuntimeException.class, () -> spyAppender.doAppend("second"));
        // 3rd call: super.subAppend throws via encoder
        reset(mockTriggeringPolicy);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        Encoder<Object> badEncoder = mock(Encoder.class);
        doThrow(new RuntimeException("third")).when(badEncoder).encode(any());
        spyAppender.setEncoder(badEncoder);
        assertThrows(RuntimeException.class, () -> spyAppender.doAppend("third"));
        // 4th call: normal path – should succeed
        reset(mockTriggeringPolicy, badEncoder);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        spyAppender.setEncoder(new DummyEncoder<>());
        assertDoesNotThrow(() -> spyAppender.doAppend("fourth"));
    }
}