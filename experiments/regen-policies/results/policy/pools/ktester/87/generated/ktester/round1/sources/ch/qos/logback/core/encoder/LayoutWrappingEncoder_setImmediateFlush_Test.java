package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setImmediateFlush_Test {

    private static final String WARN_MSG_1 = "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.";

    private static final String WARN_MSG_2 = "Please move \"immediateFlush\" property into the enclosing appender.";

    @Test
    void setImmediateFlush_true_emitsWarningsAndSetsFlag() {
        // given: a spied encoder instance so that we can verify protected addWarn calls
        LayoutWrappingEncoder<String> encoder = spy(new LayoutWrappingEncoder<>());
        // when: the method under test is invoked
        encoder.setImmediateFlush(true);
        // then: verify the two expected warnings
        verify(encoder).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoder).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        // and: the immediateFlush field is set to Boolean.TRUE
        assertEquals(Boolean.TRUE, encoder.immediateFlush, "immediateFlush should be true after calling setImmediateFlush(true)");
    }

    @Test
    void setImmediateFlush_false_emitsWarningsAndSetsFlag() {
        // given
        LayoutWrappingEncoder<String> encoder = spy(new LayoutWrappingEncoder<>());
        // when
        encoder.setImmediateFlush(false);
        // then
        verify(encoder).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoder).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        assertEquals(Boolean.FALSE, encoder.immediateFlush, "immediateFlush should be false after calling setImmediateFlush(false)");
    }

    /**
     * Verifies that the supplied boolean value is stored in the {@code immediateFlush}
     * field and that exactly two warning messages are emitted.
     */
    @ParameterizedTest(name = "setImmediateFlush({0}) stores value and logs warnings")
    @CsvSource({ "true, true", "false, false" })
    void setImmediateFlush_basicFunctionality(boolean input, boolean expectedValue) {
        // given: a spied encoder instance so that protected addWarn calls can be verified
        LayoutWrappingEncoder<String> encoder = spy(new LayoutWrappingEncoder<>());
        // when: invoking the method under test
        encoder.setImmediateFlush(input);
        // then: both deprecation warnings must have been issued exactly once
        verify(encoder, times(1)).addWarn(WARN_MSG_1);
        verify(encoder, times(1)).addWarn(WARN_MSG_2);
        // and: the immediateFlush field must reflect the passed argument
        assertEquals(Boolean.valueOf(expectedValue), encoder.immediateFlush, "immediateFlush should reflect the argument passed to setImmediateFlush");
    }

    /**
     * Calls {@code setImmediateFlush(false)} followed by {@code setImmediateFlush(true)}.
     * The test checks that:
     * <ul>
     *   <li>The field is updated to {@code Boolean.TRUE} after the second call.</li>
     *   <li>Each call emits its own pair of warnings, resulting in four warnings total.</li>
     * </ul>
     */
    @Test
    void setImmediateFlush_multipleCalls_overwritesValueAndAddsWarnings() {
        // given: a spied encoder
        LayoutWrappingEncoder<String> encoder = spy(new LayoutWrappingEncoder<>());
        // first invocation with false
        encoder.setImmediateFlush(false);
        // second invocation with true
        encoder.setImmediateFlush(true);
        // then: verify that each warning message was logged twice (once per call)
        verify(encoder, times(2)).addWarn(WARN_MSG_1);
        verify(encoder, times(2)).addWarn(WARN_MSG_2);
        // and: the field reflects the value from the most recent call
        assertEquals(Boolean.TRUE, encoder.immediateFlush, "immediateFlush should be updated to true after the second call");
    }
}
