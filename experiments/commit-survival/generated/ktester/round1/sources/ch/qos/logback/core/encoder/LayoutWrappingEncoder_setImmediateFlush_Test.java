package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setImmediateFlush_Test {

    // The encoder under test – we use a spy so that we can verify the protected addWarn calls.
    private LayoutWrappingEncoder<String> encoderSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh encoder instance for each test; spying enables verification of protected warnings.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoderSpy = spy(encoder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any recorded interactions so that each test starts with a clean slate.
        clearInvocations(encoderSpy);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the basic functionality (single call)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> basicFlushProvider() {
        return Stream.of(Arguments.of(true, Boolean.TRUE), Arguments.of(false, Boolean.FALSE));
    }

    @Test
    void setImmediateFlush_shouldLogWarningsAndStoreValue() {
        // GIVEN
        // (encoderSpy is already prepared in @BeforeEach)
        // WHEN
        encoderSpy.setImmediateFlush(true);
        // THEN
        // Verify that the two expected warning messages were emitted.
        verify(encoderSpy).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoderSpy).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        // Verify that the immediateFlush flag was stored correctly.
        assertEquals(Boolean.TRUE, encoderSpy.immediateFlush, "The immediateFlush field should be set to Boolean.TRUE after calling setImmediateFlush(true)");
    }

    @Test
    void setImmediateFlush_multipleCalls_shouldUpdateValueEachTime() {
        // GIVEN
        // encoderSpy already created
        // WHEN - first call
        encoderSpy.setImmediateFlush(false);
        // THEN
        assertEquals(Boolean.FALSE, encoderSpy.immediateFlush, "After first call immediateFlush should be Boolean.FALSE");
        // WHEN - second call
        encoderSpy.setImmediateFlush(true);
        // THEN
        assertEquals(Boolean.TRUE, encoderSpy.immediateFlush, "After second call immediateFlush should be Boolean.TRUE");
        // Verify that warnings were logged for each invocation (total of 4 warnings).
        verify(encoderSpy, times(2)).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoderSpy, times(2)).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
    }

    @ParameterizedTest(name = "setImmediateFlush({0}) stores {1} and logs two warnings")
    @MethodSource("basicFlushProvider")
    void setImmediateFlush_basicFunctionality(boolean input, Boolean expectedField) {
        // WHEN
        encoderSpy.setImmediateFlush(input);
        // THEN – the internal field must reflect the supplied value.
        assertEquals(expectedField, encoderSpy.immediateFlush, "The immediateFlush field should be set to the supplied Boolean value.");
        // THEN – exactly two warning messages must have been emitted.
        verify(encoderSpy).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoderSpy).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        verify(encoderSpy, times(2)).addWarn(anyString());
    }

    /* -------------------------------------------------------------
     *  Test the default state (no invocation of setImmediateFlush)
     * ------------------------------------------------------------- */
    @Test
    void setImmediateFlush_defaultState_noWarningsAndNullField() {
        // GIVEN – a freshly created encoder (handled by @BeforeEach)
        // THEN – the immediateFlush field must be null.
        assertNull(encoderSpy.immediateFlush, "Before any call, immediateFlush should be null.");
        // THEN – no warning should have been logged.
        verify(encoderSpy, never()).addWarn(anyString());
    }

    /* -------------------------------------------------------------
     *  Repeated invocations – ensure warnings accumulate correctly
     * ------------------------------------------------------------- */
    @Test
    void setImmediateFlush_repeatedInvocations_accumulatesWarnings() {
        // 1st call – true
        encoderSpy.setImmediateFlush(true);
        assertEquals(Boolean.TRUE, encoderSpy.immediateFlush, "After first call the field must be Boolean.TRUE.");
        verify(encoderSpy, times(2)).addWarn(anyString());
        // 2nd call – false
        encoderSpy.setImmediateFlush(false);
        assertEquals(Boolean.FALSE, encoderSpy.immediateFlush, "After second call the field must be Boolean.FALSE.");
        verify(encoderSpy, times(4)).addWarn(anyString());
        // 3rd call – false again (same value, but warnings are still emitted)
        encoderSpy.setImmediateFlush(false);
        assertEquals(Boolean.FALSE, encoderSpy.immediateFlush, "After third call the field remains Boolean.FALSE.");
        verify(encoderSpy, times(6)).addWarn(anyString());
        // Verify that each distinct warning message was emitted exactly three times.
        verify(encoderSpy, times(3)).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoderSpy, times(3)).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
    }
}
