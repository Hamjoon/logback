package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DefineModel_getScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps symmetry.
        defineModel = null;
    }

    @Test
    @DisplayName("getScopeStr() returns null when no scope has been set")
    void getScopeStr_returnsNullByDefault() {
        // Given: a freshly constructed DefineModel (setup in @BeforeEach)
        // When
        String actualScope = defineModel.getScopeStr();
        // Then
        assertNull(actualScope, "Scope string should be null before any value is set");
    }

    @Test
    @DisplayName("getScopeStr() returns the value set via setScopeStr")
    void getScopeStr_returnsValueSetBySetter() {
        // Given
        String valueToSet = "myScope";
        String expectedResult = "myScope";
        defineModel.setScopeStr(valueToSet);
        // When
        String actualScope = defineModel.getScopeStr();
        // Then
        assertEquals(expectedResult, actualScope, () -> "Getter should return the exact string that was set by the setter. Set value: " + valueToSet);
    }

    @Test
    @DisplayName("getScopeStr() handles empty string correctly")
    void getScopeStr_handlesEmptyString() {
        // Given
        String expectedScope = "";
        defineModel.setScopeStr(expectedScope);
        // When
        String actualScope = defineModel.getScopeStr();
        // Then
        assertEquals(expectedScope, actualScope, "Getter should correctly return an empty string when that is set");
    }

    @Test
    @DisplayName("getScopeStr() handles null assignment explicitly")
    void getScopeStr_handlesExplicitNullAssignment() {
        // Given
        defineModel.setScopeStr(null);
        // When
        String actualScope = defineModel.getScopeStr();
        // Then
        assertNull(actualScope, "Getter should return null when the setter is called with null");
    }
}
