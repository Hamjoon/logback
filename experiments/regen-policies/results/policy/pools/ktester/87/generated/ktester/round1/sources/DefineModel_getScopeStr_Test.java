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
class DefineModel_getScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        defineModel = null;
    }

    /**
     * Supplies a stream of arguments representing different scope string scenarios.
     * Includes empty, whitespace‑only, long, special‑character and Unicode strings,
     * as well as a null case for completeness.
     */
    private static Stream<Arguments> scopeStringProvider() {
        return Stream.of(// Empty string
        Arguments.of("", ""), // Whitespace‑only string
        Arguments.of("   ", "   "), // Very long string
        Arguments.of("aVeryLongScopeStringThatExceedsTypicalLengthsUsedInConfigurationFilesToEnsureNoTruncationOrBufferIssues", "aVeryLongScopeStringThatExceedsTypicalLengthsUsedInConfigurationFilesToEnsureNoTruncationOrBufferIssues"), // Special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~"), // Unicode characters (including emoji)
        Arguments.of("范围-テスト-测试-🚀", "范围-テスト-测试-🚀"), // Explicit null (already covered by a dedicated test, but kept here for completeness)
        Arguments.of(null, null));
    }

    @Test
    void getScopeStr_ShouldReturnNull_WhenNotSet() {
        // Given: a newly created DefineModel (no scope set)
        // When: retrieving the scope string
        String actual = defineModel.getScopeStr();
        // Then: it should be null
        assertNull(actual, "Scope string should be null when not set");
    }

    @Test
    void getScopeStr_ShouldReturnValue_AfterSetScopeStr() {
        // Given: a DefineModel with a specific scope string
        String expectedScope = "application";
        defineModel.setScopeStr(expectedScope);
        // When: retrieving the scope string
        String actualScope = defineModel.getScopeStr();
        // Then: it should match the value that was set
        assertEquals(expectedScope, actualScope, "Scope string returned by getScopeStr() should match the value set via setScopeStr()");
    }

    @Test
    void getScopeStr_ShouldReturnNull_AfterSettingNull() {
        // Given: a DefineModel where the scope string is explicitly set to null
        defineModel.setScopeStr(null);
        // When: retrieving the scope string
        String actual = defineModel.getScopeStr();
        // Then: it should be null
        assertNull(actual, "Scope string should be null after being set to null");
    }

    /**
     * Parameterized test that verifies {@code getScopeStr()} returns exactly the value
     * supplied to {@code setScopeStr()}, covering a variety of edge‑case strings.
     */
    @ParameterizedTest(name = "{index} => set ''{0}'' and expect ''{1}''")
    @MethodSource("scopeStringProvider")
    void getScopeStr_ShouldReturnExactValue_ForVariousInputs(String input, String expected) {
        // Given
        defineModel.setScopeStr(input);
        // When
        String actual = defineModel.getScopeStr();
        // Then
        assertEquals(expected, actual, () -> "Expected getScopeStr() to return the exact string that was set");
    }

    /**
     * Verifies that multiple successive calls to {@code setScopeStr()} correctly
     * overwrite the previous value and that {@code getScopeStr()} always returns
     * the most recent assignment.
     */
    @Test
    void getScopeStr_ShouldReflectLatestValue_AfterMultipleUpdates() {
        // First assignment
        defineModel.setScopeStr("first");
        // Second assignment – this should overwrite the first
        defineModel.setScopeStr("second");
        // Retrieve the value
        String actual = defineModel.getScopeStr();
        // Expect the latest value
        assertEquals("second", actual, "After multiple updates, getScopeStr() must return the last value set");
    }
}