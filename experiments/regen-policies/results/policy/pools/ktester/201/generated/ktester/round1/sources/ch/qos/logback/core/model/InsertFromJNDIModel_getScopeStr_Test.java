package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Method;

class InsertFromJNDIModel_getScopeStr_Test {

    /**
     * Instance of the class under test.
     */
    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; helps the GC and makes the test intent explicit.
        model = null;
    }

    @Test
    @DisplayName("getScopeStr() returns null when no value has been set")
    void getScopeStr_returnsNullByDefault() {
        // Given: a freshly constructed InsertFromJNDIModel (no scope set)
        // When
        String result = model.getScopeStr();
        // Then
        assertNull(result, "Expected scopeStr to be null before any setter call");
    }

    @Test
    @DisplayName("getScopeStr() returns the value previously set via setScopeStr")
    void getScopeStr_returnsValueSetBySetter() {
        // Given
        String expectedScope = "java:comp/env/jdbc/MyDataSource";
        model.setScopeStr(expectedScope);
        // When
        String actualScope = model.getScopeStr();
        // Then
        assertEquals(expectedScope, actualScope, "getScopeStr() should return the exact value supplied to setScopeStr()");
    }

    @Test
    @DisplayName("getScopeStr() reflects the latest value after multiple setScopeStr calls")
    void getScopeStr_reflectsLatestValueAfterMultipleSets() {
        // Given
        model.setScopeStr("firstValue");
        // overwrite
        model.setScopeStr("secondValue");
        // When
        String actualScope = model.getScopeStr();
        // Then
        assertEquals("secondValue", actualScope, "getScopeStr() should return the most recently set value");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr(\"{0}\") → getScopeStr() = \"{0}\"")
    @CsvSource({ // regular non‑empty string
    "'myScope'", // empty string
    "''", // whitespace only (two spaces)
    "'  '", // special characters
    "'!@#$%^&*()'", // 100‑character long string of 'a'
    "'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'" })
    @DisplayName("getScopeStr() returns the exact value supplied to setScopeStr()")
    void getScopeStr_returnsExactValue(String expected) {
        // Given
        model.setScopeStr(expected);
        // When
        String actual = model.getScopeStr();
        // Then
        assertEquals(expected, actual, () -> "getScopeStr() should return the exact value that was set via setScopeStr()");
    }

    @Test
    @DisplayName("mirror() copies scopeStr from source model to target model")
    void mirror_copiesScopeStrFromSource() throws Exception {
        // Prepare a source model with a known scopeStr
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        source.setScopeStr("mirroredScope");
        // Use reflection to invoke the protected mirror method on the target instance
        Method mirrorMethod = InsertFromJNDIModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(model, source);
        // Verify that the target now reports the mirrored value
        assertEquals("mirroredScope", model.getScopeStr(), "After mirror, target's scopeStr should equal source's scopeStr");
    }
}
