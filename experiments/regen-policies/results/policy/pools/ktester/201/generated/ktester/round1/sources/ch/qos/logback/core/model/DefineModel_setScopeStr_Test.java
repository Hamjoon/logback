package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefineModel_setScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        defineModel = null;
    }

    /**
     * Provides arguments for {@link #setScopeStr_standardAssignments(String, String, String)}.
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>Human‑readable description (used as the test name)</li>
     *   <li>Input value for {@code setScopeStr}</li>
     *   <li>Expected return value from {@code getScopeStr}</li>
     * </ul>
     */
    private static Stream<Arguments> standardAssignmentsProvider() {
        return Stream.of(// Standard assignments
        Arguments.of("Verify that a regular non‑empty string is stored correctly.", "application", "application"), Arguments.of("Check that an empty string is accepted and retrieved unchanged.", "", ""), Arguments.of("Ensure that passing null does not throw and the internal field becomes null.", null, null), Arguments.of("Validate that very long strings are stored without truncation or errors.", "aVeryLongScopeStringThatExceedsTypicalLengthsAndContainsMultipleSegments", "aVeryLongScopeStringThatExceedsTypicalLengthsAndContainsMultipleSegments"), Arguments.of("Confirm that strings containing special characters are handled correctly.", "scope_123!@#", "scope_123!@#"), // Whitespace handling
        Arguments.of("Verify that a string consisting solely of whitespace characters is stored and retrieved unchanged.", "   ", "   "), Arguments.of("Ensure that control characters such as tab, newline and carriage‑return are preserved.", "\t\n\r", "\t\n\r"));
    }

    /**
     * Provides arguments for {@link #setScopeStr_repeatedAssignments(String, String, String, String)}.
     */
    private static Stream<Arguments> repeatedAssignmentsProvider() {
        return Stream.of(Arguments.of("Test that a later call overwrites the previous value.", "first", "second", "second"), Arguments.of("Verify that a null assignment correctly clears the previously set non‑null value.", "initial", null, null));
    }

    @Test
    @DisplayName("setScopeStr should store the provided value and be retrievable via getScopeStr")
    void setScopeStr_storesValue() {
        // given
        String expected = "myScope";
        // when
        defineModel.setScopeStr(expected);
        // then
        assertEquals(expected, defineModel.getScopeStr(), "The scope string returned by getScopeStr should match the one set via setScopeStr");
    }

    @Test
    @DisplayName("setScopeStr should allow null values")
    void setScopeStr_allowsNull() {
        // given
        String expected = null;
        // when
        defineModel.setScopeStr(expected);
        // then
        assertNull(defineModel.getScopeStr(), "After setting a null scope string, getScopeStr should return null");
    }

    @Test
    @DisplayName("Multiple calls to setScopeStr should overwrite previous value")
    void setScopeStr_multipleCallsOverwrite() {
        // given
        String first = "firstScope";
        String second = "secondScope";
        // when
        defineModel.setScopeStr(first);
        defineModel.setScopeStr(second);
        // then
        assertEquals(second, defineModel.getScopeStr(), "The most recent call to setScopeStr should determine the stored value");
    }

    /**
     * Tests for single‑assignment scenarios (standard, empty, whitespace, special
     * characters, long strings, and null). The test data is supplied by
     * {@link #standardAssignmentsProvider()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardAssignmentsProvider")
    @DisplayName("Standard and whitespace assignments")
    void setScopeStr_standardAssignments(String description, String input, String expected) {
        // when
        defineModel.setScopeStr(input);
        // then
        assertEquals(expected, defineModel.getScopeStr(), () -> "Failed scenario: " + description);
    }

    /**
     * Tests for repeated assignments where the second call should overwrite the
     * first. Data is supplied by {@link #repeatedAssignmentsProvider()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("repeatedAssignmentsProvider")
    @DisplayName("Repeated assignments")
    void setScopeStr_repeatedAssignments(String description, String firstScopeStr, String secondScopeStr, String expected) {
        // first assignment
        defineModel.setScopeStr(firstScopeStr);
        // second assignment – should overwrite the first
        defineModel.setScopeStr(secondScopeStr);
        // verify final state
        assertEquals(expected, defineModel.getScopeStr(), () -> "Failed scenario: " + description);
    }
}