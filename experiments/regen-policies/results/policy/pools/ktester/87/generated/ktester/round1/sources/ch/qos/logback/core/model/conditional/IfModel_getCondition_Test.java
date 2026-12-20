package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModel_getCondition_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference (not strictly required but keeps the pattern)
        ifModel = null;
    }

    /**
     * Provides a stream of test data: each element is an array where
     *   [0] = condition to set,
     *   [1] = expected result from getCondition(),
     *   [2] = description (used only for readability in the test name).
     */
    private static Stream<Arguments> conditionProvider() {
        // 1000‑character string
        String longString = "a".repeat(1000);
        return Stream.of(Arguments.of("", "", "empty string"), Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   ", "preserve whitespace"), Arguments.of("特殊字符!@#$%^&*()_+|~=`{}[]:\";'<>?,./", "特殊字符!@#$%^&*()_+|~=`{}[]:\";'<>?,./", "unicode and symbols"), Arguments.of(longString, longString, "very long string (1000 chars)"));
    }

    @Test
    @DisplayName("getCondition() should return null when no condition has been set")
    void getCondition_ReturnsNull_ByDefault() {
        // Given – a newly constructed IfModel (handled in @BeforeEach)
        // When
        String actual = ifModel.getCondition();
        // Then
        assertNull(actual, "Condition should be null for a newly created IfModel");
    }

    @Test
    @DisplayName("getCondition() should return the value previously set via setCondition(String)")
    void getCondition_ReturnsValue_AfterSetCondition() {
        // Given
        String expected = "someConditionExpression";
        ifModel.setCondition(expected);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertEquals(expected, actual, "Condition returned by getCondition() must match the value set by setCondition()");
    }

    @Test
    @DisplayName("getCondition() should reflect a change when setCondition is called multiple times")
    void getCondition_ReflectsLatestSetCondition() {
        // Given
        String first = "firstCondition";
        String second = "secondCondition";
        ifModel.setCondition(first);
        // Change the condition
        ifModel.setCondition(second);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertEquals(second, actual, "Condition should reflect the most recent value set");
    }

    @Test
    @DisplayName("getCondition() should return null after setting condition to null")
    void getCondition_ReturnsNull_AfterSettingNull() {
        // Given
        ifModel.setCondition("temporary");
        // Now set it back to null
        ifModel.setCondition(null);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertNull(actual, "Condition should be null after explicitly setting it to null");
    }

    @ParameterizedTest(name = "getCondition() should return \"{2}\"")
    @MethodSource("conditionProvider")
    @DisplayName("getCondition() returns the exact string that was set")
    void getCondition_ReturnsExactString(String toSet, String expected, String description) {
        // Given
        ifModel.setCondition(toSet);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertEquals(expected, actual, () -> "Condition should be exactly the string set for case: " + description);
    }

    @Test
    @DisplayName("Changing branch state does not affect the stored condition")
    void getCondition_Unchanged_AfterBranchStateChange() {
        // Given a condition
        String expected = "conditionAfterBranchStateChange";
        ifModel.setCondition(expected);
        // When we change the branch state (using the boolean overload)
        ifModel.setBranchState(true);
        // Then the condition remains the same
        assertEquals(expected, ifModel.getCondition(), "Condition should remain unchanged after setBranchState(boolean)");
    }

    @Test
    @DisplayName("Calling resetBranchState() does not modify the stored condition")
    void getCondition_Unchanged_AfterResetBranchState() {
        // Given a condition
        String expected = "conditionAfterResetBranchState";
        ifModel.setCondition(expected);
        // When we reset the branch state
        ifModel.resetBranchState();
        // Then the condition is still the same
        assertEquals(expected, ifModel.getCondition(), "Condition should remain unchanged after resetBranchState()");
    }
}