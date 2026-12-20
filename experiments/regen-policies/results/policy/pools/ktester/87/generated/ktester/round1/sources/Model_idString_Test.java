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
        // Help GC – not strictly required but keeps the pattern consistent.
        model = null;
    }

    private static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(// Model with typical tag "root" and positive line number 10
        Arguments.of("root", 10, "<root> at line 10"), // Model with tag "section" and line number 0 (boundary case)
        Arguments.of("section", 0, "<section> at line 0"), // Model with tag "footer" and a negative line number
        Arguments.of("footer", -5, "<footer> at line -5"));
    }

    private static Stream<Arguments> nullTagProvider() {
        return Stream.of(// Null tag with line number 1
        Arguments.of(1, "<null> at line 1"), // Null tag with negative line number -1
        Arguments.of(-1, "<null> at line -1"));
    }

    @Test
    @DisplayName("idString() returns formatted string for normal tag and line number")
    void idString_normalValues() {
        // given
        model.setTag("configuration");
        model.setLineNumber(42);
        // when
        String result = model.idString();
        // then
        assertEquals("<configuration> at line 42", result, "idString() should combine tag and line number in the expected format");
    }

    @Test
    @DisplayName("idString() handles a null tag gracefully")
    void idString_nullTag() {
        // given
        model.setTag(null);
        model.setLineNumber(7);
        // when
        String result = model.idString();
        // then
        // String concatenation with a null reference yields the literal "null"
        assertEquals("<null> at line 7", result, "When tag is null, the string should contain the literal \"null\"");
    }

    @Test
    @DisplayName("idString() works with zero and negative line numbers")
    void idString_edgeLineNumbers() {
        // given
        model.setTag("root");
        model.setLineNumber(0);
        String zeroResult = model.idString();
        // when
        model.setLineNumber(-5);
        String negativeResult = model.idString();
        // then
        assertEquals("<root> at line 0", zeroResult, "Zero line number should be represented as \"0\"");
        assertEquals("<root> at line -5", negativeResult, "Negative line numbers should be represented as their numeric value");
    }

    /**
     * Parameterized test for the "Standard behavior" group.
     *
     * <p>Each argument supplies a tag, a line number, and the expected id string.
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', lineNumber={1} => expected=''{2}''")
    @MethodSource("standardBehaviorProvider")
    @DisplayName("Standard behavior of idString()")
    void idString_standardBehavior(String tag, int lineNumber, String expected) {
        // given
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        // when
        String result = model.idString();
        // then
        assertEquals(expected, result);
    }

    /**
     * Parameterized test for the "Null tag handling" group.
     *
     * <p>Verifies that a {@code null} tag is rendered as the literal string "null".
     */
    @ParameterizedTest(name = "[{index}] lineNumber={1} => expected=''{2}''")
    @MethodSource("nullTagProvider")
    @DisplayName("Null tag handling in idString()")
    void idString_nullTagHandling(Integer lineNumber, String expected) {
        // given
        model.setTag(null);
        model.setLineNumber(lineNumber);
        // when
        String result = model.idString();
        // then
        assertEquals(expected, result);
    }
}
