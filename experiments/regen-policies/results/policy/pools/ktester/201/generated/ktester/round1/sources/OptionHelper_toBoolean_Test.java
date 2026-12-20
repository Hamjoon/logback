package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_toBoolean_Test {

    /**
     * Provides all test cases extracted from the JSON description.
     *
     * @return a stream of arguments: value, default, expected, description
     */
    private static Stream<Arguments> toBooleanProvider() {
        return Stream.of(// Null handling
        Arguments.of(null, true, true, "When the input string is null the method should return the supplied default value (true)."), Arguments.of(null, false, false, "When the input string is null the method should return the supplied default value (false)."), // Whitespace + true
        Arguments.of(" true ", false, true, "String with leading/trailing spaces that equals \"true\" (case‑insensitive) should be parsed as true."), // Upper‑case FALSE
        Arguments.of("FALSE", true, false, "Upper‑case \"FALSE\" should be recognized as false regardless of the default."), // Unrecognised values – fallback to default
        Arguments.of("yes", true, true, "Unrecognised value should cause the method to fall back to the default (true)."), Arguments.of("yes", false, false, "Unrecognised value should cause the method to fall back to the default (false)."), // Whitespace‑only strings
        Arguments.of("   ", false, false, "String consisting only of spaces trims to an empty string, which is not \"true\" or \"false\"; method returns default (false)."), Arguments.of("", true, true, "Empty string after trimming is not a boolean literal; method returns the default (true)."), // Exact literals
        Arguments.of("true", false, true, "Exact literal \"true\" (lower‑case) should be parsed as true, ignoring the supplied default."), Arguments.of("false", true, false, "Exact literal \"false\" (lower‑case) should be parsed as false, ignoring the supplied default."), // Mixed‑case literals
        Arguments.of("TrUe", false, true, "Mixed‑case representation of \"true\" should be recognized case‑insensitively."), Arguments.of("fAlSe", true, false, "Mixed‑case representation of \"false\" should be recognized case‑insensitively."), // Newline / tab characters
        Arguments.of("\ntrue\t", false, true, "String containing newline and tab characters should be trimmed before comparison; result is true."), // Whitespace‑only (different default)
        Arguments.of("   ", true, true, "String consisting only of spaces trims to empty; method falls back to the default (true)."), Arguments.of("\t \n", false, false, "String containing only whitespace characters (tab, space, newline) trims to empty and returns the default (false)."), // Non‑boolean token that starts with a valid token
        Arguments.of("truex", false, false, "Non‑boolean literal that starts with a valid token should not be recognized; method returns the default (false)."), // Upper‑case YES (not recognised)
        Arguments.of("YES", false, false, "Upper‑case \"YES\" is not a recognized boolean literal; method falls back to the default (false)."), // Spaces around a non‑boolean literal
        Arguments.of("   yes   ", true, true, "String with surrounding spaces that is not a boolean literal should be trimmed and then cause fallback to the default (true)."));
    }

    @Test
    @DisplayName("null input returns the supplied default")
    void nullInputReturnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    @DisplayName("exact true/false strings are recognised (case‑insensitive)")
    void exactTrueFalseValues() {
        // true variants
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
        // false variants
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    @Test
    @DisplayName("values with surrounding whitespace are trimmed before evaluation")
    void valuesWithWhitespaceAreTrimmed() {
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertFalse(OptionHelper.toBoolean("\nfalse\t", true));
        // whitespace‑only strings are trimmed to empty and therefore fall back to the default
        assertFalse(OptionHelper.toBoolean("   ", false));
        assertTrue(OptionHelper.toBoolean("\t\r\n", true));
    }

    @Test
    @DisplayName("invalid strings fall back to the default value")
    void invalidValuesReturnDefault() {
        // non‑boolean literals
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("no", true));
        assertFalse(OptionHelper.toBoolean("1", false));
        assertTrue(OptionHelper.toBoolean("0", true));
        // mixed case but not exact true/false
        assertFalse(OptionHelper.toBoolean("Tru", false));
        assertTrue(OptionHelper.toBoolean("Fals", true));
    }

    @Test
    @DisplayName("empty string is treated as invalid and returns default")
    void emptyStringReturnsDefault() {
        assertFalse(OptionHelper.toBoolean("", false));
        assertTrue(OptionHelper.toBoolean("", true));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("toBooleanProvider")
    @DisplayName("parameterised verification of toBoolean against JSON test matrix")
    void toBooleanParameterized(String value, boolean dEfault, boolean expected, String description) {
        // The description is only used for the test name; the assertion checks the contract.
        assertEquals(expected, OptionHelper.toBoolean(value, dEfault), description);
    }
}
