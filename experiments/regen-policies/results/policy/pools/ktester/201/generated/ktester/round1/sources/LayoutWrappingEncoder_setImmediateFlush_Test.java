package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setImmediateFlush_Test {

    @Test
    void setImmediateFlush_true_logsWarningsAndSetsField() {
        // given: a spy of the encoder so we can verify protected addWarn calls
        LayoutWrappingEncoder<Object> encoder = spy(new LayoutWrappingEncoder<>());
        // when: the method under test is invoked
        encoder.setImmediateFlush(true);
        // then: verify that the two expected warnings were emitted
        verify(encoder).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoder).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        // and: the immediateFlush field should reflect the supplied value
        assertTrue(encoder.immediateFlush, "immediateFlush flag should be true after setting it");
    }

    @Test
    void setImmediateFlush_false_logsWarningsAndSetsField() {
        // given
        LayoutWrappingEncoder<Object> encoder = spy(new LayoutWrappingEncoder<>());
        // when
        encoder.setImmediateFlush(false);
        // then
        verify(encoder).addWarn("As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.");
        verify(encoder).addWarn("Please move \"immediateFlush\" property into the enclosing appender.");
        assertFalse(encoder.immediateFlush, "immediateFlush flag should be false after setting it");
    }

    @Test
    @DisplayName("Initial state: immediateFlush field is null before any invocation")
    void initialState_immediateFlushIsNull() {
        // given: a fresh encoder instance (no spy needed – we only inspect the field)
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        // then: the immediateFlush field should be null (default state)
        assertNull(encoder.immediateFlush, "The immediateFlush field must be null immediately after construction");
    }

    @Test
    @DisplayName("Multiple invocations: warnings are logged each time and field is updated")
    void setImmediateFlush_multipleCalls_logsWarningsAndUpdatesField() {
        // given: a spy so we can verify protected addWarn calls
        LayoutWrappingEncoder<Object> encoder = spy(new LayoutWrappingEncoder<>());
        // The two warning messages defined in the implementation
        final String WARN_MSG_1 = "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.";
        final String WARN_MSG_2 = "Please move \"immediateFlush\" property into the enclosing appender.";
        // Sequence of boolean values to feed into setImmediateFlush
        boolean[] values = { true, false, false };
        for (int i = 0; i < values.length; i++) {
            boolean val = values[i];
            // when: invoke the method under test
            encoder.setImmediateFlush(val);
            // then: the immediateFlush field must reflect the latest value
            assertEquals(Boolean.valueOf(val), encoder.immediateFlush, "After call #" + (i + 1) + " the immediateFlush field should be " + val);
            // and: each warning message must have been logged (i+1) times in total
            verify(encoder, times(i + 1)).addWarn(WARN_MSG_1);
            verify(encoder, times(i + 1)).addWarn(WARN_MSG_2);
        }
        // final sanity check: total number of warning invocations should be 2 * number of calls
        verify(encoder, times(values.length * 2)).addWarn(anyString());
    }

    @Test
    @Disabled("Compilation test – the method signature does not allow null; this test documents the contract.")
    void setImmediateFlush_nullArgument_notCompilable() {
        // The line below would not compile, demonstrating the API contract:
        // new LayoutWrappingEncoder<>().setImmediateFlush(null);
    }
}
