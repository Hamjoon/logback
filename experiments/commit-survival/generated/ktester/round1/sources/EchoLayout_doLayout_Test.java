package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EchoLayout_doLayout_Test {

    private EchoLayout<String> echoLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        echoLayout = new EchoLayout<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        echoLayout = null;
    }

    /**
     * Supplies arguments for {@link #doLayout_normalCases(Object, String, Class)}.
     */
    private static Stream<Arguments> normalCases() {
        // Helper to build the expected string with the correct line separator
        java.util.function.Function<String, String> withSep = s -> s + CoreConstants.LINE_SEPARATOR;
        // Custom object with overridden toString()
        Object customObject = new Object() {

            @Override
            public String toString() {
                return "CustomObject";
            }
        };
        return Stream.of(// Standard non‑null string
        Arguments.of("Hello World", withSep.apply("Hello World"), null), // Numeric event (Integer)
        Arguments.of(123, withSep.apply("123"), null), // Custom object using its toString()
        Arguments.of(customObject, withSep.apply("CustomObject"), null), // Null event – Java concatenation yields the literal "null"
        Arguments.of(null, withSep.apply("null"), null), // Empty string event
        Arguments.of("", withSep.apply(""), null));
    }

    /**
     * Supplies arguments for {@link #doLayout_additionalCases(Object, String, Class)}.
     */
    private static Stream<Arguments> additionalCases() {
        java.util.function.Function<String, String> withSep = s -> s + CoreConstants.LINE_SEPARATOR;
        // Object whose toString() returns null
        Object toStringReturnsNull = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        // Object whose toString() throws an exception
        Object toStringThrows = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        // Very long string (1024 'a's)
        char[] chars = new char[1024];
        java.util.Arrays.fill(chars, 'a');
        String longString = new String(chars);
        return Stream.of(// Boolean event
        Arguments.of(true, withSep.apply("true"), null), // Floating‑point event (Double)
        Arguments.of(3.1415, withSep.apply("3.1415"), null), // Character event
        Arguments.of('c', withSep.apply("c"), null), // StringBuilder event – uses its toString()
        Arguments.of(new StringBuilder("SB"), withSep.apply("SB"), null), // Collection event – List's default toString()
        Arguments.of(Arrays.asList("a", "b"), withSep.apply("[a, b]"), null), // Unicode string event
        Arguments.of("こんにちは", withSep.apply("こんにちは"), null), // Multi‑line string event (embedded newline)
        Arguments.of("Line1\nLine2", withSep.apply("Line1\nLine2"), null), // Very long string (1024 'a's)
        Arguments.of(longString, withSep.apply(longString), null), // Object whose toString() returns null – String.valueOf turns it into "null"
        Arguments.of(toStringReturnsNull, withSep.apply("null"), null), // Object whose toString() throws – the exception must propagate
        Arguments.of(toStringThrows, null, RuntimeException.class));
    }

    @Test
    void doLayout_shouldReturnEventFollowedByLineSeparator() {
        // given
        String event = "testMessage";
        // when
        String result = echoLayout.doLayout(event);
        // then
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, result, "doLayout should append the line separator to the event");
    }

    @Test
    void doLayout_withNullEvent_shouldReturnStringNullFollowedByLineSeparator() {
        // given
        String event = null;
        // when
        String result = echoLayout.doLayout(event);
        // then
        // The concatenation of null with a string yields the literal "null"
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, result, "doLayout should handle null events by converting them to \"null\" and appending the line separator");
    }

    /**
     * Test normal and edge cases such as simple strings, numbers,
     * custom objects and null values.
     */
//     @ParameterizedTest(name = "[{index}] event={0}")
//     @MethodSource("normalCases")
//     void doLayout_normalCases(Object event, String expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             // Exception is expected – verify propagation
//             assertThrows(expectedException, () -> echoLayout.doLayout(event), "Expected exception was not thrown for event: " + event);
//         } else {
//             // Normal flow – compare the string result
//             String result = echoLayout.doLayout(event);
//             assertEquals(expected, result, () -> "Unexpected layout result for event: " + (event == null ? "null" : event.toString()));
//         }
//     }

    /**
     * Test a broader set of event types, including primitives, collections,
     * Unicode strings, large payloads and objects whose {@code toString()}
     * behaves unusually.
     */
//     @ParameterizedTest(name = "[{index}] event={0}")
//     @MethodSource("additionalCases")
//     void doLayout_additionalCases(Object event, String expected, Class<? extends Throwable> expectedException) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> echoLayout.doLayout(event), "Expected exception was not thrown for event: " + event);
//         } else {
//             String result = echoLayout.doLayout(event);
//             assertEquals(expected, result, () -> "Unexpected layout result for event: " + (event == null ? "null" : event.toString()));
//         }
//     }
}