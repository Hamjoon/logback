package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context for each test to avoid cross‑test pollution.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the context – good practice for logback tests.
        if (context != null) {
            context.stop();
        }
    }

    /**
     * Provides a stream of arguments for the delegation group.
     *
     * Each element is a two‑item array: { message, description }.
     * The description is only used for readability in the test name.
     */
    private static Stream<Arguments> delegationMessages() {
        String longMessage = "Very long message " + "a".repeat(5000);
        return Stream.of(Arguments.of("Simple error message", "normal non‑null message"), Arguments.of("", "empty string"), Arguments.of(null, "null argument"), Arguments.of("Error with special chars \n \t \u00A9", "message containing whitespace, newline, tab and Unicode"), Arguments.of(longMessage, "very long message"));
    }

    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(Arguments.of("any message", new NullPointerException(), NullPointerException.class), Arguments.of(null, new IllegalArgumentException(), IllegalArgumentException.class), Arguments.of("error", new RuntimeException("boom"), RuntimeException.class), Arguments.of("critical", new AssertionError("assertion failed"), AssertionError.class));
    }

    /**
     * Replaces the {@code contextAwareImpl} field of the given recorder with the supplied mock.
     *
     * @param recorder the instance under test
     * @param mockImpl the Mockito mock to inject
     */
    private static void injectMockContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl mockImpl) throws Exception {
        setContextAwareImpl(recorder, mockImpl);
    }

    /**
     * Uses reflection to set the private final {@code contextAwareImpl} field.
     *
     * @param recorder the target object
     * @param value    the value to assign (may be {@code null})
     */
    private static void setContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl value) throws Exception {
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        // Remove the 'final' modifier if present (required for JDK < 12; works for test purposes)
        java.lang.reflect.Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        field.set(recorder, value);
    }

    @Test
    void addErrorAddsErrorStatusToContext() {
        // GIVEN
        String errorMessage = "something went wrong";
        // WHEN
        recorder.addError(errorMessage);
        // THEN
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        // Find the first error‑level status
        Status errorStatus = statusList.stream().filter(s -> s.getLevel() == Status.ERROR).findFirst().orElse(null);
        assertNotNull(errorStatus, "An error status should have been recorded");
        assertEquals(errorMessage, errorStatus.getMessage(), "The recorded error message should match the one passed to addError");
    }

    @Test
    void addErrorWithNullMessageDoesNotThrow() {
        // GIVEN
        String nullMessage = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> recorder.addError(nullMessage));
        // Verify that a status entry is still created (Logback treats null as "null")
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "Status list should contain an entry even for null message");
        Status errorStatus = statusList.get(0);
        assertEquals(Status.ERROR, errorStatus.getLevel(), "The status level should be ERROR");
        assertEquals("null", errorStatus.getMessage(), "Logback's ContextAwareImpl converts a null message to the string \"null\"");
    }

//     @ParameterizedTest(name = "[{index}] Delegation – {1}")
//     @MethodSource("delegationMessages")
//     void addError_delegatesToContextAwareImpl(String msg, String _description) throws Exception {
//         // GIVEN – replace the real ContextAwareImpl with a Mockito mock
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectMockContextAwareImpl(recorder, mockImpl);
//         // WHEN
//         recorder.addError(msg);
//         // THEN – verify exactly one delegation with the original argument
//         verify(mockImpl, times(1)).addError(msg);
//         verifyNoMoreInteractions(mockImpl);
//     }

//     @ParameterizedTest(name = "[{index}] Exception propagation – expecting {2}.")
//     @MethodSource("exceptionScenarios")
//     void addError_propagatesExceptions(String msg, RuntimeException toThrow, Class<? extends Throwable> expected) throws Exception {
//         // GIVEN – mock that throws the supplied exception when addError is called
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         if (msg == null) {
//             // specific stubbing for a null argument
//             doThrow(toThrow).when(mockImpl).addError((String) isNull());
//         } else {
//             doThrow(toThrow).when(mockImpl).addError(eq(msg));
//         }
//         injectMockContextAwareImpl(recorder, mockImpl);
//         // WHEN / THEN – the same exception type must propagate unchanged
//         Throwable thrown = assertThrows(expected, () -> recorder.addError(msg));
//         assertSame(toThrow, thrown, "The thrown exception should be the exact instance from the mock");
//     }

    @Test
    void addError_whenContextAwareImplIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – force the internal field to null via reflection
        setContextAwareImpl(recorder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addError("any"));
    }
}