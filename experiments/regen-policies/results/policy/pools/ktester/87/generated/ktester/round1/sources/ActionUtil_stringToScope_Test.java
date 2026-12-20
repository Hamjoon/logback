package ch.qos.logback.core.joran.action;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ActionUtil_stringToScope_Test {

    /**
     * Provides the data set for the {@code stringToScope} group.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the input string</li>
     *   <li>the expected {@link ActionUtil.Scope} value</li>
     *   <li>a short description (used only for readability in the test code)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> stringToScopeProvider() {
        return Stream.of(// Exact and case‑insensitive matches for SYSTEM
        Arguments.of("SYSTEM", ActionUtil.Scope.SYSTEM, "Exact match for SYSTEM"), Arguments.of("system", ActionUtil.Scope.SYSTEM, "Lower‑case match for SYSTEM"), Arguments.of("SyStEm", ActionUtil.Scope.SYSTEM, "Mixed‑case match for SYSTEM"), // Exact and case‑insensitive matches for CONTEXT
        Arguments.of("CONTEXT", ActionUtil.Scope.CONTEXT, "Exact match for CONTEXT"), Arguments.of("context", ActionUtil.Scope.CONTEXT, "Lower‑case match for CONTEXT"), Arguments.of("CoNtExT", ActionUtil.Scope.CONTEXT, "Mixed‑case match for CONTEXT"), // Explicit LOCAL (falls through to default)
        Arguments.of("LOCAL", ActionUtil.Scope.LOCAL, "Explicit LOCAL string"), // Unrecognised strings default to LOCAL
        Arguments.of("foo", ActionUtil.Scope.LOCAL, "Unrecognised string"), Arguments.of("", ActionUtil.Scope.LOCAL, "Empty string"), Arguments.of(null, ActionUtil.Scope.LOCAL, "Null input"));
    }

    /**
     * Provides the data set for the {@code stringToScope_additional} group.
     * These cases verify that surrounding whitespace or other characters
     * prevent a successful match and therefore result in {@code LOCAL}.
     */
    private static Stream<Arguments> stringToScopeAdditionalProvider() {
        return Stream.of(Arguments.of(" SYSTEM", ActionUtil.Scope.LOCAL, "Leading space"), Arguments.of("SYSTEM ", ActionUtil.Scope.LOCAL, "Trailing space"), Arguments.of("\tSYSTEM\t", ActionUtil.Scope.LOCAL, "Tabs surrounding"), Arguments.of("SYSTEM\n", ActionUtil.Scope.LOCAL, "Newline character"), Arguments.of("   ", ActionUtil.Scope.LOCAL, "Only whitespace"), Arguments.of("SYSTEMS", ActionUtil.Scope.LOCAL, "Superset of enum name"), Arguments.of("CoNtExT ", ActionUtil.Scope.LOCAL, "Trailing space on CONTEXT"), Arguments.of("  CoNtExT  ", ActionUtil.Scope.LOCAL, "Spaces on both sides of CONTEXT"), Arguments.of("123", ActionUtil.Scope.LOCAL, "Numeric string"), Arguments.of("sys tem", ActionUtil.Scope.LOCAL, "Internal whitespace"));
    }

    @Test
    void whenScopeStringIsSystem_thenReturnsSYSTEM() {
        // given
        String input = "SYSTEM";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.SYSTEM, result);
    }

    @Test
    void whenScopeStringIsContext_thenReturnsCONTEXT() {
        // given
        String input = "CONTEXT";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.CONTEXT, result);
    }

    @Test
    void whenScopeStringIsLocal_thenReturnsLOCAL() {
        // given
        String input = "LOCAL";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.LOCAL, result);
    }

    @Test
    void whenScopeStringIsUnknown_thenDefaultsToLOCAL() {
        // given
        String input = "someRandomValue";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.LOCAL, result);
    }

    @Test
    void scopeStringComparisonIsCaseInsensitive() {
        // given
        String[] variations = { "system", "SyStEm", "SYSTEM", "context", "CoNtExT", "CONTEXT", "local", "LoCaL", "LOCAL" };
        // when / then
        for (String s : variations) {
            ActionUtil.Scope expected;
            if (s.equalsIgnoreCase("system")) {
                expected = ActionUtil.Scope.SYSTEM;
            } else if (s.equalsIgnoreCase("context")) {
                expected = ActionUtil.Scope.CONTEXT;
            } else {
                expected = ActionUtil.Scope.LOCAL;
            }
            assertEquals(expected, ActionUtil.stringToScope(s), "Failed for input: " + s);
        }
    }

    @Test
    void whenScopeStringIsNull_thenThrowsNullPointerException() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ActionUtil.stringToScope(input));
    }

    @Test
    void whenScopeStringIsNull_thenReturnsLOCAL() {
        // given
        String input = null;
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.LOCAL, result, "A null argument should be treated as an unknown scope and map to LOCAL.");
    }

    @ParameterizedTest(name = "[{index}] {2}: \"{0}\" → {1}")
    @MethodSource("stringToScopeProvider")
    void stringToScope_variations(String input, ActionUtil.Scope expected, String description) {
        // when
        ActionUtil.Scope actual = ActionUtil.stringToScope(input);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}: \"{0}\" → {1}")
    @MethodSource("stringToScopeAdditionalProvider")
    void stringToScope_additionalVariations(String input, ActionUtil.Scope expected, String description) {
        // when
        ActionUtil.Scope actual = ActionUtil.stringToScope(input);
        // then
        assertEquals(expected, actual, description);
    }
}