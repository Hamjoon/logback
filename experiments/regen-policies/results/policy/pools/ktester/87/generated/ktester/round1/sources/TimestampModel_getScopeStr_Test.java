package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getScopeStr_Test {

    private TimestampModel timestampModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (optional)
        timestampModel = null;
    }

    /**
     * Supplies pairs of (value to set, expected value returned by getter).
     */
    private static Stream<Arguments> scopeStrProvider() {
        return Stream.of(// empty string
        Arguments.of("", ""), // regular non‑empty string
        Arguments.of("global", "global"), // explicit null
        Arguments.of(null, null), // constant defined in the class
        Arguments.of(TimestampModel.CONTEXT_BIRTH, TimestampModel.CONTEXT_BIRTH));
    }

    @Test
    @DisplayName("getScopeStr() should return the value set via setScopeStr()")
    void testGetScopeStrReturnsSetValue() {
        // given
        String expectedScope = "myScope";
        timestampModel.setScopeStr(expectedScope);
        // when
        String actualScope = timestampModel.getScopeStr();
        // then
        assertEquals(expectedScope, actualScope, "The getter should return the exact value that was set");
    }

    @Test
    @DisplayName("getScopeStr() should return null when no value has been set")
    void testGetScopeStrReturnsNullWhenUnset() {
        // given: a newly constructed TimestampModel (no scope set)
        // when
        String actualScope = timestampModel.getScopeStr();
        // then
        assertNull(actualScope, "The getter should return null if the scope has not been initialized");
    }

    @ParameterizedTest(name = "setScopeStr({0}) → getScopeStr() should return {1}")
    @MethodSource("scopeStrProvider")
    @DisplayName("getScopeStr() returns the value that was set via setScopeStr()")
    void testGetScopeStr_WithVariousInputs(String valueToSet, String expected) {
        // given
        timestampModel.setScopeStr(valueToSet);
        // when
        String actual = timestampModel.getScopeStr();
        // then
        assertEquals(expected, actual, () -> "After setScopeStr(\"" + valueToSet + "\"), getScopeStr() must return " + (expected == null ? "null" : ("\"" + expected + "\"")));
    }

    @Test
    @DisplayName("getScopeStr() reflects the most recent setScopeStr() call")
    void testGetScopeStr_ReflectsLatestValue() {
        // given: set an initial value
        timestampModel.setScopeStr("first");
        // and then overwrite it
        timestampModel.setScopeStr("changed");
        // when
        String actual = timestampModel.getScopeStr();
        // then
        assertEquals("changed", actual, "The getter must return the value from the last setScopeStr() invocation");
    }
}