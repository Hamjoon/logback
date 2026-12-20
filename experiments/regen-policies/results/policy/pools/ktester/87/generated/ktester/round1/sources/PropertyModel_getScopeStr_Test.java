package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyModel_getScopeStr_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // PropertyModel has a no‑arg constructor inherited from NamedModel.
        // We can safely instantiate it directly.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps symmetry.
        propertyModel = null;
    }

    /**
     * Supplies the different sequences of {@code setScopeStr} calls together
     * with the expected final result of {@code getScopeStr()}.
     */
    private static Stream<Arguments> provideScopeStrings() {
        return Stream.of(// Single normal assignment
        Arguments.of(new String[] { "global" }, "global"), // Single empty string assignment
        Arguments.of(new String[] { "" }, ""), // Explicit null assignment
        Arguments.of(new String[] { null }, null), // Multiple assignments – the last one should win
        Arguments.of(new String[] { "request", "session" }, "session"));
    }

    @Test
    @DisplayName("getScopeStr() returns null when scope is not set")
    void shouldReturnNullWhenScopeNotSet() {
        // Given – a freshly created PropertyModel (no scope assigned)
        // When
        String actualScope = propertyModel.getScopeStr();
        // Then
        assertNull(actualScope, "Expected scope to be null when not set");
    }

    @Test
    @DisplayName("getScopeStr() returns the value previously set via setScopeStr")
    void shouldReturnSetScopeString() {
        // Given
        String expectedScope = "LOCAL";
        propertyModel.setScopeStr(expectedScope);
        // When
        String actualScope = propertyModel.getScopeStr();
        // Then
        assertEquals(expectedScope, actualScope, "Getter should return the same string that was set via the setter");
    }

    @Test
    @DisplayName("getScopeStr() correctly returns an empty string if set")
    void shouldReturnEmptyStringWhenSetToEmpty() {
        // Given
        String expectedScope = "";
        propertyModel.setScopeStr(expectedScope);
        // When
        String actualScope = propertyModel.getScopeStr();
        // Then
        assertEquals(expectedScope, actualScope, "Getter should return an empty string when that is the value set");
    }

    /**
     * Parameterized test that covers:
     * <ul>
     *   <li>setting a normal string ("global")</li>
     *   <li>setting an empty string ("")</li>
     *   <li>setting null</li>
     *   <li>setting the value multiple times (last assignment wins)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => setValues={0}, expected={1}")
    @MethodSource("provideScopeStrings")
    @DisplayName("getScopeStr() returns the last value set via setScopeStr")
    void shouldReturnExpectedScopeAfterSetting(String[] setValues, String expected) {
        // Given – a fresh PropertyModel (already created in @BeforeEach)
        // When – apply each value in the supplied array sequentially
        for (String v : setValues) {
            propertyModel.setScopeStr(v);
        }
        // Then – the getter must reflect the last assigned value (or null if never set)
        String actual = propertyModel.getScopeStr();
        assertEquals(expected, actual, () -> "After setting values " + java.util.Arrays.toString(setValues) + " the expected scope is '" + expected + "'");
    }
}
