package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getScopeStr_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the GC in long test suites.
        timestampModel = null;
    }

    /**
     * Supplies the different input values for {@link #testGetScopeStrVarious}.
     * The first entry (`null`) represents the situation where the setter has
     * never been called.
     */
    private static Stream<String> scopeStringProvider() {
        return Stream.of(// never set → should be null
        null, // regular non‑null string
        "global", // empty string
        "", // whitespace‑only string
        "   ", // special characters
        "!@#$$%^&*()");
    }

    @Test
    @DisplayName("getScopeStr() returns the value set via setScopeStr()")
    void testGetScopeStrReturnsSetValue() {
        // GIVEN
        String expectedScope = "myScope";
        timestampModel.setScopeStr(expectedScope);
        // WHEN
        String actualScope = timestampModel.getScopeStr();
        // THEN
        assertEquals(expectedScope, actualScope, "The getter should return the exact value that was set.");
    }

    @Test
    @DisplayName("getScopeStr() returns null when no scope has been set")
    void testGetScopeStrWhenNotSetReturnsNull() {
        // GIVEN
        // No call to setScopeStr – the field remains its default value (null).
        // WHEN
        String actualScope = timestampModel.getScopeStr();
        // THEN
        assertNull(actualScope, "The getter should return null when the scope string has not been initialized.");
    }

    /**
     * Parameterized test covering the typical and edge values for the
     * {@code scopeStr} property.  When {@code expected} is {@code null}
     * the setter is *not* invoked, mimicking a freshly‑instantiated
     * object.  For all other values the setter is called before the getter.
     */
    @ParameterizedTest(name = "scopeStr = {0}")
    @MethodSource("scopeStringProvider")
    @DisplayName("getScopeStr() returns the value set via setScopeStr() (or null if never set)")
    void testGetScopeStrVarious(String expected) {
        // GIVEN – set the value only when it is non‑null
        if (expected != null) {
            timestampModel.setScopeStr(expected);
        }
        // WHEN
        String actual = timestampModel.getScopeStr();
        // THEN
        assertEquals(expected, actual, () -> "Expected getter to return " + (expected == null ? "null" : "'" + expected + "'"));
    }

    /**
     * Explicitly setting {@code null} via the setter must result in the
     * getter returning {@code null}.
     */
    @Test
    @DisplayName("Explicitly setting null results in getScopeStr() returning null")
    void testGetScopeStrExplicitNull() {
        // GIVEN
        timestampModel.setScopeStr(null);
        // WHEN
        String actual = timestampModel.getScopeStr();
        // THEN
        assertNull(actual, "Getter should return null after the setter has been called with null.");
    }

    /**
     * When the setter is called multiple times, the last value wins.
     */
    @Test
    @DisplayName("The last call to setScopeStr() determines the value returned by getScopeStr()")
    void testGetScopeStrSetTwice() {
        // GIVEN
        timestampModel.setScopeStr("first");
        timestampModel.setScopeStr("second");
        // WHEN
        String actual = timestampModel.getScopeStr();
        // THEN
        assertEquals("second", actual, "Getter should return the most recently set value.");
    }
}
