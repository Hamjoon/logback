package ch.qos.logback.core.joran.action;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ActionUtil_stringToScope_Test {

    /**
     * Supplies all test arguments. Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the input string (or {@code null})</li>
     *   <li>the expected {@link ActionUtil.Scope}</li>
     * </ul>
     *
     * The cases are grouped logically and annotated with comments for readability.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> scopeProvider() {
        return Stream.of(// -----------------------------------------------------------------
        // Valid scope strings – SYSTEM (case‑insensitive)
        // -----------------------------------------------------------------
        Arguments.of("SYSTEM", ActionUtil.Scope.SYSTEM), Arguments.of("system", ActionUtil.Scope.SYSTEM), Arguments.of("SyStEm", ActionUtil.Scope.SYSTEM), // Leading/trailing whitespace should NOT be trimmed – falls back to LOCAL
        Arguments.of(" system ", ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Valid scope strings – CONTEXT (case‑insensitive)
        // -----------------------------------------------------------------
        Arguments.of("CONTEXT", ActionUtil.Scope.CONTEXT), Arguments.of("context", ActionUtil.Scope.CONTEXT), Arguments.of("CoNtExT", ActionUtil.Scope.CONTEXT), // -----------------------------------------------------------------
        // Invalid or edge‑case strings – default to LOCAL
        // -----------------------------------------------------------------
        // not explicitly checked
        Arguments.of("LOCAL", ActionUtil.Scope.LOCAL), // unknown token
        Arguments.of("randomValue", ActionUtil.Scope.LOCAL), // empty string
        Arguments.of("", ActionUtil.Scope.LOCAL), // null argument
        Arguments.of(null, ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Whitespace variations – CONTEXT (should default to LOCAL)
        // -----------------------------------------------------------------
        // leading space
        Arguments.of(" CONTEXT", ActionUtil.Scope.LOCAL), // trailing space
        Arguments.of("CONTEXT ", ActionUtil.Scope.LOCAL), // tab & newline surrounding
        Arguments.of("\tCONTEXT\n", ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Similar but non‑matching strings – default to LOCAL
        // -----------------------------------------------------------------
        Arguments.of("SYSTEMS", ActionUtil.Scope.LOCAL), Arguments.of("XSYSTEM", ActionUtil.Scope.LOCAL), Arguments.of("CONTEXTS", ActionUtil.Scope.LOCAL), Arguments.of("myCONTEXT", ActionUtil.Scope.LOCAL), Arguments.of("SYSTEM123", ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Non‑ASCII token‑like strings – default to LOCAL
        // -----------------------------------------------------------------
        // full‑width Latin characters
        Arguments.of("ＳＹＳＴＥＭ", ActionUtil.Scope.LOCAL), // Cyrillic word for "system"
        Arguments.of("система", ActionUtil.Scope.LOCAL), // Chinese characters for "context"
        Arguments.of("上下文", ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Whitespace‑only strings – default to LOCAL
        // -----------------------------------------------------------------
        // spaces only
        Arguments.of("   ", ActionUtil.Scope.LOCAL), // tab only
        Arguments.of("\t", ActionUtil.Scope.LOCAL), // newline only
        Arguments.of("\n", ActionUtil.Scope.LOCAL), // -----------------------------------------------------------------
        // Numeric and boolean literal strings – default to LOCAL
        // -----------------------------------------------------------------
        Arguments.of("123", ActionUtil.Scope.LOCAL), Arguments.of("true", ActionUtil.Scope.LOCAL), Arguments.of("false", ActionUtil.Scope.LOCAL));
    }

    /**
     * Verify that the method correctly maps the string representation of a scope
     * (ignoring case) to the corresponding {@link ActionUtil.Scope} enum constant.
     */
    @ParameterizedTest(name = "[{index}] scopeStr=''{0}'' => expected={1}")
    @CsvSource({ // SYSTEM variations
    "SYSTEM,    SYSTEM", "system,    SYSTEM", "SyStEm,    SYSTEM", // CONTEXT variations
    "CONTEXT,   CONTEXT", "context,   CONTEXT", "CoNtExT,   CONTEXT", // Anything else (including null) should fall back to LOCAL
    "'',        LOCAL", "foo,       LOCAL", "LOCAL,     LOCAL", "local,     LOCAL", "'',        LOCAL", // The special case of a null value – represented by the literal 'null' in CsvSource
    // CsvSource cannot pass a real null, so we handle it in the test body.
    "'null',    LOCAL" })
    void stringToScope_mapsCorrectly(String input, ActionUtil.Scope expected) {
        // Handle the literal "null" to represent a real null value
        String scopeStr = "null".equals(input) ? null : input;
        ActionUtil.Scope actual = ActionUtil.stringToScope(scopeStr);
        assertEquals(expected, actual, () -> "Expected stringToScope(\"" + scopeStr + "\") to return " + expected);
    }
}
