package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefineModel_setScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        defineModel = null;
    }

    /**
     * Provides a stream of arguments representing the different input scenarios for
     * {@link DefineModel#setScopeStr(String)}.
     *
     * @return a {@link Stream} of {@link Arguments} where each argument consists of:
     *         <ul>
     *           <li>the value to pass to {@code setScopeStr}</li>
     *           <li>a human‑readable description used as the test's display name</li>
     *         </ul>
     */
    private static Stream<Arguments> scopeStrProvider() {
        String longString = "a very long string that exceeds typical lengths to test memory handling and ensure no truncation occurs";
        return Stream.of(Arguments.of("application", "Typical case: regular non‑empty string"), Arguments.of("", "Edge case: empty string"), Arguments.of(null, "Null handling: null value"), Arguments.of(longString, "Stress case: very long string"));
    }

    @Test
    @DisplayName("setScopeStr should store the provided non‑null string")
    void setScopeStr_storesNonNullValue() {
        // given
        String expected = "myScope";
        // when
        defineModel.setScopeStr(expected);
        // then
        assertEquals(expected, defineModel.getScopeStr(), "The scope string returned by getScopeStr() should match the value set via setScopeStr()");
    }

    @Test
    @DisplayName("setScopeStr should accept null values")
    void setScopeStr_allowsNull() {
        // given
        String expected = null;
        // when
        defineModel.setScopeStr(expected);
        // then
        assertNull(defineModel.getScopeStr(), "When null is passed to setScopeStr(), getScopeStr() should return null");
    }

    @Test
    @DisplayName("Repeated calls to setScopeStr should overwrite previous value")
    void setScopeStr_overwritesPreviousValue() {
        // given
        String first = "firstScope";
        String second = "secondScope";
        // when
        defineModel.setScopeStr(first);
        defineModel.setScopeStr(second);
        // then
        assertEquals(second, defineModel.getScopeStr(), "The last value supplied to setScopeStr() should be the one returned by getScopeStr()");
    }

    @ParameterizedTest(name = "{index} ⇒ setScopeStr({0}) – {1}")
    @MethodSource("scopeStrProvider")
    @DisplayName("setScopeStr stores the supplied value for all defined scenarios")
    void setScopeStr_parameterisedTests(String input, String description) {
        // when
        defineModel.setScopeStr(input);
        // then
        if (input == null) {
            assertNull(defineModel.getScopeStr(), "Getter should return null when null is set. [" + description + "]");
        } else {
            assertEquals(input, defineModel.getScopeStr(), "Getter should return the exact string that was set. [" + description + "]");
        }
    }
}