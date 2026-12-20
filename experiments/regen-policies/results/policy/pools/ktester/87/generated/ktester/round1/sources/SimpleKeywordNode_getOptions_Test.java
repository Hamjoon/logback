package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_getOptions_Test {

    private SimpleKeywordNode nodeWithOptions;

    private SimpleKeywordNode nodeWithoutOptions;

    private List<String> optionList;

    @BeforeEach
    void setupBeforeEach() {
        // Node that will have its options set – the default instance is a simple
        // keyword node without any options. Individual tests will re‑initialise
        // as needed.
        nodeWithOptions = new SimpleKeywordNode("keyword");
        nodeWithoutOptions = new SimpleKeywordNode("anotherKeyword");
        optionList = new ArrayList<>();
        optionList.add("opt1");
        optionList.add("opt2");
        nodeWithOptions.setOptions(optionList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test interference
        nodeWithOptions = null;
        nodeWithoutOptions = null;
        optionList = null;
    }

    private static Stream<Arguments> provideSetListCases() {
        return Stream.of(Arguments.of("After calling setOptions(List.of(\"opt1\", \"opt2\")) the list should contain exactly those elements in order", List.of("opt1", "opt2"), List.of("opt1", "opt2")), Arguments.of("After calling setOptions(Collections.emptyList()) the list should be empty (not null)", Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    void getOptions_returnsPreviouslySetList() {
        // given – setup is performed in @BeforeEach
        // when
        List<String> retrieved = nodeWithOptions.getOptions();
        // then
        assertSame(optionList, retrieved, "The returned list should be the same instance that was set");
        assertEquals(optionList, retrieved, "The returned list should contain the expected options");
    }

    @Test
    void getOptions_returnsNullWhenNoOptionsSet() {
        // given – nodeWithoutOptions has never had setOptions called
        // when
        List<String> retrieved = nodeWithoutOptions.getOptions();
        // then
        assertNull(retrieved, "When no options are set, getOptions should return null");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ReturnsNullWhenUnset() {
        SimpleKeywordNode node = new SimpleKeywordNode("newKeyword");
        assertNull(node.getOptions(), "A freshly created SimpleKeywordNode without setOptions should return null");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetListCases")
    void GetOptions_ReturnsSetList(String description, List<String> toSet, List<String> expected) {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        node.setOptions(toSet);
        List<String> actual = node.getOptions();
        assertEquals(expected, actual, description);
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ReturnsMutableReference_Modifiable() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        List<String> mutable = new ArrayList<>(List.of("a", "b"));
        node.setOptions(mutable);
        // Verify same instance
        assertSame(mutable, node.getOptions(), "The returned list must be the same mutable instance that was set");
        // Mutate via the returned reference and check that the change is visible
        node.getOptions().add("c");
        assertEquals(List.of("a", "b", "c"), node.getOptions(), "Modifications through the returned list must be reflected internally");
    }

    @Test
    void GetOptions_DoesNotWrapInUnmodifiableView() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        List<String> mutable = new ArrayList<>(List.of("x"));
        node.setOptions(mutable);
        // Attempt to modify – should NOT throw UnsupportedOperationException
        assertDoesNotThrow(() -> node.getOptions().add("y"), "The list returned by getOptions should be mutable, not an unmodifiable view");
        assertEquals(List.of("x", "y"), node.getOptions(), "After modification, the list should contain the newly added element");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_AfterSetNull() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        node.setOptions(null);
        assertNull(node.getOptions(), "Calling setOptions(null) must result in getOptions() returning null");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ReplaceList() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        List<String> first = List.of("first", "list");
        List<String> second = List.of("second");
        node.setOptions(first);
        node.setOptions(second);
        assertEquals(second, node.getOptions(), "After a second setOptions call the internal reference must be replaced with the new list");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ListContainsNullElements() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        List<String> withNulls = new ArrayList<>(Arrays.asList(null, "value", null));
        node.setOptions(withNulls);
        assertEquals(withNulls, node.getOptions(), "The list returned by getOptions must preserve null elements and their order");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ModifyReturnedListReflectsInternally() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        List<String> initial = new ArrayList<>(List.of("x", "y"));
        node.setOptions(initial);
        // Obtain the list, modify it, and verify subsequent calls see the change
        List<String> returned = node.getOptions();
        returned.remove("y");
        returned.add("z");
        assertEquals(List.of("x", "z"), node.getOptions(), "Changes made to the list returned by getOptions must be reflected in later calls");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_ReferenceEquality() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        LinkedList<String> myList = new LinkedList<>(List.of("a"));
        node.setOptions(myList);
        assertSame(myList, node.getOptions(), "getOptions should return the exact same object that was passed to setOptions (reference equality)");
    }

    // --------------------------------------------------------------------- //
    @Test
    void GetOptions_DifferentImplementationPreserved() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        Vector<String> vector = new Vector<>(List.of("v1", "v2"));
        node.setOptions(vector);
        List<String> retrieved = node.getOptions();
        assertTrue(retrieved instanceof Vector, "The concrete type of the returned list must be the same as the one supplied (Vector)");
        assertSame(vector, retrieved, "The returned list should be the same instance (no conversion or copying)");
    }
}