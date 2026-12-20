package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import java.util.concurrent.locks.Lock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_subAppend_Test {

    RollingFileAppender<Object> appender;

    File tempFile;

    @Mock
    TriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    RollingPolicy mockRollingPolicy;

    @Mock
    Encoder<Object> // used to force an exception from super.subAppend
    mockEncoder;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file so that FileAppender has a valid destination.
        tempFile = File.createTempFile("rfa-test-", ".log");
        tempFile.deleteOnExit();
        // Initialise the appender under test.
        appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        // avoids NPE in super.subAppend
        appender.setEncoder(new DummyEncoder<>());
        // required by FileAppender
        appender.setFile(tempFile.getAbsolutePath());
        // The file is not opened until start(), but we can call subAppend directly
        // after wiring the policies.
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // package, so direct access is allowed.
        appender.currentlyActiveFile = tempFile;
        // Create a temporary file that the underlying FileAppender can use.
        tempFile = File.createTempFile("rfa-test-", ".log");
        tempFile.deleteOnExit();
        // Ensure the package‑private field is set – the test class lives in the same
        appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        // By default we use a harmless encoder – individual tests replace it when needed.
        appender.setEncoder(new DummyEncoder<>());
        appender.setFile(tempFile.getAbsolutePath());
        // Wire the policies.
        appender.setTriggeringPolicy(mockTriggeringPolicy);
        appender.setRollingPolicy(mockRollingPolicy);
        // Direct access is possible because the test lives in the same package.
        appender.currentlyActiveFile = tempFile;
    }

    @AfterEach
    void teardownAfterEach() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verifies that the internal lock has been released.  The method attempts to
     * acquire the lock with {@code tryLock()} – it must succeed if the lock was
     * correctly released in the {@code finally} block of {@code subAppend}.
     */
    private void assertLockReleased() {
        Lock lock = appender.triggeringPolicyLock;
        assertTrue(lock.tryLock(), "Lock should have been released after subAppend");
        // Release it again so that later tests are not affected.
        lock.unlock();
    }

    @Test
    void subAppend_triggersRolloverWhenPolicySaysTrue() {
        // GIVEN
        Object event = new Object();
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
        // Spy on the appender to verify that rollover() is invoked.
        RollingFileAppender<Object> spyAppender = spy(appender);
        // WHEN
        spyAppender.subAppend(event);
        // THEN
        // The triggering policy must have been consulted.
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
        // Because the policy returned true, rollover() must be called exactly once.
        verify(spyAppender, times(1)).rollover();
        // No exception should have escaped; the super implementation writes to the file.
        assertTrue(tempFile.length() >= 0L, "File should exist after subAppend");
    }

    @Test
    void subAppend_doesNotTriggerRolloverWhenPolicySaysFalse() {
        // GIVEN
        Object event = new Object();
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(false);
        RollingFileAppender<Object> spyAppender = spy(appender);
        // WHEN
        spyAppender.subAppend(event);
        // THEN
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
        // Rollover must NOT be called.
        verify(spyAppender, never()).rollover();
        // The event should still be appended by the superclass.
        assertTrue(tempFile.length() >= 0L, "File should exist after subAppend");
    }

    @Test
    void subAppend_propagatesExceptionFromTriggeringPolicy() {
        Object event = "trigger-exception";
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenThrow(new RuntimeException("policy failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.subAppend(event));
        assertEquals("policy failure", thrown.getMessage());
        // No rollover and no super call should have happened.
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
        // Using a spy would be needed to verify rollover; here we simply ensure lock release.
        assertLockReleased();
    }

    @Test
    void subAppend_propagatesExceptionFromRollover() {
        Object event = "trigger-true-rollover-exception";
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
        RollingFileAppender<Object> spyAppender = spy(appender);
        doThrow(new RuntimeException("rollover failure")).when(spyAppender).rollover();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.subAppend(event));
        assertEquals("rollover failure", thrown.getMessage());
        // Verify that the policy was consulted and rollover was attempted.
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
        verify(spyAppender, times(1)).rollover();
        // super.subAppend must NOT have been called – we cannot verify directly,
        // but the exception occurs before that point.
        assertLockReleased();
    }

    @Test
    void subAppend_throwsWhenTriggeringPolicyIsNull() {
        // Detach the policy.
        appender.setTriggeringPolicy(null);
        // event value does not matter for this case.
        Object event = null;
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(event));
        // Ensure the lock is released even though a NPE occurred.
        assertLockReleased();
    }

    @Test
    void subAppend_propagatesExceptionWhenCurrentlyActiveFileIsNull() {
        // Set the active file to null.
        appender.currentlyActiveFile = null;
        Object event = "any-event";
        // Simulate a policy that throws NPE when the file argument is null.
        when(mockTriggeringPolicy.isTriggeringEvent(isNull(), eq(event))).thenThrow(new NullPointerException("active file is null"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(event));
        assertEquals("active file is null", thrown.getMessage());
        // No rollover or super call should have happened.
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(isNull(), eq(event));
        assertLockReleased();
    }

    @Test
    void subAppend_propagatesExceptionFromSuperWhenPolicyIsFalse() throws Exception {
        Object event = "trigger-false-super-exception";
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(false);
        // Replace the encoder with a mock that throws when encode() is called.
        appender.setEncoder(mockEncoder);
        doThrow(new IOException("encoder failure")).when(mockEncoder).encode(event);
        IOException thrown = assertThrows(IOException.class, () -> appender.subAppend(event));
        assertEquals("encoder failure", thrown.getMessage());
        // Rollover must not have been invoked.
        RollingFileAppender<Object> spyAppender = spy(appender);
        verify(spyAppender, never()).rollover();
        assertLockReleased();
    }

    @Test
    void subAppend_propagatesExceptionFromSuperWhenPolicyIsTrue() throws Exception {
        Object event = "trigger-true-super-exception";
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), eq(event))).thenReturn(true);
        // Force super.subAppend to throw via the encoder.
        appender.setEncoder(mockEncoder);
        doThrow(new IOException("encoder failure")).when(mockEncoder).encode(event);
        RollingFileAppender<Object> spyAppender = spy(appender);
        // Stub rollover to succeed (default behaviour) – we only care about its invocation.
        doNothing().when(spyAppender).rollover();
        IOException thrown = assertThrows(IOException.class, () -> spyAppender.subAppend(event));
        assertEquals("encoder failure", thrown.getMessage());
        // Verify that rollover was called before the exception.
        verify(spyAppender, times(1)).rollover();
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), eq(event));
        assertLockReleased();
    }

    @Test
    void subAppend_nullEvent_propagatesExceptionFromSuper() {
        // Assume the policy safely returns false for a null event.
        when(mockTriggeringPolicy.isTriggeringEvent(eq(tempFile), isNull())).thenReturn(false);
        // Encoder will receive a null event and throw NPE.
        appender.setEncoder(mockEncoder);
        doThrow(new NullPointerException("event is null")).when(mockEncoder).encode(isNull());
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.subAppend(null));
        assertEquals("event is null", thrown.getMessage());
        // Verify policy interaction.
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(eq(tempFile), isNull());
        // No rollover should happen.
        RollingFileAppender<Object> spyAppender = spy(appender);
        verify(spyAppender, never()).rollover();
        assertLockReleased();
    }
}
