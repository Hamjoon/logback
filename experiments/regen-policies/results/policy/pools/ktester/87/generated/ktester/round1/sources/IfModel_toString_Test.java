package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IfModel_toString_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no stray state between tests.
        ifModel = null;
    }

    /**
     * Supplies the test data for {@link #toString_variousConditions(String, String)}.
     */
    private static Stream<Arguments> provideConditions() {
        // a very long string (2 000 'x' characters) – generated programmatically
        String longString = "x".repeat(2000);
        String longExpected = "IfModel [condition=\"" + longString + "\"]";
        return Stream.of(// null condition (already covered by a dedicated test, but kept here for completeness)
        Arguments.of(null, "IfModel [condition=\"null\"]"), // empty condition
        Arguments.of("", "IfModel [condition=\"\"]"), // typical non‑empty condition
        Arguments.of("status == OK", "IfModel [condition=\"status == OK\"]"), // condition containing double‑quote characters
        Arguments.of("a\"b\"c", "IfModel [condition=\"a\"b\"c\"]"), // condition with a newline character
        Arguments.of("line1\nline2", "IfModel [condition=\"line1\nline2\"]"), // Unicode characters
        Arguments.of("特殊字符", "IfModel [condition=\"特殊字符\"]"), // backslash character
        Arguments.of("back\\slash", "IfModel [condition=\"back\\slash\"]"), // single‑quote character
        Arguments.of("single'quote", "IfModel [condition=\"single'quote\"]"), // tab character
        Arguments.of("tab\tchar", "IfModel [condition=\"tab\tchar\"]"), // carriage‑return character
        Arguments.of("carriage\rreturn", "IfModel [condition=\"carriage\rreturn\"]"), // whitespace only (three spaces)
        Arguments.of("   ", "IfModel [condition=\"   \"]"), // very long string
        Arguments.of(longString, longExpected), // format‑specifier characters and a literal percent sign
        Arguments.of("%s %d %% literal", "IfModel [condition=\"%s %d %% literal\"]"), // emoji (Unicode surrogate pair)
        Arguments.of("😀", "IfModel [condition=\"😀\"]"));
    }

    @Test
    void toString_returnsClassNameAndCondition_whenConditionIsSet() {
        // given
        String expectedCondition = "someCondition";
        ifModel.setCondition(expectedCondition);
        // when
        String result = ifModel.toString();
        // then
        String expected = "IfModel [condition=\"" + expectedCondition + "\"]";
        assertEquals(expected, result, "toString() should include the class name and the provided condition");
    }

    @Test
    void toString_handlesNullConditionGracefully() {
        // given
        // explicitly set to null
        ifModel.setCondition(null);
        // when
        String result = ifModel.toString();
        // then
        String expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, result, "toString() should represent a null condition as the string \"null\"");
    }

    /**
     * Parameterized test that covers a wide range of condition values,
     * including empty strings, special characters, Unicode, and a very long string.
     */
    @ParameterizedTest(name = "[{index}] condition=''{0}'' → expected=''{1}''")
    @MethodSource("provideConditions")
    void toString_variousConditions(String condition, String expected) {
        // given
        ifModel.setCondition(condition);
        // when
        String actual = ifModel.toString();
        // then
        assertEquals(expected, actual, () -> "Unexpected toString() output for condition: " + String.valueOf(condition));
    }
}
