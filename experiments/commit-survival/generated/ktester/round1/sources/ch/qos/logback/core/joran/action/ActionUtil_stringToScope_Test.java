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
     * Parameter source that mirrors the JSON test cases.
     *
     * @return a stream of arguments: input string, expected {@link ActionUtil.Scope}
     *         (or {@code null} when an exception is expected), expected exception
     *         type (or {@code null} when a normal result is expected), and a
     *         human‑readable description.
     */
    static Stream<Arguments> stringToScopeProvider() {
        return Stream.of(// Positive matches for SYSTEM
        Arguments.of("SYSTEM", ActionUtil.Scope.SYSTEM, null, "Exact upper‑case match should return Scope.SYSTEM"), Arguments.of("system", ActionUtil.Scope.SYSTEM, null, "Lower‑case input should be matched case‑insensitively and return Scope.SYSTEM"), Arguments.of("SyStEm", ActionUtil.Scope.SYSTEM, null, "Mixed‑case input should still be recognised as Scope.SYSTEM"), // Positive matches for CONTEXT
        Arguments.of("CONTEXT", ActionUtil.Scope.CONTEXT, null, "Exact upper‑case match should return Scope.CONTEXT"), Arguments.of("context", ActionUtil.Scope.CONTEXT, null, "Lower‑case input should be matched case‑insensitively and return Scope.CONTEXT"), Arguments.of("CoNtExT", ActionUtil.Scope.CONTEXT, null, "Mixed‑case input should still be recognised as Scope.CONTEXT"), // Fallback to LOCAL for everything else
        Arguments.of("LOCAL", ActionUtil.Scope.LOCAL, null, "String that does not match SYSTEM or CONTEXT should fall back to Scope.LOCAL"), Arguments.of("randomValue", ActionUtil.Scope.LOCAL, null, "Any unrelated string should result in Scope.LOCAL"), Arguments.of("", ActionUtil.Scope.LOCAL, null, "Empty string does not match SYSTEM or CONTEXT and should fall back to Scope.LOCAL"), Arguments.of("   ", ActionUtil.Scope.LOCAL, null, "String containing only whitespace should be treated as non‑matching and return Scope.LOCAL"), Arguments.of(" system ", ActionUtil.Scope.LOCAL, null, "Leading/trailing spaces prevent equalsIgnoreCase match; method should return Scope.LOCAL"), Arguments.of("SYSTEM\n", ActionUtil.Scope.LOCAL, null, "String with a newline character is not equalIgnoreCase to \"SYSTEM\" and should yield Scope.LOCAL"), Arguments.of("systemic", ActionUtil.Scope.LOCAL, null, "A string that merely starts with \"system\" should not be recognised as Scope.SYSTEM"), Arguments.of("CoNtExTual", ActionUtil.Scope.LOCAL, null, "A longer word containing \"context\" should not be matched and should return Scope.LOCAL"), Arguments.of("12345", ActionUtil.Scope.LOCAL, null, "Numeric string has no semantic meaning for scope and should result in Scope.LOCAL"), Arguments.of("LoCaL", ActionUtil.Scope.LOCAL, null, "Mixed‑case \"LOCAL\" still maps to Scope.LOCAL (fallback path is exercised)"), // Null input – expect NPE
        Arguments.of(null, null, NullPointerException.class, "Passing null triggers a NullPointerException because equalsIgnoreCase is invoked on a null argument"));
    }

    @Test
    @DisplayName("stringToScope returns SYSTEM for case‑insensitive 'system'")
    void shouldReturnSystemWhenScopeStringIsSystem() {
        // given
        String input = "system";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.SYSTEM, result, "The method should map any case‑insensitive 'system' to Scope.SYSTEM");
    }

    @Test
    @DisplayName("stringToScope returns CONTEXT for case‑insensitive 'context'")
    void shouldReturnContextWhenScopeStringIsContext() {
        // given
        String input = "CoNtExT";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.CONTEXT, result, "The method should map any case‑insensitive 'context' to Scope.CONTEXT");
    }

    @Test
    @DisplayName("stringToScope returns LOCAL for unknown scope strings")
    void shouldReturnLocalForUnknownScopeString() {
        // given
        String input = "fooBar";
        // when
        ActionUtil.Scope result = ActionUtil.stringToScope(input);
        // then
        assertEquals(ActionUtil.Scope.LOCAL, result, "Any unrecognised scope string should default to Scope.LOCAL");
    }

    @Test
    @DisplayName("stringToScope returns LOCAL for null input (expect NPE)")
    void shouldThrowNPEWhenScopeStringIsNull() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ActionUtil.stringToScope(input), "Passing null should result in a NullPointerException");
    }

    /**
     * Executes the {@link ActionUtil#stringToScope(String)} method for each
     * argument supplied by {@link #stringToScopeProvider()}.
     *
     * @param input            the string passed to {@code stringToScope}
     * @param expectedScope    the expected enum value (null when an exception is expected)
     * @param expectedException the expected exception class (null when a normal result is expected)
     * @param description      a short description used as the assertion message
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("stringToScopeProvider")
    void stringToScope_behaviour(String input, ActionUtil.Scope expectedScope, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Exception‑expecting case (currently only the null‑argument scenario)
            assertThrows(expectedException, () -> ActionUtil.stringToScope(input), description);
        } else {
            // Normal execution – verify the returned enum matches expectation
            ActionUtil.Scope actual = ActionUtil.stringToScope(input);
            assertEquals(expectedScope, actual, description);
        }
    }
}