import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;

@ExtendWith(MockitoExtension.class)
class WhiteCompositeConverter_getForegroundColorCode_Test {

//     private WhiteCompositeConverter<Object> converter;

    /**
     * Simple user‑defined class used in one of the test cases.
     */
    static class Dummy {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test
//         converter = new WhiteCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Supplies all event instances described in the JSON test matrix.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *    the event object and a human‑readable description.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(Arguments.of("sample event", "Pass a regular non‑null object (String) and verify the method always returns the white foreground ANSI escape code."), Arguments.of(null, "Pass a null reference; the method should ignore the argument and still return the white foreground ANSI escape code."), Arguments.of(Integer.valueOf(42), "Pass an object of a different type (Integer) to confirm the method is type‑agnostic and always returns the same constant."), Arguments.of(new Object(), "Pass a generic Object instance to verify the method ignores the argument type and returns the white foreground code."), Arguments.of(new StringBuilder("builder"), "Pass a mutable CharSequence (StringBuilder) to confirm type‑agnostic behavior."), Arguments.of(new int[] { 1, 2, 3 }, "Pass an int array to ensure arrays are handled without exception."), Arguments.of(Boolean.TRUE, "Pass a Boolean primitive wrapper to verify constant return."), Arguments.of(Double.NaN, "Pass a special floating‑point value (NaN) to test robustness."), Arguments.of(new Dummy(), "Pass an instance of a user‑defined class to confirm no special handling is required."), Arguments.of(((Runnable) (() -> {
            // no‑op
        })), "Pass a lambda expression (functional interface) to ensure it is treated like any other object."), Arguments.of(List.of("a", "b"), "Pass an immutable List to verify collection objects do not affect the result."), Arguments.of(Thread.State.RUNNABLE, "Pass an enum constant to test handling of enum types."), Arguments.of("", "Pass an empty string to confirm even edge‑case strings yield the constant."));
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the white ANSI
     * code for a wide variety of input objects, confirming its
     * type‑agnostic behaviour.
     *
     * @param event       the event object passed to the method under test
     * @param description textual description of the test case (used for display name)
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("eventProvider")
    void shouldReturnWhiteForegroundColorCode_forVariousEvents(Object event, String description) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(WHITE_FG, result, () -> "Failed for case: " + description);
    }
}