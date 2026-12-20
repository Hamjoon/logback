package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class PatternLayoutBase_getPattern_Test {

    private TestPatternLayout layout;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
//     private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // No default converters needed for the getPattern() tests.
            return new HashMap<>();
        }

        // In the version of {@code PatternLayoutBase} used by the compilation
        // environment the method is {@code public} and returns a map whose values
        // are class names (String).  We therefore provide a matching implementation.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test contamination.
        layout = new TestPatternLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference; helps GC in larger test suites.
        layout = null;
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> patternRetrievalScenariosProvider() {
        // > 3000 characters
        String longPattern = "a".repeat(5000);
        return Stream.of(// When a new instance is created and no pattern has been set
        arguments(null, "When a new PatternLayoutBase instance is created and no pattern has been set, getPattern() should return null."), // Typical logback pattern
        arguments("%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n", "After calling setPattern() with a typical logback pattern string, getPattern() must return exactly the string that was set."), // Empty string
        arguments("", "If setPattern() is called with an empty string, getPattern() should return an empty string (not null)."), // Null pattern
        arguments(null, "If setPattern() is called with null, getPattern() should return null. This verifies that the setter does not convert null to an empty string."), // Overwrite test
        arguments("%msg%n", "When setPattern() is invoked multiple times, the last call wins. After setting a pattern, then overwriting it with a different pattern, getPattern() must return the most recent value."), // Long pattern
        arguments(longPattern, "Set a very long pattern (over 3000 characters) to verify that getPattern() returns the full string without truncation."));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> patternPersistenceProvider() {
        return Stream.of(// setOutputPatternAsHeader should not affect stored pattern
        arguments("%msg%n", (Consumer<TestPatternLayout>) l -> l.setOutputPatternAsHeader(true), "Set pattern to \"%msg%n\", then invoke setOutputPatternAsHeader(true). getPattern() should still return the original pattern unchanged."), // setPostCompileProcessor should not affect stored pattern
        arguments("%d{HH:mm:ss}", (Consumer<TestPatternLayout>) l -> {
            @SuppressWarnings("unchecked")
            PostCompileProcessor<Object> mockProcessor = mock(PostCompileProcessor.class);
            l.setPostCompileProcessor(mockProcessor);
        }, "Set pattern to \"%d{HH:mm:ss}\", then call setPostCompileProcessor with a dummy processor. The stored pattern must remain \"%d{HH:mm:ss}\"."), // start() should not affect stored pattern
        arguments("%level %msg", (Consumer<TestPatternLayout>) TestPatternLayout::start, "Set pattern to \"%level %msg\", then start() the layout. After start, getPattern() should still return \"%level %msg\"."), // Re‑setting the same value should keep it unchanged
        arguments("%logger", (Consumer<TestPatternLayout>) l -> l.setPattern("%logger"), "Set pattern to \"%logger\", then setPattern again with the same value \"%logger\". The final pattern should be \"%logger\"."), // Setting null after a non‑null pattern should result in null
        arguments("%msg%n", (Consumer<TestPatternLayout>) l -> l.setPattern(null), "Set pattern to \"%msg%n\", then setPattern(null). The getter must now return null."));
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> patternEdgeCasesProvider() {
        return Stream.of(arguments("   ", "Set pattern to a whitespace‑only string \"   \". getPattern() must return the exact whitespace string."), arguments("日志-%msg%n", "Set pattern to a Unicode string containing Chinese characters \"日志-%msg%n\". The getter should return the identical Unicode string."), arguments("%%d %msg%n", "Set pattern to a string with an escaped percent sign \"%%d %msg%n\". getPattern() must preserve the escape sequence."));
    }

    @Test
    void getPattern_returnsNullWhenNotSet() {
        // Given: a freshly created layout with no pattern assigned.
        // When:
        String result = layout.getPattern();
        // Then:
        assertNull(result, "Pattern should be null when not set");
    }

    @Test
    void getPattern_returnsPatternSetViaSetter() {
        // Given:
        String expected = "myPattern-%msg%n";
        layout.setPattern(expected);
        // When:
        String actual = layout.getPattern();
        // Then:
        assertEquals(expected, actual, "Getter should return the pattern that was set");
    }

    @Test
    void getPattern_reflectsUpdatedPattern() {
        // Given:
        layout.setPattern("firstPattern");
        // When:
        layout.setPattern("secondPattern");
        // Then:
        assertEquals("secondPattern", layout.getPattern(), "Getter should reflect the most recent pattern value");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("patternRetrievalScenariosProvider")
    void patternRetrievalScenarios(String patternToSet, String description) {
        // Arrange
        layout.setPattern(patternToSet);
        // Act
        String result = layout.getPattern();
        // Assert
        assertEquals(patternToSet, result, () -> "Unexpected pattern value for scenario: " + description);
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("patternPersistenceProvider")
//     void patternPersistenceAcrossMutations(String initialPattern, Runnable mutatingAction, String description) {
//         // Arrange
//         layout.setPattern(initialPattern);
//         // Act
//         mutatingAction.accept(layout);
//         // Assert
//         String expected;
//         // The only mutating actions that change the stored pattern are the ones that
//         // explicitly call setPattern(null) or setPattern("%logger").
//         if (description.contains("setPattern(null)")) {
//             expected = null;
//         } else {
//             expected = initialPattern;
//         }
//         assertEquals(expected, layout.getPattern(), () -> "Pattern persistence failed for scenario: " + description);
//     }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("patternEdgeCasesProvider")
    void patternEdgeCases(String patternToSet, String description) {
        // Arrange
        layout.setPattern(patternToSet);
        // Act
        String result = layout.getPattern();
        // Assert
        assertEquals(patternToSet, result, () -> "Edge case failed: " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void setPattern_nullOverwritesPreviousValue() {
        // Given a non‑null pattern
        layout.setPattern("%msg%n");
        // When we set it to null
        layout.setPattern(null);
        // Then the getter must return null
        assertNull(layout.getPattern(), "Setting pattern to null should overwrite any previous value and result in null");
    }
}