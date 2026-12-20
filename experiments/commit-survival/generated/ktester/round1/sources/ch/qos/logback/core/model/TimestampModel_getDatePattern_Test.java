package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class TimestampModel_getDatePattern_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        timestampModel = null;
    }

    private static Stream<Arguments> provideNonNullPattern() {
        return Stream.of(arguments(List.of("yyyy-MM-dd HH:mm:ss"), "yyyy-MM-dd HH:mm:ss"));
    }

    private static Stream<Arguments> provideEmptyStringPattern() {
        return Stream.of(arguments(List.of(""), ""));
    }

    private static Stream<Arguments> provideResetToNull() {
        return Stream.of(arguments(List.of((String) null), null));
    }

    private static Stream<Arguments> provideMultipleUpdates() {
        return Stream.of(arguments(List.of("MM/dd/yyyy", "dd-MM-yyyy HH:mm"), "dd-MM-yyyy HH:mm"));
    }

    private static Stream<Arguments> provideWhitespacePattern() {
        return Stream.of(arguments(List.of("   "), "   "));
    }

    private static Stream<Arguments> provideSpecialCharactersPattern() {
        return Stream.of(arguments(List.of("yyyy-MM-dd'T'HH:mm:ss.SSSZ"), "yyyy-MM-dd'T'HH:mm:ss.SSSZ"));
    }

    private static Stream<Arguments> provideUnicodePattern() {
        return Stream.of(arguments(List.of("yyyy‑MM‑dd – 𝟚𝟘𝟚𝟞"), "yyyy‑MM‑dd – 𝟚𝟘𝟚𝟞"));
    }

    @Test
    @DisplayName("getDatePattern() returns null when no pattern has been set")
    void shouldReturnNullWhenPatternNotSet() {
        // Given: a freshly created TimestampModel (set up in @BeforeEach)
        // When
        String result = timestampModel.getDatePattern();
        // Then
        assertNull(result, "Expected datePattern to be null when it has not been set");
    }

    @Test
    @DisplayName("getDatePattern() returns the value that was set via setDatePattern()")
    void shouldReturnValueSetBySetter() {
        // Given
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        // When
        timestampModel.setDatePattern(expectedPattern);
        String actualPattern = timestampModel.getDatePattern();
        // Then
        assertEquals(expectedPattern, actualPattern, "Getter should return the same pattern that was supplied to the setter");
    }

    @Test
    @DisplayName("getDatePattern() returns null after explicitly setting null")
    void shouldReturnNullWhenExplicitlySetToNull() {
        // Given
        timestampModel.setDatePattern("somePattern");
        // When
        timestampModel.setDatePattern(null);
        String result = timestampModel.getDatePattern();
        // Then
        assertNull(result, "Getter should return null after the pattern has been set to null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set ''{0}'' → expect ''{1}''")
    @MethodSource("provideNonNullPattern")
    @DisplayName("After calling setDatePattern(String) the getter returns the exact value")
    void afterSettingNonNullPattern(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should return the pattern that was set");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set ''{0}'' → expect empty string")
    @MethodSource("provideEmptyStringPattern")
    @DisplayName("When the datePattern is set to an empty string, getter returns empty string")
    void afterSettingEmptyString(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should return an empty string when that is set");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set ''{0}'' then null → expect null")
    @MethodSource("provideResetToNull")
    @DisplayName("If setDatePattern(null) is invoked, getter must return null")
    void afterResettingToNull(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertNull(timestampModel.getDatePattern(), "Getter should return null after resetting to null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set ''{0}'' then ''{1}'' → expect ''{2}''")
    @MethodSource("provideMultipleUpdates")
    @DisplayName("Second call should overwrite the first and getter returns the most recent value")
    void afterMultipleUpdates(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should reflect the most recent pattern");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Other setters must not affect the stored datePattern")
    void unchangedByOtherSetters() {
        timestampModel.setDatePattern("yyyy/MM/dd");
        timestampModel.setKey("timestampKey");
        timestampModel.setScopeStr("global");
        timestampModel.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        assertEquals("yyyy/MM/dd", timestampModel.getDatePattern(), "Getter should still return the original datePattern after other setters");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set whitespace pattern → expect same whitespace")
    @MethodSource("provideWhitespacePattern")
    @DisplayName("A pattern consisting only of spaces is valid and should be returned unchanged")
    void whitespaceOnlyPattern(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should return the whitespace‑only pattern unchanged");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set special pattern → expect same")
    @MethodSource("provideSpecialCharactersPattern")
    @DisplayName("Pattern containing quotes and timezone specifier should be stored and returned exactly")
    void specialCharactersPattern(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should return the special character pattern unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Very long pattern (10,000 chars) should be returned unchanged")
    void veryLongPattern() {
        // generate a 10,000‑character string (e.g., repeating 'a')
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longPattern = sb.toString();
        timestampModel.setDatePattern(longPattern);
        assertEquals(longPattern, timestampModel.getDatePattern(), "Getter should return the very long pattern without truncation");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] set Unicode pattern → expect same")
    @MethodSource("provideUnicodePattern")
    @DisplayName("Unicode characters (en dash, superscript digits) should be stored and returned unchanged")
    void unicodePattern(List<String> inputs, String expected) {
        inputs.forEach(timestampModel::setDatePattern);
        assertEquals(expected, timestampModel.getDatePattern(), "Getter should return the Unicode pattern unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Resetting to empty string after a non‑null pattern should return empty string")
    void resetToEmptyAfterNonNull() {
        timestampModel.setDatePattern("yyyy-MM-dd HH:mm:ss");
        timestampModel.setDatePattern("");
        assertEquals("", timestampModel.getDatePattern(), "Getter should return empty string after resetting to empty");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Repeatedly setting the same pattern should not affect the stored value")
    void repeatedSamePattern() {
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setDatePattern("yyyy-MM-dd");
        assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "Getter should consistently return the repeatedly set same pattern");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Setting null after a non‑null pattern should return null")
    void setNullAfterNonNullPattern() {
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setDatePattern(null);
        assertNull(timestampModel.getDatePattern(), "Getter should return null after setting pattern to null");
    }
}
