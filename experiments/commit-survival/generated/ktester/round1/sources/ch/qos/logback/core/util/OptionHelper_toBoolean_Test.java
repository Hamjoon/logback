package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@DisplayName("OptionHelper.toBoolean(...) unit tests")
class OptionHelper_toBoolean_Test {

    /**
     * Supplies the arguments for the branch‑coverage test.
     */
    static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// null inputs
        Arguments.of(null, true, true), Arguments.of(null, false, false), // recognised true values (case‑insensitive, trimmed)
        Arguments.of("true", false, true), Arguments.of("TrUe", false, true), // recognised false values (case‑insensitive, trimmed)
        Arguments.of(" false ", true, false), Arguments.of("FaLsE", true, false), // non‑boolean texts → default is returned
        Arguments.of("yes", true, true), Arguments.of("no", false, false), // empty string after trimming → default is returned
        Arguments.of("", true, true), // whitespace‑only string → default is returned
        Arguments.of("   ", false, false));
    }

    /**
     * Supplies the arguments for the additional‑edge‑cases test.
     */
    static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// leading and trailing spaces
        Arguments.of("  true  ", false, true), // upper‑case variants
        Arguments.of("TRUE", false, true), Arguments.of("FALSE", true, false), // newline / carriage‑return characters are trimmed
        Arguments.of("\nfalse\r", true, false), // strings that look like true/false but are not exact
        Arguments.of("truee", false, false), Arguments.of("falsey", true, true), // numeric strings are not recognised as booleans
        Arguments.of("1", true, true), Arguments.of("0", false, false), // multiple words – not a match
        Arguments.of("true false", true, true), // tab + spaces only → trimmed to empty → default
        Arguments.of("\t  ", false, false));
    }

    @Test
    @DisplayName("null input should return the supplied default")
    void toBoolean_nullReturnsDefault() {
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }

    @Test
    @DisplayName("String \"true\" (any case, with surrounding whitespace) should return true")
    void toBoolean_trueVariantsReturnTrue() {
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertTrue(OptionHelper.toBoolean("\tTrUe\n", false));
    }

    @Test
    @DisplayName("String \"false\" (any case, with surrounding whitespace) should return false")
    void toBoolean_falseVariantsReturnFalse() {
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("  false  ", true));
        assertFalse(OptionHelper.toBoolean("\nFaLsE\t", true));
    }

    @Test
    @DisplayName("Unrecognised values should return the supplied default")
    void toBoolean_unrecognisedValuesReturnDefault() {
        // default = true
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertTrue(OptionHelper.toBoolean("no", true));
        assertTrue(OptionHelper.toBoolean("1", true));
        assertTrue(OptionHelper.toBoolean("randomString", true));
        // default = false
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertFalse(OptionHelper.toBoolean("0", false));
        assertFalse(OptionHelper.toBoolean("another", false));
    }

    @Test
    @DisplayName("Whitespace‑only string should be treated as unrecognised and return default")
    void toBoolean_whitespaceOnlyReturnsDefault() {
        assertTrue(OptionHelper.toBoolean("   ", true));
        assertFalse(OptionHelper.toBoolean("\t\n", false));
    }

    /**
     * Covers the basic branches of {@code toBoolean}:
     * <ul>
     *   <li>null input → returns the supplied default</li>
     *   <li>exact &quot;true&quot; / &quot;false&quot; (any case, trimmed)</li>
     *   <li>unrecognised strings → fallback to default</li>
     *   <li>empty or whitespace‑only strings → fallback to default</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] value={0}, default={1} ⇒ expected={2}")
    @MethodSource("branchCoverageProvider")
    @DisplayName("OptionHelper.toBoolean(String, boolean) – branch coverage")
    void toBoolean_branchCoverage(String value, boolean defaultVal, boolean expected) {
        assertEquals(expected, OptionHelper.toBoolean(value, defaultVal));
    }

    /**
     * Tests a broader set of edge conditions, such as leading/trailing
     * whitespace, newline characters, strings that merely start with
     * &quot;true&quot; or &quot;false&quot;, numeric strings, and mixed
     * whitespace.
     */
    @ParameterizedTest(name = "[{index}] value={0}, default={1} ⇒ expected={2}")
    @MethodSource("additionalEdgeCasesProvider")
    @DisplayName("OptionHelper.toBoolean(String, boolean) – additional edge cases")
    void toBoolean_additionalEdgeCases(String value, boolean defaultVal, boolean expected) {
        assertEquals(expected, OptionHelper.toBoolean(value, defaultVal));
    }
}
