package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

// Mockito not actually needed but kept from template
@ExtendWith(MockitoExtension.class)
class OptionHelper_toBoolean_Test {

    /**
     * Supplies the test data extracted from the JSON test cases.
     *
     * @return a stream of {@link Arguments} for the parameterised test
     */
    static Stream<Arguments> toBooleanProvider() {
        return Stream.of(// --- null handling -------------------------------------------------
        Arguments.of(null, true, true, "When the input string is null the method should return the supplied default value (true)."), Arguments.of(null, false, false, "When the input string is null the method should return the supplied default value (false)."), // --- true literals -------------------------------------------------
        Arguments.of("true", false, true, "Exact lower‑case \"true\" should be recognised (case‑insensitive) and return true, ignoring the default."), Arguments.of("TRUE", false, true, "Upper‑case \"TRUE\" should be recognised (case‑insensitive) and return true."), Arguments.of("  TrUe  ", false, true, "String with surrounding whitespace and mixed case should be trimmed and recognised as true."), // --- false literals ------------------------------------------------
        Arguments.of("false", true, false, "Exact lower‑case \"false\" should be recognised and return false, ignoring the default."), Arguments.of("FALSE", true, false, "Upper‑case \"FALSE\" should be recognised and return false."), Arguments.of("  FaLsE  ", true, false, "String with surrounding whitespace and mixed case should be trimmed and recognised as false."), // --- non‑boolean fall‑backs ----------------------------------------
        Arguments.of("yes", true, true, "Non‑boolean text should fall back to the default value (true)."), Arguments.of("no", false, false, "Non‑boolean text should fall back to the default value (false)."), // --- empty / whitespace only ---------------------------------------
        Arguments.of("", true, true, "Empty string (after trim) does not match true/false, so the default is returned."), Arguments.of("   ", false, false, "String consisting only of spaces is trimmed to empty and results in the default value."));
    }

    @Test
    void whenValueIsNull_thenReturnDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    void whenValueIsTrueLiteral_thenReturnTrueRegardlessOfDefault() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        // trimmed
        assertTrue(OptionHelper.toBoolean("  true  ", false));
    }

    @Test
    void whenValueIsFalseLiteral_thenReturnFalseRegardlessOfDefault() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        // trimmed
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));
    }

    @Test
    void whenValueIsNeitherTrueNorFalse_thenReturnDefault() {
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("no", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean("  something  ", true));
        assertFalse(OptionHelper.toBoolean("  something  ", false));
    }

    @Test
    void whenValueContainsLeadingAndTrailingSpaces_thenTrimBeforeEvaluation() {
        assertTrue(OptionHelper.toBoolean("   true   ", false));
        assertFalse(OptionHelper.toBoolean("   false   ", true));
        // After trimming the string is not a recognized boolean, so default is returned
        assertTrue(OptionHelper.toBoolean("   unknown   ", true));
        assertFalse(OptionHelper.toBoolean("   unknown   ", false));
    }

    @Test
    void caseInsensitivityIsHandledCorrectly() {
        assertTrue(OptionHelper.toBoolean("TrUe", false));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
    }

    /**
     * Parameterised test that covers every case from the JSON definition.
     *
     * @param value       the input string (may be {@code null})
     * @param dEfault     the default value supplied to the method
     * @param expected    the expected boolean result
     * @param description a human‑readable description used as the test name
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("toBooleanProvider")
    void toBoolean_shouldRespectInputAndDefault(String value, boolean dEfault, boolean expected, String description) {
        // Act
        boolean actual = OptionHelper.toBoolean(value, dEfault);
        // Assert
        assertEquals(expected, actual, () -> "Failed for case: " + description);
    }
}
