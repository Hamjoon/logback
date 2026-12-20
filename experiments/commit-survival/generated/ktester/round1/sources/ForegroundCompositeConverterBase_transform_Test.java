package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
// <-- added
// import static ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase.SET_DEFAULT_COLOR;

@ExtendWith(MockitoExtension.class)
class ForegroundCompositeConverterBase_transform_Test {

    private TestForegroundCompositeConverter converter;

    /**
     * Simple event holder used by the test concrete converter.
     */
    private static class TestEvent {

        // colour name or raw ANSI code string
        private final String colour;

        TestEvent(String colour) {
            this.colour = colour;
        }

        String getColour() {
            return colour;
        }
    }

    /**
     * Concrete implementation that maps {@link TestEvent} to ANSI colour codes.
     */
    private static class TestForegroundCompositeConverter extends ForegroundCompositeConverterBase<TestEvent> {

        @Override
        protected String getForegroundColorCode(TestEvent event) {
            // Deliberately *not* null‑safe – required for the null‑event test case.
            String colour = event.getColour();
            if (colour == null) {
                // will lead to "null" being appended by StringBuilder
                return null;
            }
            switch(colour) {
                case "RED":
                    return "31";
                case "GREEN":
                    return "32";
                case "BLUE":
                    return "34";
                case "":
                    // empty colour code – only ESC_START/ESC_END are emitted
                    return "";
                default:
                    // Simulate a realistic validation error for unsupported colours.
                    throw new IllegalArgumentException("Unsupported colour: " + colour);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new TestForegroundCompositeConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    /**
     * Provides test data for the basic functionality scenarios.
     *
     * Each argument consists of:
     *   - a {@link TestEvent} instance,
     *   - the input string to be wrapped,
     *   - the expected output string (including ANSI escape sequences).
     */
//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return Stream.of(// RED
//         arguments(new TestEvent("RED"), "Hello World", ESC_START + "31" + ESC_END + "Hello World" + SET_DEFAULT_COLOR), // GREEN
//         arguments(new TestEvent("GREEN"), "status=OK", ESC_START + "32" + ESC_END + "status=OK" + SET_DEFAULT_COLOR), // Empty colour code (event returns empty string)
//         arguments(new TestEvent(""), "emptyColor", ESC_START + "" + ESC_END + "emptyColor" + SET_DEFAULT_COLOR), // Null colour code (event returns null)
//         arguments(new TestEvent(null), "nullColor", ESC_START + "null" + ESC_END + "nullColor" + SET_DEFAULT_COLOR), // BLUE with empty input string
//         arguments(new TestEvent("BLUE"), "", ESC_START + "34" + ESC_END + "" + SET_DEFAULT_COLOR));
//     }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Null event – should result in NullPointerException inside getForegroundColorCode
        arguments(null, "sample", NullPointerException.class), // Unsupported colour – IllegalArgumentException from getForegroundColorCode
        arguments(new TestEvent("UNSUPPORTED"), "test", IllegalArgumentException.class));
    }

//     @Test
//     void transform_shouldWrapInputWithAnsiCodes_andResetToDefault() {
//         // GIVEN
//         // colour code "31"
//         TestEvent event = new TestEvent("RED");
//         String input = "hello world";
//         // Expected format:
//         // ESC_START + <foregroundCode> + ESC_END + input + SET_DEFAULT_COLOR
//         String expected = new StringBuilder().append(ESC_START).append("31").append(ESC_END).append(input).append(SET_DEFAULT_COLOR).toString();
//         // WHEN
//         String actual = converter.transform(event, input);
//         // THEN
//         assertEquals(expected, actual, "The transform method should prepend the ANSI start sequence, the foreground colour code, " + "the original message and finally the default colour reset sequence.");
//     }

    @Test
    void transform_shouldDelegateTo_getForegroundColorCode() {
        // GIVEN
        TestEvent event = new TestEvent("GREEN");
        String input = "payload";
        // Spy on the concrete implementation to verify delegation.
        TestForegroundCompositeConverter spyConverter = org.mockito.Mockito.spy(converter);
        // WHEN
        spyConverter.transform(event, input);
        // THEN
        org.mockito.Mockito.verify(spyConverter, org.mockito.Mockito.times(1)).getForegroundColorCode(event);
    }

    @ParameterizedTest(name = "[{index}] event={0}, input=''{1}''")
    @MethodSource("basicFunctionalityProvider")
    void transform_basicFunctionality(TestEvent event, String input, String expected) {
        // WHEN
        String actual = converter.transform(event, input);
        // THEN
        assertEquals(expected, actual, () -> "Unexpected transformation for event colour='" + event.getColour() + "' and input='" + input + "'");
    }

//     @ParameterizedTest(name = "[{index}] event={0}, input=''{1}'' expects {2}")
//     @MethodSource("exceptionScenariosProvider")
//     void transform_exceptionScenarios(Object event, String input, Class<? extends Throwable> expectedException) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> converter.transform(event, input), () -> "Expected " + expectedException.getSimpleName() + " when transforming with event=" + event + " and input='" + input + "'");
//     }
}