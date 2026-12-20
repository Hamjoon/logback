package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IfModel_toString_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and isolates tests
        ifModel = null;
    }

    /**
     * Supplies test data for {@link #toString_variousConditions(String, String)}.
     *
     * @return a stream of arguments: condition value and the expected toString result
     */
    static Stream<Arguments> provideToStringCases() {
        return Stream.of(// Condition never set – defaults to null
        Arguments.of(null, "IfModel [condition=\"null\"]"), // Empty string condition
        Arguments.of("", "IfModel [condition=\"\"]"), // Typical alphanumeric condition
        Arguments.of("foo", "IfModel [condition=\"foo\"]"), // Condition containing a double‑quote character (no escaping performed)
        Arguments.of("a\"b", "IfModel [condition=\"a\"b\"]"), // Condition containing a newline character – newline is preserved
        Arguments.of("line1\nline2", "IfModel [condition=\"line1\nline2\"]"), // Condition with non‑ASCII Unicode characters
        Arguments.of("特殊字符", "IfModel [condition=\"特殊字符\"]"));
    }

    @Test
    void toString_whenConditionIsNull_returnsClassNameWithNull() {
        // given: a newly created IfModel (condition defaults to null)
        // when
        String result = ifModel.toString();
        // then
        assertEquals("IfModel [condition=\"null\"]", result, "toString() should represent a null condition as the literal string \"null\"");
    }

    @Test
    void toString_whenConditionIsSet_returnsClassNameWithCondition() {
        // given
        String expectedCondition = "someCondition";
        ifModel.setCondition(expectedCondition);
        // when
        String result = ifModel.toString();
        // then
        assertEquals("IfModel [condition=\"someCondition\"]", result, "toString() should embed the provided condition value");
    }

    /**
     * Parameterized test that verifies {@link IfModel#toString()} for a range of
     * {@code condition} values.
     *
     * @param condition the value to set on the {@code IfModel} instance; may be {@code null}
     * @param expected  the exact string that {@code toString()} should return
     */
    @ParameterizedTest(name = "[{index}] condition=''{0}'', expected=''{1}''")
    @MethodSource("provideToStringCases")
    void toString_variousConditions(String condition, String expected) {
        // given: an IfModel with the specified condition (if not null)
        if (condition != null) {
            ifModel.setCondition(condition);
        }
        // when: converting to string
        String result = ifModel.toString();
        // then: the result must match the expected literal representation
        assertEquals(expected, result, () -> "toString() produced an unexpected representation for condition: " + condition);
    }
}
