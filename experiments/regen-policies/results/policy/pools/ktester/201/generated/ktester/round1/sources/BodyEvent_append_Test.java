package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link BodyEvent#append(String)} and {@link BodyEvent#getText()}.
 */
@ExtendWith(MockitoExtension.class)
class BodyEvent_append_Test {

    /** Mocked {@link Locator} required by {@link BodyEvent}'s constructor. */
    @Mock
    Locator locator;

    /** Instance under test – recreated for each test method. */
    private BodyEvent bodyEvent;

    @BeforeEach
    void setUp() {
        // default initial text; individual tests can replace the instance
        bodyEvent = new BodyEvent("initial", locator);
    }

    @AfterEach
    void tearDown() {
        bodyEvent = null;
    }

    /* --------------------------------------------------------------------- */
    /*                     Parameter‑source factories                         */
    /* --------------------------------------------------------------------- */

    /** Scenarios where the internal text starts as {@code null}. */
    private static Stream<Arguments> provideAppendWithInitialNullText() {
        return Stream.of(
                // append non‑null to a null‑initial body
                Arguments.of(null, "Hello", "Hello",
                        "When the internal text is null, appending a non‑null string should result in that string."),
                // append null to a null‑initial body
                Arguments.of(null, null, "nullnull",
                        "Appending a null argument while the internal text is null should produce the literal \"nullnull\".")
        );
    }

    /** Scenarios where the body already contains some data. */
    private static Stream<Arguments> provideAppendWhenTextAlreadyContainsData() {
        return Stream.of(
                // normal concatenation
                Arguments.of("Hello", "World", "HelloWorld",
                        "Appending \"World\" to \"Hello\" should concatenate correctly."),
                // append null to existing non‑null text
                Arguments.of("Hello", null, "Hellonull",
                        "Appending a null argument to a non‑null text should append the literal \"null\"."),
                // append empty string (no change)
                Arguments.of("Hello", "", "Hello",
                        "Appending an empty string should leave the existing text unchanged.")
        );
    }

    /** Multiple sequential appends. */
    private static Stream<Arguments> provideMultipleSequentialAppends() {
        return Stream.of(
                Arguments.of(new String[]{"A", "B", "C"}, "ABC",
                        "Three successive calls with \"A\", \"B\", and \"C\" should produce \"ABC\".")
        );
    }

    /** Unicode handling. */
    private static Stream<Arguments> provideAppendUnicodeCharacters() {
        return Stream.of(
                // start from null, then append Unicode
                Arguments.of(null, "こんにちは", "nullこんにちは",
                        "Appending a Unicode string to a freshly‑created BodyEvent (null text) should yield \"nullこんにちは\"."),
                // start from non‑null, then append Unicode
                Arguments.of("Hello", "世界", "Hello世界",
                        "Appending the Unicode word for \"world\" after existing text should concatenate correctly.")
        );
    }

    /* --------------------------------------------------------------------- */
    /*                         Parameterized tests                             */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideAppendWithInitialNullText")
    void append_withInitialNullText(String initial, String toAppend, String expected, String _displayName) {
        BodyEvent ev = new BodyEvent(initial, locator);
        ev.append(toAppend);
        assertEquals(expected, ev.getText());
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideAppendWhenTextAlreadyContainsData")
    void append_whenTextAlreadyContainsData(String initial, String toAppend, String expected, String _displayName) {
        BodyEvent ev = new BodyEvent(initial, locator);
        ev.append(toAppend);
        assertEquals(expected, ev.getText());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideMultipleSequentialAppends")
    void append_multipleSequentialAppends(String[] parts, String expected, String _displayName) {
        BodyEvent ev = new BodyEvent(null, locator);
        for (String part : parts) {
            ev.append(part);
        }
        assertEquals(expected, ev.getText());
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideAppendUnicodeCharacters")
    void append_unicodeCharacters(String initial, String toAppend, String expected, String _displayName) {
        BodyEvent ev = new BodyEvent(initial, locator);
        ev.append(toAppend);
        assertEquals(expected, ev.getText());
    }

    /* --------------------------------------------------------------------- */
    /*                         Simple (non‑parameterized) tests               */
    /* --------------------------------------------------------------------- */

    @Test
    void append_appendsGivenString_toExistingText() {
        String toAppend = "AppendedText";
        bodyEvent.append(toAppend);
        assertEquals("initial" + toAppend, bodyEvent.getText(),
                "The appended string should be concatenated to the original text");
    }

    @Test
    void append_whenInitialTextIsNull_resultsInStringLiteralNullPlusAppended() {
        bodyEvent = new BodyEvent(null, locator);
        bodyEvent.append("Hello");
        assertEquals("Hello", bodyEvent.getText(),
                "Appending a non‑null string to a null initial body should result in that string only");
    }
}