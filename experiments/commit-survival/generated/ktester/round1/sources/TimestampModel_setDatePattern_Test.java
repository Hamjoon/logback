package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class TimestampModel_setDatePattern_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance before each test to guarantee isolation.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector in larger suites.
        timestampModel = null;
    }

    /**
     * Supplies the data for {@link #testSetDatePatternSingleCall}.
     */
    private static Stream<Arguments> singleCallPatternProvider() {
        return Stream.of(// Standard non‑empty pattern
        Arguments.of("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm:ss", "Standard non‑empty pattern should be stored unchanged."), // Empty string
        Arguments.of("", "", "Empty string is a valid pattern and must be stored as‑is."), // Null value
        Arguments.of(null, null, "Method should accept null (no validation) and store it."), // Custom pattern – other fields are still default
        Arguments.of("customPattern", "customPattern", "Custom pattern must not affect other properties."), // Whitespace‑only pattern
        Arguments.of("   ", "   ", "Whitespace‑only pattern should be stored unchanged."), // Special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?", "Pattern containing special characters must be preserved verbatim."), // Unicode characters
        Arguments.of("年-月-日", "年-月-日", "Unicode characters in the pattern should be accepted and stored without alteration."), // Very long pattern (100 'a's)
        Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "Very long pattern should be stored without hidden length limits."));
    }

    /**
     * Supplies data for {@link #testSetDatePatternDoesNotTouchOtherFields}.
     */
    private static Stream<Arguments> preSetFieldsProvider() {
        return Stream.of(Arguments.of("myKey", "myScope", "myReference", "newPattern", "When other properties have non‑default values, setDatePattern must not alter them."));
    }

    @Test
    @DisplayName("setDatePattern should store the provided pattern")
    void testSetDatePatternStoresValue() {
        // given
        String expectedPattern = "yyyy-MM-dd HH:mm:ss";
        // when
        timestampModel.setDatePattern(expectedPattern);
        // then
        assertEquals(expectedPattern, timestampModel.getDatePattern(), "The date pattern returned by getDatePattern() should match the value set via setDatePattern()");
    }

    @Test
    @DisplayName("setDatePattern should accept null values")
    void testSetDatePatternAcceptsNull() {
        // given
        String expectedPattern = null;
        // when
        timestampModel.setDatePattern(expectedPattern);
        // then
        assertNull(timestampModel.getDatePattern(), "The date pattern should be null after setting a null value");
    }

    /**
     * Verifies that {@code setDatePattern} stores the supplied value unchanged
     * and does not touch any other fields (which should remain {@code null}
     * for a freshly created instance).
     *
     * @param inputPattern   value passed to {@code setDatePattern}
     * @param expectedPattern value expected from {@code getDatePattern}
     * @param description    short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("singleCallPatternProvider")
    void testSetDatePatternSingleCall(String inputPattern, String expectedPattern, String description) {
        // given – the model is freshly instantiated, so other fields are null
        // when
        timestampModel.setDatePattern(inputPattern);
        // then – datePattern must match, other fields must stay null
        assertEquals(expectedPattern, timestampModel.getDatePattern(), "Date pattern should be stored exactly as supplied");
        assertNull(timestampModel.getKey(), "Key must remain null after setting only datePattern");
        assertNull(timestampModel.getScopeStr(), "ScopeStr must remain null after setting only datePattern");
        assertNull(timestampModel.getTimeReference(), "TimeReference must remain null after setting only datePattern");
    }

    @Test
    @DisplayName("Successive calls overwrite previous value")
    void testSetDatePatternSuccessiveOverwrite() {
        // given
        String first = "firstPattern";
        String second = "secondPattern";
        // when
        timestampModel.setDatePattern(first);
        timestampModel.setDatePattern(second);
        // then
        assertEquals(second, timestampModel.getDatePattern(), "Second invocation must overwrite the first value");
        // other fields must still be null
        assertAll("Other fields unchanged after successive calls", () -> assertNull(timestampModel.getKey()), () -> assertNull(timestampModel.getScopeStr()), () -> assertNull(timestampModel.getTimeReference()));
    }

    @Test
    @DisplayName("Setting the same pattern twice is idempotent")
    void testSetDatePatternIdempotent() {
        // given
        String pattern = "repeatPattern";
        // when
        timestampModel.setDatePattern(pattern);
        timestampModel.setDatePattern(pattern);
        // then
        assertEquals(pattern, timestampModel.getDatePattern(), "Repeated setting of the same pattern must leave the value unchanged");
        // other fields must still be null
        assertAll("Other fields unchanged after idempotent calls", () -> assertNull(timestampModel.getKey()), () -> assertNull(timestampModel.getScopeStr()), () -> assertNull(timestampModel.getTimeReference()));
    }

    /**
     * Ensures that {@code setDatePattern} does not modify already set
     * {@code key}, {@code scopeStr} and {@code timeReference} values.
     *
     * @param key          initial key value
     * @param scopeStr     initial scopeStr value
     * @param timeRef      initial timeReference value
     * @param pattern      datePattern to set
     * @param description  description of the scenario
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("preSetFieldsProvider")
    void testSetDatePatternDoesNotTouchOtherFields(String key, String scopeStr, String timeRef, String pattern, String description) {
        // given – pre‑populate other fields
        timestampModel.setKey(key);
        timestampModel.setScopeStr(scopeStr);
        timestampModel.setTimeReference(timeRef);
        // when
        timestampModel.setDatePattern(pattern);
        // then – datePattern must be stored, other fields must stay as they were
        assertEquals(pattern, timestampModel.getDatePattern(), "Date pattern should be stored exactly as supplied");
        assertEquals(key, timestampModel.getKey(), "Key must remain unchanged after setting datePattern");
        assertEquals(scopeStr, timestampModel.getScopeStr(), "ScopeStr must remain unchanged after setting datePattern");
        assertEquals(timeRef, timestampModel.getTimeReference(), "TimeReference must remain unchanged after setting datePattern");
    }
}
