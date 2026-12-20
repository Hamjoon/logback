package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IfModel_getCondition_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        ifModel = null;
    }

    @Test
    @DisplayName("getCondition() should return null when condition is not set")
    void getCondition_ReturnsNullByDefault() {
        // Given: a new IfModel with no condition set (handled by @BeforeEach)
        // When
        String actual = ifModel.getCondition();
        // Then
        assertNull(actual, "Condition should be null when not explicitly set");
    }

    @Test
    @DisplayName("getCondition() should return the value previously set via setCondition")
    void getCondition_ReturnsPreviouslySetValue() {
        // Given
        String expected = "someConditionExpression";
        ifModel.setCondition(expected);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertEquals(expected, actual, "Condition should match the value set via setCondition");
    }

    @Test
    @DisplayName("getCondition() should reflect the latest value after multiple setCondition calls")
    void getCondition_ReflectsLatestValueAfterMultipleSets() {
        // Given
        ifModel.setCondition("first");
        ifModel.setCondition("second");
        String expected = "third";
        ifModel.setCondition(expected);
        // When
        String actual = ifModel.getCondition();
        // Then
        assertEquals(expected, actual, "Condition should reflect the most recent value set");
    }

    /**
     * Parameterised test covering the basic contract of {@code setCondition}/{@code getCondition}.
     * <ul>
     *   <li>Setting a normal non‑null string.</li>
     *   <li>Setting an empty string.</li>
     *   <li>Over‑writing a previously set value.</li>
     * </ul>
     *
     * @param first   the first value to set (may be empty)
     * @param second  an optional second value to set; use {@code "null"} to indicate no second call
     * @param expected the value that {@code getCondition()} is expected to return
     */
    @ParameterizedTest(name = "[{index}] first=''{0}'', second=''{1}'' => expected=''{2}''")
    @CsvSource({ // simple set & get
    "'user.isActive', null, user.isActive", // empty string case
    "'', null, ''", // overwrite old value with new one
    "'old', newCondition, newCondition" })
    @DisplayName("getCondition() should return the value set via setCondition, handling empty and overwrite cases")
    void getCondition_VariousSetScenarios(String first, String second, String expected) {
        // Given: set the first condition value
        ifModel.setCondition(first);
        // When: optionally set a second value (if not the literal "null")
        if (second != null && !"null".equals(second)) {
            ifModel.setCondition(second);
        }
        // Then: getCondition() must reflect the expected value
        String actual = ifModel.getCondition();
        assertEquals(expected, actual, () -> String.format("After setCondition calls, expected condition='%s' but got='%s'", expected, actual));
    }
}