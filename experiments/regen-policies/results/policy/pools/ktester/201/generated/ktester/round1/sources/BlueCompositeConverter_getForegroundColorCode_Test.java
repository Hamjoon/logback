package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BlueCompositeConverter_getForegroundColorCode_Test {

    /**
     * Helper class to bundle test arguments together.
     */
    private static class ArgumentsHolder {

        final Object event;

        // kept for readability; not used directly in assertions
        final String expected;

        final String description;

        ArgumentsHolder(Object event, String expected, String description) {
            this.event = event;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Parameter source that yields the different event objects described in the
     * JSON test‑case specification.
     */
    private static Stream<ArgumentsHolder> eventProvider() {
        return Stream.of(// case: null event
        new ArgumentsHolder(null, "\"\\u001b[34m\"", "When the event argument is null, the method should still return the ANSI blue foreground code."), // case: a regular String event
        new ArgumentsHolder("some string event", "\"\\u001b[34m\"", "When a regular String is passed as the event, the method must ignore the value and return the blue color code."), // case: an arbitrary Object event
        new ArgumentsHolder(new Object(), "\"\\u001b[34m\"", "When an arbitrary object (e.g., a custom log event) is supplied, the method should still return the constant blue foreground ANSI code."));
    }

    @Test
    void getForegroundColorCode_returnsBlueConstant_forNonNullEvent() {
        // given
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // when
        String result = converter.getForegroundColorCode(new Object());
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, "The foreground color code should be the ANSI blue constant");
    }

    @Test
    void getForegroundColorCode_returnsBlueConstant_forNullEvent() {
        // given
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, "The foreground color code should be the ANSI blue constant even when the event is null");
    }

    /**
     * Parameterized test that validates the method always returns {@link ANSIConstants#BLUE_FG}
     * for any supplied event value.
     *
     * @param holder a container for the test input, expected output and description
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_alwaysReturnsBlueConstant(ArgumentsHolder holder) {
        // given
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // when
        String result = converter.getForegroundColorCode(holder.event);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, holder.description);
    }
}