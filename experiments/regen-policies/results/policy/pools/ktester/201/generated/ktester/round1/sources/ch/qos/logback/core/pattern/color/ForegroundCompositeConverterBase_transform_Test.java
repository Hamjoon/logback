package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ForegroundCompositeConverterBase_transform_Test {

    private ForegroundCompositeConverterBase<String> converter;

    /**
     * Normal implementation used for the majority of test cases.
     * It returns a deterministic colour code based on the {@code event}
     * value, or {@code null} / empty string for specific cases.
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            if (event == null) {
                // null event maps to the reset code (as described in the test data)
                return "0";
            }
            switch(event.toString()) {
                case "red":
                    return "31";
                case "green":
                    return "32";
                case "blue":
                    return "34";
                case "magenta":
                    return "35";
                case "brightRed":
                    return "91";
                // empty string – results in "\u001b[m"
                case "emptyCode":
                    return "";
                // will cause "null" to be appended
                case "nullCode":
                    return null;
                // integer 1 is passed as a Number, but toString() works
                case "1":
                    return "31";
                default:
                    // default fallback – treat as reset
                    return "0";
            }
        }
    }

    /**
     * Implementation that deliberately throws exceptions for particular
     * {@code event} values. Used to verify that {@code transform} does **not**
     * swallow exceptions coming from {@code getForegroundColorCode}.
     */
    private static class ExceptionThrowingConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            if (event == null) {
                // Simulate a NPE caused by dereferencing a null event
                throw new NullPointerException("event is null");
            }
            String ev = event.toString();
            if ("unsupported".equals(ev)) {
                throw new IllegalArgumentException("unsupported event");
            }
            if ("error".equals(ev)) {
                throw new IllegalStateException("forced error");
            }
            // special case used in the exception test suite – return null to provoke NPE later
            if ("nullCode".equals(ev)) {
                return null;
            }
            // For any other value, behave like the normal converter
            return "31";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // No default converter – each test decides which concrete implementation to use.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// Null event leads to NPE inside getForegroundColorCode
        Arguments.of(null, "test", NullPointerException.class), // Unsupported event triggers IllegalArgumentException
        Arguments.of("unsupported", "message", IllegalArgumentException.class), // Event "error" triggers IllegalStateException
        Arguments.of("error", "payload", IllegalStateException.class), // getForegroundColorCode returns null and later code uses it – leads to NPE
        Arguments.of("nullCode", null, NullPointerException.class));
    }

    /**
     * Helper to build the expected string using the ANSI constants.
     */
//     private static java.util.function.BiFunction<String, String, String> expectedBuilder() {
//         return (code, in) -> {
//             StringBuilder sb = new StringBuilder();
//             sb.append(ESC_START);
//             sb.append(code);
//             sb.append(ESC_END);
//             sb.append(in);
//             sb.append(ForegroundCompositeConverterBase.SET_DEFAULT_COLOR);
//             return sb.toString();
//         };
//     }

    private static Stream<Arguments> normalCasesProvider() {
        // Very long input (1000 'a's)
        String longInput = "a".repeat(1000);
        String longExpected = expectedBuilder().apply("31", longInput);
        return Stream.of(// Standard case
        Arguments.of("red", "Hello World", expectedBuilder().apply("31", "Hello World")), // Null event – maps to reset code "0"
        Arguments.of(null, "Test Message", expectedBuilder().apply("0", "Test Message")), // Empty input string
        Arguments.of("green", "", expectedBuilder().apply("32", "")), // Null input string – StringBuilder appends literal "null"
        Arguments.of("blue", null, expectedBuilder().apply("34", "null")), // Input with escape characters
        Arguments.of("magenta", "Special chars: \n \t \r", expectedBuilder().apply("35", "Special chars: \n \t \r")), // Bright colour
        Arguments.of("brightRed", "Test", expectedBuilder().apply("91", "Test")), // Empty foreground code
        Arguments.of("emptyCode", "Data", expectedBuilder().apply("", "Data")), // Null foreground code – results in literal "null"
        Arguments.of("nullCode", "Info", expectedBuilder().apply("null", "Info")), // Input already contains ANSI sequences
        Arguments.of("green", "\u001b[31mAlreadyColored\u001b[0m", expectedBuilder().apply("32", "\u001b[31mAlreadyColored\u001b[0m")), // Unicode characters (emojis)
        Arguments.of("blue", "😀🚀", expectedBuilder().apply("34", "😀🚀")), // Event as Integer (1) – maps to red
        Arguments.of(1, "Num", expectedBuilder().apply("31", "Num")), // Null event with empty input
        Arguments.of(null, "", expectedBuilder().apply("0", "")), // Whitespace‑only input
        Arguments.of("magenta", "   ", expectedBuilder().apply("35", "   ")), // Very long payload
        Arguments.of("red", longInput, longExpected));
    }

//     @Test
//     void transform_shouldWrapInputWithForegroundAndResetCodes() {
//         // given
//         converter = new TestForegroundCompositeConverter();
//         String event = "anyEvent";
//         String input = "sample message";
//         // when
//         String actual = converter.transform(event, input);
//         // then
//         String expected = new StringBuilder().append(// start of ANSI escape
//         ESC_START).append(// colour code supplied by the test subclass
//         "31").append(// end of colour code sequence
//         ESC_END).append(// original message
//         input).append(// reset sequence
//         ForegroundCompositeConverterBase.SET_DEFAULT_COLOR).toString();
//         assertEquals(expected, actual, "The transformed string should contain the correct ANSI colour codes");
//     }

//     @ParameterizedTest(name = "[{index}] event={0}, input={1}")
//     @MethodSource("normalCasesProvider")
//     void transform_normalBehaviour(Object event, String input, String expected) {
//         // Use the normal implementation for all non‑exception cases
//         converter = new TestForegroundCompositeConverter();
//         // Act
//         String actual = converter.transform(event, input);
//         // Assert
//         assertEquals(expected, actual, () -> "Unexpected transformation for event=" + event + " and input=" + input);
//     }

//     @ParameterizedTest(name = "[{index}] event={0}, input={1} → expects {2}")
//     @MethodSource("exceptionCasesProvider")
//     void transform_exceptionPropagation(Object event, String input, Class<? extends Throwable> expectedException) {
//         // Use the implementation that throws the required exceptions
//         converter = new ExceptionThrowingConverter();
//         // Act & Assert
//         Throwable thrown = assertThrows(expectedException, () -> converter.transform(event, input), () -> "Expected " + expectedException.getSimpleName() + " for event=" + event);
//         // Optional: verify the exception message contains the event value (helps debugging)
//         if (event != null) {
//             assertTrue(thrown.getMessage().contains(event.toString()), "Exception message should contain the event value");
//         }
//     }
}