package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addInfo_2_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    /**
     * Custom unchecked exception used for the second propagation test.
     */
    static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test so that status lists do not interfere
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid memory leaks in case the test framework re‑uses the instance
        context = null;
        recorder = null;
    }

    /**
     * Provides the normal and edge‑case arguments for delegation verification.
     */
    private static Stream<Arguments> delegationArguments() {
        return Stream.of(// regular non‑null message & throwable
        Arguments.of("Normal operation message", new IllegalArgumentException("illegal argument")), // null message, non‑null throwable
        Arguments.of(null, new NullPointerException("null pointer")), // non‑null message, null throwable
        Arguments.of("Message with no exception", null), // both null
        Arguments.of(null, null), // message with special characters
        Arguments.of("Message with special chars \n \t \u2603", new RuntimeException("runtime error")), // empty string message
        Arguments.of("", new IllegalArgumentException("illegal argument")), // very long message (5 000 chars)
        Arguments.of("a".repeat(5000), new RuntimeException("runtime error")), // message containing a NUL character
        Arguments.of("\0", new NullPointerException("null pointer")), // throwable with a cause chain
        Arguments.of("Message with cause chain", new IllegalStateException("state", new NullPointerException("cause"))), // an Error subclass as throwable
        Arguments.of("Error subclass message", new AssertionError("assertion failed")), // both empty / null
        Arguments.of("", null));
    }

    /**
     * Helper that injects a mock {@link ContextAwareImpl} whose {@code addInfo}
     * method throws the supplied unchecked exception.
     */
//     private void injectThrowingDelegate(RuntimeException toThrow) throws Exception {
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         doThrow(toThrow).when(mockDelegate).addInfo(anyString(), any());
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, mockDelegate);
//     }

    @Test
    void addInfo_withThrowable_addsInfoStatus() {
        // given
        String msg = "test info message";
        RuntimeException ex = new RuntimeException("boom");
        // when
        recorder.addInfo(msg, ex);
        // then
        StatusManager sm = context.getStatusManager();
        assertEquals(1, sm.getCopyOfStatusList().size(), "Exactly one status should be recorded");
        Status status = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.INFO, status.getLevel(), "Status level must be INFO");
        assertEquals(msg, status.getMessage(), "Message must match the one passed to addInfo");
        assertSame(ex, status.getThrowable(), "Throwable must be the same instance passed to addInfo");
    }

    @Test
    void addInfo_withNullThrowable_addsInfoStatus() {
        // given
        String msg = "info without exception";
        // when
        recorder.addInfo(msg, null);
        // then
        StatusManager sm = context.getStatusManager();
        assertEquals(1, sm.getCopyOfStatusList().size(), "Exactly one status should be recorded");
        Status status = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.INFO, status.getLevel(), "Status level must be INFO");
        assertEquals(msg, status.getMessage(), "Message must match the one passed to addInfo");
        assertNull(status.getThrowable(), "Throwable should be null when none is supplied");
    }

//     @ParameterizedTest(name = "[{index}] msg=''{0}'' ex=''{1}''")
//     @MethodSource("delegationArguments")
//     void addInfo_delegatesToContextAwareImpl(String msg, Throwable ex) throws Exception {
//         // -----------------------------------------------------------------
//         // Arrange – replace the real ContextAwareImpl with a Mockito mock
//         // -----------------------------------------------------------------
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         // inject the mock via reflection (field is package‑private, not final)
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, mockDelegate);
//         // -----------------------------------------------------------------
//         // Act
//         // -----------------------------------------------------------------
//         recorder.addInfo(msg, ex);
//         // -----------------------------------------------------------------
//         // Assert – verify a single delegation with the exact arguments
//         // -----------------------------------------------------------------
//         verify(mockDelegate, times(1)).addInfo(msg, ex);
//         verifyNoMoreInteractions(mockDelegate);
//     }

    @Test
    void addInfo_whenDelegateIsNull_throwsNullPointerException() throws Exception {
        // Arrange – set the internal delegate to null via reflection
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> recorder.addInfo("trigger NPE", new RuntimeException("dummy")), "Calling addInfo with a null internal delegate should throw NPE");
    }

    @Test
    void addInfo_delegateThrowsIllegalArgumentException_propagates() throws Exception {
        // Arrange – delegate throws IllegalArgumentException
        IllegalArgumentException iae = new IllegalArgumentException("delegate failure");
        injectThrowingDelegate(iae);
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> recorder.addInfo("delegate throws IllegalArgumentException", new IllegalStateException("cause")), "The IllegalArgumentException from the delegate must propagate unchanged");
        assertSame(iae, thrown, "The exact exception instance should be propagated");
    }

    @Test
    void addInfo_delegateThrowsCustomRuntimeException_propagates() throws Exception {
        // Arrange – delegate throws a user‑defined RuntimeException
        CustomRuntimeException cre = new CustomRuntimeException("custom failure");
        injectThrowingDelegate(cre);
        // Act & Assert
        CustomRuntimeException thrown = assertThrows(CustomRuntimeException.class, () -> recorder.addInfo("delegate throws custom RuntimeException", null), "CustomRuntimeException from the delegate must propagate unchanged");
        assertSame(cre, thrown, "The exact custom exception instance should be propagated");
    }
}