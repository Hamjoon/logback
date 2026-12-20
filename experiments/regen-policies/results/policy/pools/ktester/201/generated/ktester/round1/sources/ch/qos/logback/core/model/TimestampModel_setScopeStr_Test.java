package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class TimestampModel_setScopeStr_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test suites.
        timestampModel = null;
    }

    /**
     * Supplies the strings for the above parameterized test.
     */
    static Stream<String> provideScopeStrings() {
        return Stream.of(// empty string
        "", // whitespace only
        "   ", // alphanumeric with dash
        "scope-123", // Unicode characters (Chinese)
        "特殊字符", // special symbols
        "!@#$%^&*()", // long string (1024 chars)
        "a".repeat(1024));
    }

    @Test
    @DisplayName("setScopeStr stores the provided non‑null value")
    void shouldStoreProvidedScopeString() {
        // given
        String expectedScope = "myScope";
        // when
        timestampModel.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, timestampModel.getScopeStr(), "The scope string should be stored unchanged");
    }

    @Test
    @DisplayName("setScopeStr stores null when null is passed")
    void shouldAcceptNullScopeString() {
        // given
        String expectedScope = null;
        // when
        timestampModel.setScopeStr(expectedScope);
        // then
        assertNull(timestampModel.getScopeStr(), "The scope string should be null after setting null");
    }

    @Test
    @DisplayName("setScopeStr does not affect other properties")
    void shouldNotAlterOtherProperties() {
        // given
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setKey("timestampKey");
        timestampModel.setTimeReference("UTC");
        String newScope = "newScope";
        // when
        timestampModel.setScopeStr(newScope);
        // then
        assertEquals("yyyy-MM-dd", timestampModel.getDatePattern(), "Date pattern must remain unchanged");
        assertEquals("timestampKey", timestampModel.getKey(), "Key must remain unchanged");
        assertEquals("UTC", timestampModel.getTimeReference(), "Time reference must remain unchanged");
        assertEquals(newScope, timestampModel.getScopeStr(), "Scope string should be updated");
    }

    /**
     * Parameterized test that verifies {@code setScopeStr} correctly stores
     * a variety of valid string values, including empty strings,
     * whitespace, Unicode characters and very long strings.
     */
//     @ParameterizedTest(name = "setScopeStr stores \"{0}\"")
//     @ValueSource(strings = { // empty string
//     // whitespace only
//     // alphanumeric with dash
//     "", // Unicode characters (Chinese)
//     "   ", // special symbols
//     "scope-123", // long string (1024 chars)
//     "特殊字符", "!@#$%^&*()", "a".repeat(1024) })
//     @DisplayName("setScopeStr stores various non‑null strings")
//     void shouldStoreVariousNonNullScopeStrings(String input) {
//         // when
//         timestampModel.setScopeStr(input);
//         // then
//         assertEquals(input, timestampModel.getScopeStr(), () -> "Expected scopeStr to be stored exactly as provided: \"" + input + "\"");
//     }

    /**
     * Separate test for {@code null} using {@code @NullSource} because
     * {@code @ValueSource} cannot provide {@code null} values.
     */
    @ParameterizedTest
    @NullSource
    @DisplayName("setScopeStr stores null when null is supplied via parameterized test")
    void shouldStoreNullScopeStringViaParameterizedTest(String input) {
        // when
        timestampModel.setScopeStr(input);
        // then
        assertNull(timestampModel.getScopeStr(), "Expected scopeStr to be null after setting null via parameterized test");
    }

    /**
     * Verify that calling {@code setScopeStr} multiple times updates the value
     * each time and does not accumulate previous values.
     */
    @Test
    @DisplayName("setScopeStr updates the value on subsequent calls")
    void shouldUpdateScopeStringOnSubsequentCalls() {
        // first assignment
        timestampModel.setScopeStr("first");
        assertEquals("first", timestampModel.getScopeStr(), "First assignment should be stored");
        // second assignment
        timestampModel.setScopeStr("second");
        assertEquals("second", timestampModel.getScopeStr(), "Second assignment should replace the first");
        // third assignment with null
        timestampModel.setScopeStr(null);
        assertNull(timestampModel.getScopeStr(), "Setting null should clear the stored scope string");
    }
}