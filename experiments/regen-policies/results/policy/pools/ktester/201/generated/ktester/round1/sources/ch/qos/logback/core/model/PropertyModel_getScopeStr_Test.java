package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyModel_getScopeStr_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental reuse occurs.
        propertyModel = null;
    }

    private static Stream<Arguments> provideScopeStrValues() {
        return Stream.of(// regular non‑null value
        Arguments.of("global", "global"), // empty string should be preserved
        Arguments.of("", ""), // explicit null assignment
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getScopeStr returns the value set by setScopeStr")
    void testGetScopeStrReturnsSetValue() {
        // GIVEN
        String expectedScope = "local";
        propertyModel.setScopeStr(expectedScope);
        // WHEN
        String actualScope = propertyModel.getScopeStr();
        // THEN
        assertEquals(expectedScope, actualScope, "The getter should return the same value that was set via setScopeStr");
    }

    @Test
    @DisplayName("getScopeStr returns null when no scope has been set")
    void testGetScopeStrReturnsNullWhenUnset() {
        // GIVEN
        // No call to setScopeStr – the internal field is untouched.
        // WHEN
        String actualScope = propertyModel.getScopeStr();
        // THEN
        assertNull(actualScope, "The getter should return null when the scope has not been initialized");
    }

    /**
     * Parameterized test that covers:
     * <ul>
     *   <li>setting a regular non‑null value ("global")</li>
     *   <li>setting an empty string ("")</li>
     *   <li>explicitly setting null</li>
     * </ul>
     *
     * @param setValue   the value passed to {@link PropertyModel#setScopeStr(String)}
     * @param expected   the expected result from {@link PropertyModel#getScopeStr()}
     */
    @ParameterizedTest(name = "setScopeStr({0}) → getScopeStr() == {1}")
    @MethodSource("provideScopeStrValues")
    @DisplayName("getScopeStr returns the value that was set via setScopeStr")
    void testGetScopeStrAfterSet(String setValue, String expected) {
        // GIVEN
        propertyModel.setScopeStr(setValue);
        // WHEN
        String actual = propertyModel.getScopeStr();
        // THEN
        assertEquals(expected, actual, () -> "After setScopeStr(\"" + setValue + "\") the getter should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }

    @Test
    @DisplayName("getScopeStr returns null after resetting a previously set value")
    void testGetScopeStrReturnsNullAfterReset() {
        // GIVEN
        // first set a non‑null value
        propertyModel.setScopeStr("temp");
        assertEquals("temp", propertyModel.getScopeStr(), "Pre‑condition: getter should return the value that was just set");
        // WHEN – reset to null
        propertyModel.setScopeStr(null);
        // THEN
        assertNull(propertyModel.getScopeStr(), "After resetting the scopeStr to null, the getter must return null");
    }
}
