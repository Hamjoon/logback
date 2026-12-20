package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IdentityCompositeConverter_transform_Test {

    private IdentityCompositeConverter<String> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new IdentityCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        converter = null;
    }

    /**
     * Supplies the data for {@link #transformReturnsSameString(Object, String, String)}.
     */
    static Stream<Arguments> transformReturnsSameStringProvider() {
        String longText = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " + "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.";
        // ☃ Snowman 😀
        String unicodeText = "\u2603 Snowman \uD83D\uDE00";
        return Stream.of(// Typical non‑empty string
        Arguments.of("anyEvent", "Hello, World!", "Hello, World!"), // Empty string input
        Arguments.of(null, "", ""), // Unicode characters (emoji, symbols)
        Arguments.of("eventObject", unicodeText, unicodeText), // Very short string with a numeric event
        Arguments.of(12345, "a", "a"), // Long string (several hundred characters)
        Arguments.of("differentEvent", longText, longText), // Both parameters null
        Arguments.of(null, null, null));
    }

    /**
     * Supplies the data for {@link #eventParameterHasNoEffect(Object, String, String)}.
     */
    static Stream<Arguments> eventParameterHasNoEffectProvider() {
        String sameString = "SameString";
        // A complex object to act as the event – a simple map works fine.
        Map<String, Object> complexEvent = Map.of("type", "Custom", "id", 1);
        return Stream.of(Arguments.of("EventA", sameString, sameString), Arguments.of("EventB", sameString, sameString), Arguments.of(complexEvent, sameString, sameString));
    }

    @Test
    void transform_returnsInputString_whenEventIsNonNull() {
        // given
        String event = "someEvent";
        String input = "originalMessage";
        // when
        String result = converter.transform(event, input);
        // then
        assertEquals(input, result, "The transform method should return the input string unchanged");
    }

    @Test
    void transform_returnsInputString_whenEventIsNull() {
        // given
        String event = null;
        String input = "messageWithoutEvent";
        // when
        String result = converter.transform(event, input);
        // then
        assertEquals(input, result);
    }

    @Test
    void transform_returnsNull_whenInputIsNull() {
        // given
        String event = "event";
        String input = null;
        // when
        String result = converter.transform(event, input);
        // then
        assertNull(result, "If the input string is null, the method should return null");
    }

    @Test
    void transform_returnsEmptyString_whenInputIsEmpty() {
        // given
        String event = "event";
        String input = "";
        // when
        String result = converter.transform(event, input);
        // then
        assertEquals("", result);
    }

    /**
     * Verifies that {@code transform} returns exactly the same {@code in}
     * argument (including {@code null}) regardless of the {@code event}
     * value.
     */
    @ParameterizedTest(name = "[{index}] event={0}, in={1}")
    @MethodSource("transformReturnsSameStringProvider")
    void transformReturnsSameString(Object event, String in, String expected) {
        // The generic type of the converter is irrelevant for the behaviour;
        // we use a raw instance to allow non‑String event values.
        @SuppressWarnings("rawtypes")
        IdentityCompositeConverter rawConverter = new IdentityCompositeConverter();
        String result = rawConverter.transform(event, in);
        assertEquals(expected, result, "transform should return the exact same string (or null) that was passed in");
    }

    /**
     * Confirms that the {@code event} argument never influences the result.
     */
    @ParameterizedTest(name = "[{index}] event={0}")
    @MethodSource("eventParameterHasNoEffectProvider")
    void eventParameterHasNoEffect(Object event, String in, String expected) {
        @SuppressWarnings("rawtypes")
        IdentityCompositeConverter rawConverter = new IdentityCompositeConverter();
        String result = rawConverter.transform(event, in);
        assertEquals(expected, result, "The event parameter should have no effect on the returned string");
    }
}