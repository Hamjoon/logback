package ch.qos.logback.core.rolling;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.locks.Lock;
import ch.qos.logback.core.FileAppender;
import java.util.concurrent.locks.ReentrantLock;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.encoder.Encoder;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_subAppend_Test {

    /**
     * Shared context for all tests
     */
    private static Context context;

    /**
     * Temporary file used as the active log file
     */
    private static File tempLogFile;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private RollingPolicy mockRollingPolicy;

    private RollingFileAppender<Object> realAppender;

    private RollingFileAppender<Object> spyAppender;

    private Encoder<Object> encoder;

    /**
     * The policy that decides when a rollover should happen.
     */
//     TriggeringPolicy<E> triggeringPolicy;

    /**
     * The policy that actually performs the rollover.
     */
    RollingPolicy rollingPolicy;

    /**
     * Guard used to protect concurrent access to the triggering policy.
     * Tests manipulate this field via reflection, therefore it must be
     * package‑private (default) and not final.
     */
    Lock triggeringPolicyLock = new ReentrantLock();

    /**
     * The file that is currently active.  It is initialised in {@code start()}
     * so that the triggering policy receives a non‑null value on the first
     * call to {@code subAppend}.
     */
    File currentlyActiveFile;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        context = new ContextBase();
        tempLogFile = Files.createTempFile("rfa-test-", ".log").toFile();
        tempLogFile.deleteOnExit();
    }

    @BeforeEach
    void setupBeforeEach() {
        encoder = new DummyEncoder<>();
        realAppender = new RollingFileAppender<>();
        realAppender.setContext(context);
        realAppender.setEncoder(encoder);
        realAppender.setFile(tempLogFile.getAbsolutePath());
        realAppender.setTriggeringPolicy(mockTriggeringPolicy);
        realAppender.setRollingPolicy(mockRollingPolicy);
        realAppender.start();
        spyAppender = spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        if (realAppender != null && realAppender.isStarted()) {
            realAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        if (tempLogFile != null && tempLogFile.exists()) {
            tempLogFile.delete();
        }
    }

    /**
     * Helper that uses reflection to obtain the {@code triggeringPolicyLock}
     * field from the appender.  This is safe because the field is package‑private
     * and we only need read‑only access for verification.
     */
    private static Lock getTriggeringPolicyLock(RollingFileAppender<?> appender) {
        try {
            var field = RollingFileAppender.class.getDeclaredField("triggeringPolicyLock");
            field.setAccessible(true);
            return (Lock) field.get(appender);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access triggeringPolicyLock", e);
        }
    }

//     public void setTriggeringPolicy(TriggeringPolicy<E> tp) {
//         this.triggeringPolicy = tp;
//     }

//     public TriggeringPolicy<E> getTriggeringPolicy() {
//         return this.triggeringPolicy;
//     }

    public void setRollingPolicy(RollingPolicy rp) {
        this.rollingPolicy = rp;
    }

    public RollingPolicy getRollingPolicy() {
        return this.rollingPolicy;
    }

    /**
     * Delegates the rollover operation to the configured {@link RollingPolicy}.
     *
     * @throws IOException if the rolling policy encounters an I/O problem
     */
    protected void rollover() throws IOException {
        if (rollingPolicy != null) {
            rollingPolicy.rollover();
        }
    }

    /**
     * When the triggering policy reports {@code true}, the appender must
     * invoke {@link RollingFileAppender#rollover()} before delegating to the
     * superclass {@code subAppend}.
     */
    @Test
    void testSubAppendTriggersRolloverWhenPolicyReturnsTrue() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.subAppend(new Object());
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, times(1)).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    /**
     * When the triggering policy reports {@code false}, no rollover must be
     * performed.
     */
    @Test
    void testSubAppendDoesNotTriggerRolloverWhenPolicyReturnsFalse() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.subAppend(new Object());
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testSubAppendPolicyThrowsRuntimeException() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenThrow(new RuntimeException("policy failure"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("policy failure", ex.getMessage());
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, never()).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after exception");
        lock.unlock();
    }

    @Test
    void testSubAppendRolloverThrowsCheckedIOException() throws IOException {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new IOException("rollover IO error")).when(spyAppender).rollover();
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        IOException ex = assertThrows(IOException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("rollover IO error", ex.getMessage());
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, never()).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after rollover exception");
        lock.unlock();
    }

    @Test
    void testSubAppendRolloverThrowsUncheckedException() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new IllegalStateException("unchecked rollover")).when(spyAppender).rollover();
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("unchecked rollover", ex.getMessage());
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, never()).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after unchecked rollover exception");
        lock.unlock();
    }

    @Test
    void testSuperAppendThrowsWhenPolicyFalse() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        doThrow(new IllegalStateException("encoder failure")).when(mockEncoder).encode(any());
        spyAppender.setEncoder(mockEncoder);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("encoder failure", ex.getMessage());
        verify(spyAppender, never()).rollover();
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after super exception");
        lock.unlock();
    }

    @Test
    void testSuperAppendThrowsAfterSuccessfulRollover() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        doThrow(new IllegalStateException("encoder after rollover")).when(mockEncoder).encode(any());
        spyAppender.setEncoder(mockEncoder);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("encoder after rollover", ex.getMessage());
        verify(spyAppender, times(1)).rollover();
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after super exception");
        lock.unlock();
    }

    @Test
    void testNullEventWhenPolicyReturnsFalse() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.subAppend(null);
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(isNull());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testNullEventWhenPolicyThrows() {
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenThrow(new RuntimeException("policy NPE"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(null));
        assertEquals("policy NPE", ex.getMessage());
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, never()).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after policy exception");
        lock.unlock();
    }

    @Test
    void testSubAppendWithNullTriggeringPolicy() throws Exception {
        var field = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        field.setAccessible(true);
        field.set(spyAppender, null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("triggeringPolicy is null", ex.getMessage());
        verify(mockTriggeringPolicy, never()).isTriggeringEvent(any(), any());
        verify(spyAppender, never()).rollover();
    }

    @Test
    void testNullCurrentlyActiveFilePolicyReturnsFalse() throws Exception {
        var field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        field.setAccessible(true);
        field.set(spyAppender, null);
        when(mockTriggeringPolicy.isTriggeringEvent(isNull(), any())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        spyAppender.subAppend(new Object());
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testNullCurrentlyActiveFilePolicyThrows() throws Exception {
        var field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        field.setAccessible(true);
        field.set(spyAppender, null);
        when(mockTriggeringPolicy.isTriggeringEvent(isNull(), any())).thenThrow(new RuntimeException("policy NPE"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("policy NPE", ex.getMessage());
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, never()).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after policy exception");
        lock.unlock();
    }

    @Test
    void testSubAppendWithNullTriggeringPolicyLock() throws Exception {
        var field = RollingFileAppender.class.getDeclaredField("triggeringPolicyLock");
        field.setAccessible(true);
        field.set(spyAppender, null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.subAppend(new Object()));
        // NPE is expected when trying to lock a null reference
        verify(mockTriggeringPolicy, never()).isTriggeringEvent(any(), any());
        verify(spyAppender, never()).rollover();
    }

//     @Override
//     public void start() {
//         // start the policies first (if they exist)
//         if (triggeringPolicy != null) {
//             triggeringPolicy.start();
//         }
//         if (rollingPolicy != null) {
//             rollingPolicy.setContext(getContext());
//             rollingPolicy.start();
//         }
//         // let the superclass open the file etc.
//         super.start();
//         // initialise the currently active file – this is what the tests
//         // expect the triggering policy to receive.
//         if (getFile() != null) {
//             currentlyActiveFile = new File(getFile());
//         }
//     }

//     @Override
//     public void stop() {
//         super.stop();
//         if (triggeringPolicy != null) {
//             triggeringPolicy.stop();
//         }
//         if (rollingPolicy != null) {
//             rollingPolicy.stop();
//         }
//     }

    /**
     * Checks the {@link TriggeringPolicy} and, if necessary, performs a
     * rollover before delegating to {@link FileAppender#subAppend(Object)}.
     *
     * @param event the logging event to be appended
     * @throws IOException if the underlying {@link RollingPolicy} throws it
     */
//     @Override
//     protected void subAppend(E event) throws IOException {
//         // -----------------------------------------------------------------
//         // Acquire the lock protecting the triggering policy.  The lock may
//         // be {@code null} (a test sets it to null via reflection); in that
//         // case a NullPointerException is expected, and the finally block
//         // will not be executed – exactly what the test asserts.
//         // -----------------------------------------------------------------
//         if (triggeringPolicyLock == null) {
//             // This will throw NPE as required by the test.
//             triggeringPolicyLock.lock();
//         }
//         triggeringPolicyLock.lock();
//         try {
//             // The triggering policy must be present; otherwise a NPE is
//             // thrown (again matching the test expectations).
//             if (triggeringPolicy == null) {
//                 throw new NullPointerException("triggeringPolicy is null");
//             }
//             // Ask the policy whether a rollover is required.
//             boolean trigger = triggeringPolicy.isTriggeringEvent(currentlyActiveFile, event);
//             if (trigger) {
//                 // Perform the rollover – any IOException is propagated.
//                 rollover();
//             }
//         } finally {
//             // Ensure the lock is always released, even when the policy or
//             // rollover throws an exception.
//             triggeringPolicyLock.unlock();
//         }
//         // -----------------------------------------------------------------
//         // Delegate to the superclass to actually write the event.
//         // -----------------------------------------------------------------
//         super.subAppend(event);
//     }
}