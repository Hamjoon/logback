package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class Model_idString_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    static Stream<Arguments> standardTagsProvider() {
        return Stream.of(Arguments.of("INFO", 10, "<INFO> at line 10"), Arguments.of("debug", 0, "<debug> at line 0"));
    }

    static Stream<Arguments> nullAndEmptyTagsProvider() {
        return Stream.of(Arguments.of(null, 5, "<null> at line 5"), Arguments.of("", 1, "<> at line 1"));
    }

    static Stream<Arguments> negativeLineNumbersProvider() {
        return Stream.of(Arguments.of("WARN", -1, "<WARN> at line -1"));
    }

    static Stream<Arguments> largeLineNumbersProvider() {
        return Stream.of(Arguments.of("ERROR", Integer.MAX_VALUE, "<ERROR> at line 2147483647"));
    }

    static Stream<Arguments> specialCharactersTagProvider() {
        return Stream.of(Arguments.of("<XML>", 20, "<<XML>> at line 20"));
    }

    static Stream<Arguments> whitespaceTagProvider() {
        return Stream.of(Arguments.of("  ", 3, "<  > at line 3"));
    }

    static Stream<Arguments> unicodeTagProvider() {
        return Stream.of(Arguments.of("信息", 7, "<信息> at line 7"));
    }

    @Test
    @DisplayName("idString() returns formatted string with tag and line number")
    void idString_returnsCorrectFormat() {
        // given
        model.setTag("configuration");
        model.setLineNumber(42);
        // when
        String result = model.idString();
        // then
        assertEquals("<configuration> at line 42", result, "idString() should format tag and line number correctly");
    }

    @Test
    @DisplayName("idString() handles null tag gracefully")
    void idString_withNullTag() {
        // given
        model.setTag(null);
        model.setLineNumber(7);
        // when
        String result = model.idString();
        // then
        // String concatenation with a null reference yields the literal "null"
        assertEquals("<null> at line 7", result, "idString() should represent a null tag as the string \"null\"");
    }

    @Test
    @DisplayName("idString() works with negative line numbers")
    void idString_negativeLineNumber() {
        // given
        model.setTag("appender");
        model.setLineNumber(-1);
        // when
        String result = model.idString();
        // then
        assertEquals("<appender> at line -1", result, "idString() should correctly include negative line numbers");
    }

    /**
     * Group: Standard tags
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("standardTagsProvider")
    @DisplayName("Standard tags")
    void idString_standardTags(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Null and Empty Tags
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("nullAndEmptyTagsProvider")
    @DisplayName("Null and Empty Tags")
    void idString_nullAndEmptyTags(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Negative Line Numbers
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("negativeLineNumbersProvider")
    @DisplayName("Negative Line Numbers")
    void idString_negativeLineNumbers(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Large Line Numbers
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("largeLineNumbersProvider")
    @DisplayName("Large Line Numbers")
    void idString_largeLineNumbers(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Special Characters in Tag
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("specialCharactersTagProvider")
    @DisplayName("Special Characters in Tag")
    void idString_specialCharactersTag(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Whitespace Tag
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("whitespaceTagProvider")
    @DisplayName("Whitespace Tag")
    void idString_whitespaceTag(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }

    /**
     * Group: Unicode Tag
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1} ⇒ expected=''{2}''")
    @MethodSource("unicodeTagProvider")
    @DisplayName("Unicode Tag")
    void idString_unicodeTag(String tag, int lineNumber, String expected) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        assertEquals(expected, model.idString(), () -> "Unexpected idString for tag='" + tag + "' and lineNumber=" + lineNumber);
    }
}
