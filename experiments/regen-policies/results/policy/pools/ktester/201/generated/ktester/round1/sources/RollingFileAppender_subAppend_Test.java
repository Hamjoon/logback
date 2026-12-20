package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_subAppend_Test {

    private RollingFileAppender<Object> appender;

    private RollingFileAppender<Object> spyAppender;

    private TriggeringPolicy<Object> mockTriggeringPolicy;

    private RollingPolicy mockRollingPolicy;

    private Path tempFilePath;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // ----- create a temporary file so that the underlying FileAppender can open a stream -----
        tempFilePath = Files.createTempFile("rfa-test-", ".log");
        File tempFile = tempFilePath.toFile();
        tempFile.deleteOnExit();
        // ----- instantiate the appender and its collaborators -----
        appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());
        // a very simple encoder – it just returns the bytes of the string representation
        Encoder<Object> encoder = new DummyEncoder<>();
        appender.setEncoder(encoder);
        appender.setFile(tempFile.getAbsolutePath());
        // ----- mock the policies -----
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
        // stop the appender and delete the temporary file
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
        // GIVEN
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // WHEN
        spyAppender.doAppend("some event");
        // THEN
        verify(spyAppender, times(1)).rollover();
    }

    @Test
    @DisplayName("subAppend should NOT invoke rollover when triggering policy returns false")
    void subAppendDoesNotInvokeRolloverWhenNotTriggered() {
        // GIVEN
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        // WHEN
        spyAppender.doAppend("another event");
        // THEN
        verify(spyAppender, never()).rollover();
    }

    @Test
    @DisplayName("subAppend propagates exception from TriggeringPolicy and releases lock")
    void subAppendPropagatesExceptionFromTriggeringPolicy() {
        // GIVEN: policy throws
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenThrow(new RuntimeException("policy failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-exception"));
        assertEquals("policy failure", ex.getMessage());
        // verify that rollover and super.append were NOT called
        verify(spyAppender, never()).rollover();
        // super.subAppend is exercised via the real appender – we can verify that
        // the file still contains only what was written before (none).  Simpler:
        // just ensure no further interaction with the mock policy.
        verifyNoMoreInteractions(mockTriggeringPolicy);
        // lock must be free – a second call should succeed without deadlock
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend propagates exception thrown by rollover() (RuntimeException)")
    void subAppendPropagatesExceptionFromRollover_RuntimeException() {
        // GIVEN
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new RuntimeException("rollover failure")).when(spyAppender).rollover();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-rollover-exception"));
        assertEquals("rollover failure", ex.getMessage());
        // super.subAppend must NOT be invoked – we verify that the file stayed unchanged
        // (no new bytes written).  An easy way is to check that the file length is still zero.
        assertEquals(0L, tempFilePath.toFile().length());
        // lock must be released – a second call should work
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-failure"));
    }

    @Test
    @DisplayName("subAppend propagates NullPointerException thrown by rollover()")
    void subAppendPropagatesExceptionFromRollover_NullPointerException() {
        // GIVEN
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        doThrow(new NullPointerException("NPE in rollover")).when(spyAppender).rollover();
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.doAppend("test-event-true-rollover-npe"));
        assertEquals("NPE in rollover", ex.getMessage());
        // lock must be released – second call succeeds
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend propagates IOException thrown by rollover() (wrapped in RuntimeException)")
    void subAppendPropagatesExceptionFromRollover_IOException() {
        // GIVEN
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        IOException ioEx = new IOException("IO problem");
        // The real implementation would wrap checked exceptions; we simulate the wrap.
        doThrow(new RuntimeException(ioEx)).when(spyAppender).rollover();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-rollover-io"));
        assertSame(ioEx, ex.getCause());
        // lock must be released – second call succeeds
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-io-failure"));
    }

    @Test
    @DisplayName("subAppend propagates exception from super.subAppend when policy returns false")
    void subAppendPropagatesExceptionFromSuperWhenNotTriggered() {
        // GIVEN: policy says no rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        // Encoder that throws
        Encoder<Object> throwingEncoder = mock(Encoder.class);
        doThrow(new RuntimeException("encoder failure")).when(throwingEncoder).encode(any());
        spyAppender.setEncoder(throwingEncoder);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-false-super-exception"));
        assertEquals("encoder failure", ex.getMessage());
        // rollover must NOT be invoked
        verify(spyAppender, never()).rollover();
        // lock must be released – second call with a safe encoder works
        Encoder<Object> safeEncoder = new DummyEncoder<>();
        spyAppender.setEncoder(safeEncoder);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend invokes rollover then propagates exception from super.subAppend")
    void subAppendRolloverThenExceptionFromSuper() {
        // GIVEN: policy triggers rollover
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // Encoder that throws
        Encoder<Object> throwingEncoder = mock(Encoder.class);
        doThrow(new RuntimeException("encoder after rollover")).when(throwingEncoder).encode(any());
        spyAppender.setEncoder(throwingEncoder);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyAppender.doAppend("test-event-true-super-exception"));
        assertEquals("encoder after rollover", ex.getMessage());
        // rollover must have been called exactly once
        verify(spyAppender, times(1)).rollover();
        // lock must be released – second call succeeds
        Encoder<Object> safeEncoder = new DummyEncoder<>();
        spyAppender.setEncoder(safeEncoder);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("after-failure"));
    }

    @Test
    @DisplayName("subAppend with null event does not trigger rollover and forwards null")
    void subAppendWithNullEvent() {
        // GIVEN: policy returns false for null event
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), isNull())).thenReturn(false);
        // Encoder that can handle null (return empty byte array)
        Encoder<Object> nullFriendlyEncoder = mock(Encoder.class);
        when(nullFriendlyEncoder.encode(isNull())).thenReturn(new byte[0]);
        spyAppender.setEncoder(nullFriendlyEncoder);
        // WHEN
        assertDoesNotThrow(() -> spyAppender.doAppend(null));
        // THEN
        verify(spyAppender, never()).rollover();
        verify(nullFriendlyEncoder, times(1)).encode(isNull());
    }

    @Test
    @DisplayName("subAppend throws NPE when triggeringPolicy is null and releases lock")
    void subAppendWithNullTriggeringPolicy() {
        // GIVEN: remove the triggering policy
        spyAppender.setTriggeringPolicy(null);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> spyAppender.doAppend("any-event"));
        // message may be null – we only assert the type
        // lock must be released – second call with a proper policy works
        spyAppender.setTriggeringPolicy(mockTriggeringPolicy);
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(false);
        assertDoesNotThrow(() -> spyAppender.doAppend("second-call"));
    }

    @Test
    @DisplayName("subAppend before start throws IllegalStateException and releases lock")
    void subAppendBeforeStartThrowsIllegalStateException() {
        // GIVEN: a fresh appender that is NOT started
        RollingFileAppender<Object> notStarted = new RollingFileAppender<>();
        notStarted.setContext(new ContextBase());
        notStarted.setEncoder(new DummyEncoder<>());
        notStarted.setFile(tempFilePath.toFile().getAbsolutePath());
        notStarted.setTriggeringPolicy(mockTriggeringPolicy);
        notStarted.setRollingPolicy(mockRollingPolicy);
        // Do NOT call start()
        RollingFileAppender<Object> spyNotStarted = spy(notStarted);
        spyNotStarted.setTriggeringPolicy(mockTriggeringPolicy);
        spyNotStarted.setRollingPolicy(mockRollingPolicy);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyNotStarted.doAppend("any-event"));
        // The exact message is implementation‑specific; we only care about the type.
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
