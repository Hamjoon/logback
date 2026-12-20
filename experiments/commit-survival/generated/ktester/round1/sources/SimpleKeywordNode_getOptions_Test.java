package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SimpleKeywordNode_getOptions_Test {

    private SimpleKeywordNode node;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor SimpleKeywordNode(Object) is package‑private,
        // so we can instantiate it directly because the test resides in the same package.
        node = new SimpleKeywordNode("dummyValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        node = null;
    }

    @Test
    void getOptions_returnsNullWhenNotSet() {
        // GIVEN – a freshly created SimpleKeywordNode (setup in @BeforeEach)
        // WHEN
        List<String> options = node.getOptions();
        // THEN
        assertNull(options, "Expected getOptions() to return null when no options have been set");
    }

    @Test
    void getOptions_returnsListProvidedViaSetOptions() {
        // GIVEN
        List<String> expected = new ArrayList<>();
        expected.add("opt1");
        expected.add("opt2");
        node.setOptions(expected);
        // WHEN
        List<String> actual = node.getOptions();
        // THEN
        assertNotNull(actual, "Expected getOptions() to return a non‑null list after setOptions()");
        assertSame(expected, actual, "Expected getOptions() to return the exact list instance supplied to setOptions()");
        // Additionally verify contents are unchanged.
        assertEquals(expected, actual, "The returned list should contain the same elements as the one set");
    }

    /**
     * 2. Empty list **
     */
    @Test
    void getOptions_returnsEmptyListAfterSetEmpty() {
        // GIVEN
        List<String> empty = new ArrayList<>();
        node.setOptions(empty);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertNotNull(result, "Result should not be null after setting an empty list");
        assertSame(empty, result, "Result should be the same instance that was set");
        assertTrue(result.isEmpty(), "Resulting list should be empty");
    }

    /**
     * 3. List with two elements **
     */
    @Test
    void getOptions_returnsListWithElements() {
        // GIVEN
        List<String> expected = Arrays.asList("opt1", "opt2");
        node.setOptions(expected);
        // WHEN
        List<String> actual = node.getOptions();
        // THEN
        assertSame(expected, actual, "Should return the exact list instance supplied");
        assertEquals(expected, actual, "Elements and order must be preserved");
    }

    /**
     * 4. Reference equality & mutability **
     */
    @Test
    void getOptions_referenceEqualityAndModification() {
        // GIVEN
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        node.setOptions(mutable);
        // WHEN – first retrieval
        List<String> first = node.getOptions();
        // THEN – same instance
        assertSame(mutable, first, "First getOptions() must return the same instance");
        // MODIFY the returned list
        first.add("c");
        // WHEN – second retrieval
        List<String> second = node.getOptions();
        // THEN – modification is reflected
        assertSame(mutable, second, "Second getOptions() must still return the same instance");
        assertEquals(Arrays.asList("a", "b", "c"), second, "Modifications to the list should be visible in subsequent calls");
    }

    /**
     * 5. Setting null **
     */
    @Test
    void getOptions_setNullStoresNull() {
        // GIVEN
        node.setOptions(null);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertNull(result, "Setting null should cause getOptions() to return null");
    }

    /**
     * 6. List containing a null element **
     */
    @Test
    void getOptions_listWithNullElement() {
        // GIVEN
        List<String> listWithNull = new ArrayList<>(Collections.singletonList(null));
        node.setOptions(listWithNull);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertSame(listWithNull, result, "Should return the exact list instance supplied");
        assertEquals(1, result.size(), "List size must be 1");
        assertNull(result.get(0), "The sole element should be null");
    }

    /**
     * 7. List with duplicate values **
     */
    @Test
    void getOptions_listWithDuplicateValues() {
        // GIVEN
        List<String> dupList = Arrays.asList("dup", "dup", "unique");
        node.setOptions(dupList);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertSame(dupList, result, "Reference equality must be preserved");
        assertEquals(dupList, result, "Duplicates and order must be preserved");
    }

    /**
     * 8. Large list (size 100) **
     */
    @Test
    void getOptions_largeList() {
        // GIVEN
        List<String> large = IntStream.range(0, 100).mapToObj(Integer::toString).collect(Collectors.toList());
        node.setOptions(large);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertSame(large, result, "Should return the same list instance");
        assertEquals(100, result.size(), "List size must be 100");
        for (int i = 0; i < 100; i++) {
            assertEquals(Integer.toString(i), result.get(i), "Element at index " + i + " must match expected value");
        }
    }

    /**
     * 9. Replace options list **
     */
    @Test
    void getOptions_replaceOptionsList() {
        // GIVEN first list
        List<String> first = new ArrayList<>(Arrays.asList("first"));
        node.setOptions(first);
        // WHEN replace with second list
        List<String> second = new ArrayList<>(Arrays.asList("second"));
        node.setOptions(second);
        // THEN
        List<String> result = node.getOptions();
        assertSame(second, result, "After replacement, getOptions() must return the second list instance");
        assertNotSame(first, result, "The first list instance must no longer be returned");
    }

    /**
     * 10. Repeated calls return same instance **
     */
    @Test
    void getOptions_multipleCallsReturnSameInstance() {
        // GIVEN
        List<String> list = new ArrayList<>(Arrays.asList("x", "y"));
        node.setOptions(list);
        // WHEN
        List<String> first = node.getOptions();
        List<String> second = node.getOptions();
        List<String> third = node.getOptions();
        // THEN
        assertSame(first, second, "First and second calls must return the same instance");
        assertSame(second, third, "Second and third calls must return the same instance");
    }

    /**
     * 11. Unmodifiable list reference equality **
     */
    @Test
    void getOptions_unmodifiableListReferenceEquality() {
        // GIVEN
        List<String> source = Arrays.asList("x", "y");
        List<String> unmodifiable = Collections.unmodifiableList(source);
        node.setOptions(unmodifiable);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertSame(unmodifiable, result, "Should return the exact unmodifiable list instance supplied");
        assertThrows(UnsupportedOperationException.class, () -> result.add("z"), "Returned list should remain unmodifiable");
    }

    /**
     * 12. Singleton list **
     */
    @Test
    void getOptions_singletonList() {
        // GIVEN
        List<String> singleton = Collections.singletonList("only");
        node.setOptions(singleton);
        // WHEN
        List<String> result = node.getOptions();
        // THEN
        assertSame(singleton, result, "Reference equality must be preserved for singleton list");
        assertEquals(1, result.size(), "Singleton list must contain exactly one element");
        assertEquals("only", result.get(0), "The sole element must be \"only\"");
    }
}