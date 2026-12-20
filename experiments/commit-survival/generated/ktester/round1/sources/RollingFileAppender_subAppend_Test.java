package ch.qos.logback.core.rolling;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.locks.Lock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;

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

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        context = new ContextBase();
        // create a temporary file that will act as the active log file
        tempLogFile = Files.createTempFile("rfa-test-", ".log").toFile();
        // delete on JVM exit – the test also deletes it explicitly
        tempLogFile.deleteOnExit();
    }

    @BeforeEach
    void setupBeforeEach() {
        // a dummy encoder that simply returns the object's toString()
        // will be replaced by a mock in some tests
        encoder = new DummyEncoder<>();
        realAppender = new RollingFileAppender<>();
        realAppender.setContext(context);
        realAppender.setEncoder(encoder);
        realAppender.setFile(tempLogFile.getAbsolutePath());
        // inject mocked policies
        realAppender.setTriggeringPolicy(mockTriggeringPolicy);
        realAppender.setRollingPolicy(mockRollingPolicy);
        // start the appender so that the underlying FileAppender opens the file
        realAppender.start();
        // spy on the real appender to verify rollover() calls
        spyAppender = spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the appender and clean any state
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

    /**
     * When the triggering policy reports {@code true}, the appender must
     * invoke {@link RollingFileAppender#rollover()} before delegating to the
     * superclass {@code subAppend}.
     */
    @Test
    void testSubAppendTriggersRolloverWhenPolicyReturnsTrue() {
        // arrange
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // use a mock encoder to verify the delegation to super.subAppend
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act
        spyAppender.subAppend(new Object());
        // assert
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, times(1)).encode(any());
        // the lock must be released after the call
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
        // arrange
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act
        spyAppender.subAppend(new Object());
        // assert
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(any());
        // the lock must be released after the call
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testSubAppendPolicyThrowsRuntimeException() {
        // arrange
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenThrow(new RuntimeException("policy failure"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("policy failure", ex.getMessage());
        // verify that no rollover and no super call happened
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, never()).encode(any());
        // lock must be released despite the exception
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after exception");
        lock.unlock();
    }

    @Test
    void testSubAppendRolloverThrowsCheckedIOException() throws IOException {
        // arrange: policy triggers rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // make rollover throw a checked IOException
        doThrow(new IOException("rollover IO error")).when(spyAppender).rollover();
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act & assert
        IOException ex = assertThrows(IOException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("rollover IO error", ex.getMessage());
        // verify that rollover was attempted and super.subAppend never ran
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, never()).encode(any());
        // lock must be released
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after rollover exception");
        lock.unlock();
    }

    @Test
    void testSubAppendRolloverThrowsUncheckedException() {
        // arrange: policy triggers rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // make rollover throw an unchecked exception
        doThrow(new IllegalStateException("unchecked rollover")).when(spyAppender).rollover();
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("unchecked rollover", ex.getMessage());
        // verify that rollover was called, super.subAppend never ran
        verify(spyAppender, times(1)).rollover();
        verify(mockEncoder, never()).encode(any());
        // lock must be released
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after unchecked rollover exception");
        lock.unlock();
    }

    @Test
    void testSuperAppendThrowsWhenPolicyFalse() {
        // arrange: policy says no rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        // encoder throws IllegalStateException -> super.subAppend will propagate it
        Encoder<Object> mockEncoder = mock(Encoder.class);
        doThrow(new IllegalStateException("encoder failure")).when(mockEncoder).encode(any());
        spyAppender.setEncoder(mockEncoder);
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("encoder failure", ex.getMessage());
        // verify no rollover
        verify(spyAppender, never()).rollover();
        // lock must be released
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after super exception");
        lock.unlock();
    }

    @Test
    void testSuperAppendThrowsAfterSuccessfulRollover() {
        // arrange: policy triggers rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // encoder throws after rollover
        Encoder<Object> mockEncoder = mock(Encoder.class);
        doThrow(new IllegalStateException("encoder after rollover")).when(mockEncoder).encode(any());
        spyAppender.setEncoder(mockEncoder);
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.subAppend(new Object()));
        assertEquals("encoder after rollover", ex.getMessage());
        // verify rollover happened before the exception
        verify(spyAppender, times(1)).rollover();
        // lock must be released
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after super exception");
        lock.unlock();
    }

    @Test
    void testNullEventWhenPolicyReturnsFalse() {
        // arrange
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act
        spyAppender.subAppend(null);
        // assert
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(isNull());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testNullEventWhenPolicyThrows() {
        // arrange
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenThrow(new RuntimeException("policy NPE"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act & assert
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
        // arrange: set triggeringPolicy field to null via reflection
        var field = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        field.setAccessible(true);
        field.set(spyAppender, null);
        // act & assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.subAppend(new Object()));
        // message is not guaranteed, we only assert that NPE occurs
        // lock must be released even though lock acquisition failed
        // (the lock is acquired before the NPE, so finally block runs)
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released after NPE");
        lock.unlock();
    }

    @Test
    void testNullCurrentlyActiveFilePolicyReturnsFalse() throws Exception {
        // arrange: set currentlyActiveFile to null
        var field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        field.setAccessible(true);
        field.set(spyAppender, null);
        when(mockTriggeringPolicy.isTriggeringEvent(isNull(), any())).thenReturn(false);
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act
        spyAppender.subAppend(new Object());
        // assert
        verify(spyAppender, never()).rollover();
        verify(mockEncoder, times(1)).encode(any());
        Lock lock = getTriggeringPolicyLock(spyAppender);
        assertTrue(lock.tryLock(), "triggeringPolicyLock should be released");
        lock.unlock();
    }

    @Test
    void testNullCurrentlyActiveFilePolicyThrows() throws Exception {
        // arrange: set currentlyActiveFile to null
        var field = RollingFileAppender.class.getDeclaredField("currentlyActiveFile");
        field.setAccessible(true);
        field.set(spyAppender, null);
        when(mockTriggeringPolicy.isTriggeringEvent(isNull(), any())).thenThrow(new RuntimeException("policy NPE"));
        Encoder<Object> mockEncoder = mock(Encoder.class);
        spyAppender.setEncoder(mockEncoder);
        // act & assert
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
        // arrange: set triggeringPolicyLock to null via reflection
        var field = RollingFileAppender.class.getDeclaredField("triggeringPolicyLock");
        field.setAccessible(true);
        field.set(spyAppender, null);
        // act & assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.subAppend(new Object()));
        // The NPE occurs when trying to invoke lock() on a null reference.
        // Since the lock was never acquired, we cannot check its state.
        // Ensure that no interactions with policy or rollover happened.
        verify(mockTriggeringPolicy, never()).isTriggeringEvent(any(), any());
        verify(spyAppender, never()).rollover();
    }
}
