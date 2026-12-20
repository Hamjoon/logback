package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_setOptions_Test {

    private SimpleKeywordNode keywordNode;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor requires a value (the keyword). Any non‑null object works.
        keywordNode = new SimpleKeywordNode("sampleKeyword");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC and avoid accidental reuse.
        keywordNode = null;
    }

    /**
     * Supplies the data for {@link #setOptions_basicScenarios}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the list to pass to {@code setOptions}</li>
     *   <li>a textual description (used in the test name)</li>
     *   <li>the expected list returned by {@code getOptions()} (null when input is null)</li>
     * </ul>
     */
    private static Stream<Arguments> basicSetOptionsProvider() {
        return Stream.of(// null reference
        Arguments.of(null, "null list", null), // empty list
        Arguments.of(Collections.emptyList(), "empty list", Collections.emptyList()), // normal list with several elements
        Arguments.of(Arrays.asList("alpha", "beta", "gamma"), "normal list", Arrays.asList("alpha", "beta", "gamma")), // list that contains a null element
        Arguments.of(Arrays.asList("first", null, "third"), "list with null element", Arrays.asList("first", null, "third")), // larger list (10 elements) to check ordering and size handling
        Arguments.of(Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j"), "large list (10 elements)", Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j")));
    }

    @Test
    void setOptions_assignsProvidedList() {
        // given
        List<String> options = new ArrayList<>();
        options.add("opt1");
        options.add("opt2");
        // when
        keywordNode.setOptions(options);
        // then
        assertEquals(options, keywordNode.getOptions(), "The options list returned by getOptions() should be the same instance passed to setOptions()");
    }

    @Test
    void setOptions_acceptsEmptyList() {
        // given
        List<String> empty = new ArrayList<>();
        // when
        keywordNode.setOptions(empty);
        // then
        assertEquals(empty, keywordNode.getOptions(), "An empty list should be stored and returned correctly");
        assertTrue(keywordNode.getOptions().isEmpty(), "The stored list should indeed be empty");
    }

    @Test
    void setOptions_allowsNull() {
        // when
        keywordNode.setOptions(null);
        // then
        assertNull(keywordNode.getOptions(), "When null is passed, getOptions() should return null");
    }

    /**
     * Verifies that {@code setOptions} stores the supplied list (or {@code null})
     * and that {@code getOptions()} returns exactly the same reference.
     *
     * @param input       the list passed to {@code setOptions}
     * @param description a short description used for the test name
     * @param expected    the expected content of {@code getOptions()} (null if the
     *                    input is null)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("basicSetOptionsProvider")
    void setOptions_basicScenarios(List<String> input, String description, List<String> expected) {
        // when
        keywordNode.setOptions(input);
        // then
        if (expected == null) {
            assertNull(keywordNode.getOptions(), "Expected null options for case: " + description);
        } else {
            // The method must keep the exact same reference.
            assertSame(input, keywordNode.getOptions(), "The stored list should be the same instance for case: " + description);
            // And the content must be unchanged.
            assertEquals(expected, keywordNode.getOptions(), "The stored list should contain the expected elements for case: " + description);
        }
    }

    /**
     * Because {@code setOptions} stores the reference, any later modification of a
     * mutable list must be observable through {@code getOptions()}.
     */
    @Test
    void setOptions_mutableListReflectsExternalModifications() {
        // given – a mutable list with a single element
        List<String> mutable = new ArrayList<>();
        mutable.add("mutable");
        // when – store the list
        keywordNode.setOptions(mutable);
        // and – modify the original list after the call
        mutable.add("addedLater");
        // then – the change must be reflected
        assertEquals(mutable, keywordNode.getOptions(), "Changes to the original list after setOptions should be reflected in getOptions()");
    }

    /**
     * A second invocation of {@code setOptions} must replace the previously stored
     * list with the new one.
     */
    @Test
    void setOptions_secondCallReplacesPreviousList() {
        // first call
        List<String> first = new ArrayList<>();
        first.add("firstCall");
        keywordNode.setOptions(first);
        // second call with a different list
        List<String> second = new ArrayList<>();
        second.add("secondCall");
        keywordNode.setOptions(second);
        // the latest list instance must be returned
        assertSame(second, keywordNode.getOptions(), "After a second setOptions call, getOptions should return the newest list instance");
        assertEquals(second, keywordNode.getOptions(), "The content of the stored list must match the second list");
    }
}