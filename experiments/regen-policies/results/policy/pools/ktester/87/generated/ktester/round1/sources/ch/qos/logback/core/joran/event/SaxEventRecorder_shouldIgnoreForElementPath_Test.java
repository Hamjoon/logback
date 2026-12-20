package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_shouldIgnoreForElementPath_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh Context for every test to avoid cross‑test contamination.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    /**
     * Test data for the "default implementation" group.
     */
    private static Stream<Arguments> defaultImplementationProvider() {
        return Stream.of(// regular, non‑null tag name
        Arguments.of("configuration", false), // empty string
        Arguments.of("", false), // null reference – the method does not dereference the argument
        Arguments.of((String) null, false), // special XML characters
        Arguments.of("<unexpected>&", false), // long, complex tag name
        Arguments.of("aVeryLongTagNameThatExceedsTypicalLengthsAndContainsNumbers12345", false));
    }

    /**
     * Test data for the "additional edge cases" group.
     */
    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// single space
        Arguments.of(" ", false), // newline
        Arguments.of("\n", false), // tab
        Arguments.of("\t", false), // emoji (😀)
        Arguments.of("\uD83D\uDE00", false), // snowman (☃)
        Arguments.of("\u2603", false), // null control character
        Arguments.of("\u0000", false), // looks like a path
        Arguments.of("root/child", false), // literal string "null"
        Arguments.of("null", false));
    }

    @Test
    void shouldReturnFalseForTypicalTagName() {
        assertFalse(recorder.shouldIgnoreForElementPath("configuration"), "Default implementation should not ignore 'configuration' tag");
        assertFalse(recorder.shouldIgnoreForElementPath("appender"), "Default implementation should not ignore 'appender' tag");
    }

    @Test
    void shouldReturnFalseForEmptyAndNullTagNames() {
        // Null handling – the method currently does not guard against null,
        // but we assert the current behaviour (no NPE, returns false).
        assertDoesNotThrow(() -> {
            boolean result = recorder.shouldIgnoreForElementPath(null);
            assertFalse(result, "Null tag name should not be ignored");
        });
        // Empty string case.
        assertFalse(recorder.shouldIgnoreForElementPath(""), "Empty tag name should not be ignored");
    }

    @Test
    void shouldReturnFalseWhenRecorderIsCreatedWithCustomElementPath() {
        // Build a custom ElementPath containing a few arbitrary parts.
        List<String> parts = Arrays.asList("configuration", "appender", "custom");
        ElementPath customPath = new ElementPath(parts);
        SaxEventRecorder customRecorder = new SaxEventRecorder(context, customPath);
        // The current implementation still returns false irrespective of the path.
        assertFalse(customRecorder.shouldIgnoreForElementPath("configuration"));
        assertFalse(customRecorder.shouldIgnoreForElementPath("appender"));
        assertFalse(customRecorder.shouldIgnoreForElementPath("custom"));
        assertFalse(customRecorder.shouldIgnoreForElementPath("unknown"));
    }

    @Test
    void shouldNeverThrowExceptionForAnyStringInput() {
        String[] testInputs = { "a", "A", "123", "tag-with-dash", "tag_with_underscore", "tag.with.dot", "tag:with:colon", "   ", "\n\t" };
        for (String input : testInputs) {
            assertDoesNotThrow(() -> {
                boolean ignored = recorder.shouldIgnoreForElementPath(input);
                assertFalse(ignored, "Method should return false for input: " + input);
            });
        }
    }

    @ParameterizedTest(name = "[default] tagName=''{0}'' → expected={1}")
    @MethodSource("defaultImplementationProvider")
    void shouldAlwaysReturnFalse_DefaultImplementation(String tagName, boolean expected) {
        // The method is expected to return false for every possible input.
        boolean result = recorder.shouldIgnoreForElementPath(tagName);
        assertEquals(expected, result, () -> "Expected false for tagName=" + String.valueOf(tagName));
    }

    @ParameterizedTest(name = "[edge] tagName=''{0}'' → expected={1}")
    @MethodSource("additionalEdgeCasesProvider")
    void shouldAlwaysReturnFalse_AdditionalEdgeCases(String tagName, boolean expected) {
        boolean result = recorder.shouldIgnoreForElementPath(tagName);
        assertEquals(expected, result, () -> "Expected false for tagName=" + String.valueOf(tagName));
    }

    @Test
    void shouldNeverThrowExceptionForArbitraryStrings() {
        String[] inputs = { "a", "A", "123", "tag-with-dash", "tag_with_underscore", "tag.with.dot", "tag:with:colon", "   ", "\n\t" };
        for (String input : inputs) {
            assertDoesNotThrow(() -> {
                boolean ignored = recorder.shouldIgnoreForElementPath(input);
                assertFalse(ignored, "Method should return false for input: " + input);
            });
        }
    }
}
