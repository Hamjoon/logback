package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

class SimpleKeywordNode_getOptions_Test {

    private SimpleKeywordNode node;

    private List<String> sampleOptions;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor is package‑private, so we can instantiate it directly
        // because the test resides in the same package.
        node = new SimpleKeywordNode("dummyValue");
        // Prepare a reusable mutable list of options for the tests.
        sampleOptions = new ArrayList<>();
        sampleOptions.add("option1");
        sampleOptions.add("option2");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        node = null;
        sampleOptions = null;
    }

    static Stream<List<String>> nonEmptyListProvider() {
        List<String> list1 = new ArrayList<>();
        Collections.addAll(list1, "alpha", "beta", "gamma");
        List<String> list2 = new ArrayList<>();
        Collections.addAll(list2, "one", "two");
        return Stream.of(list1, list2);
    }

    @Test
    @DisplayName("getOptions() returns null when no options have been set")
    void getOptionsReturnsNullWhenUnset() {
        // Given: a freshly created SimpleKeywordNode with no options set.
        // When:
        List<String> result = node.getOptions();
        // Then:
        assertNull(result, "Expected getOptions() to return null when no options are set");
    }

    @Test
    @DisplayName("getOptions() returns the same list that was set via setOptions")
    void getOptionsReturnsSetList() {
        // Given:
        node.setOptions(sampleOptions);
        // When:
        List<String> result = node.getOptions();
        // Then:
        assertSame(sampleOptions, result, "Expected getOptions() to return the exact list instance provided to setOptions()");
        // Additionally verify the contents are as expected.
        assertEquals(sampleOptions, result, "The returned list should contain the same elements that were set");
    }

    @Test
    @DisplayName("Modifying the returned list reflects in the node's internal state")
    void modificationsToReturnedListAffectInternalState() {
        // Given:
        node.setOptions(sampleOptions);
        List<String> returned = node.getOptions();
        // When:
        returned.add("option3");
        // Then:
        assertEquals(3, node.getOptions().size(), "Changes to the returned list should affect the node's internal option list");
        assertTrue(node.getOptions().contains("option3"));
    }

    @Test
    @DisplayName("getOptions() returns an empty list when an empty list is set")
    void getOptionsReturnsEmptyListWhenSetEmpty() {
        // Given:
        List<String> empty = new ArrayList<>();
        node.setOptions(empty);
        // When:
        List<String> result = node.getOptions();
        // Then:
        assertSame(empty, result, "Expected the same empty list instance to be returned");
        assertTrue(result.isEmpty(), "Returned list should be empty");
    }

    @ParameterizedTest(name = "getOptions() returns list with elements {0}")
    @MethodSource("nonEmptyListProvider")
    @DisplayName("getOptions() returns the exact non‑empty list that was set")
    void getOptionsReturnsNonEmptyList(List<String> input) {
        // Given:
        node.setOptions(input);
        // When:
        List<String> result = node.getOptions();
        // Then:
        assertSame(input, result, "Expected the same list instance to be returned");
        assertEquals(input, result, "Returned list should contain the same elements in the same order");
    }

    @Test
    @DisplayName("Unmodifiable list passed to setOptions() remains unmodifiable when retrieved")
    void getOptionsReturnsUnmodifiableList() {
        // Given: an unmodifiable list
        List<String> modifiable = new ArrayList<>();
        Collections.addAll(modifiable, "x", "y");
        List<String> unmodifiable = Collections.unmodifiableList(modifiable);
        node.setOptions(unmodifiable);
        // When:
        List<String> result = node.getOptions();
        // Then: the same instance is returned
        assertSame(unmodifiable, result, "Expected the same unmodifiable list instance to be returned");
        // And: attempts to modify it throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> result.add("z"), "Modifying the unmodifiable list should throw UnsupportedOperationException");
    }
}
