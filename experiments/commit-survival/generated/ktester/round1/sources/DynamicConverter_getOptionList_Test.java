package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DynamicConverter_getOptionList_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete test subclass that exposes the protected {@code getOptionList()} method.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        // Minimal implementation of the abstract method from FormattingConverter.
        @Override
        public String convert(String event) {
            // not needed for these tests
            return null;
        }

        /**
         * Public wrapper to access the protected {@code getOptionList()} method.
         */
        public List<String> exposeGetOptionList() {
            return super.getOptionList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        converter = null;
    }

    private static Stream<Arguments> provideListsForSizeVerification() {
        return Stream.of(Arguments.of(Collections.emptyList(), 0), Arguments.of(Arrays.asList("x"), 1), Arguments.of(Arrays.asList("a", "b", "c"), 3));
    }

    @Test
    void getOptionList_ShouldReturnNull_WhenNeverSet() {
        // Given: a newly created converter (no option list set)
        // When: we retrieve the option list via the exposed method
        List<String> result = converter.exposeGetOptionList();
        // Then: the result should be null
        assertNull(result, "Option list should be null before it is set");
    }

    @Test
    void getOptionList_ShouldReturnSameInstance_AfterSetOptionList() {
        // Given: a list of options
        List<String> expected = Arrays.asList("opt1", "opt2", "opt3");
        // When: we set the option list and then retrieve it
        converter.setOptionList(expected);
        List<String> actual = converter.exposeGetOptionList();
        // Then: the retrieved list should be the same instance that was set
        assertSame(expected, actual, "Option list returned should be the same instance that was set");
    }

    @Test
    void getOptionList_ShouldReflectChanges_WhenListIsMutated() {
        // Given: a mutable list set as the option list
        List<String> mutable = new java.util.ArrayList<>();
        mutable.add("initial");
        converter.setOptionList(mutable);
        // When: we modify the original list after setting it
        mutable.add("addedLater");
        List<String> retrieved = converter.exposeGetOptionList();
        // Then: the retrieved list should reflect the mutation (same reference)
        assertEquals(2, retrieved.size(), "Retrieved list should reflect mutations to the original list");
        assertTrue(retrieved.containsAll(Arrays.asList("initial", "addedLater")), "Retrieved list should contain both original and added elements");
    }

    @Test
    @DisplayName("Option list null handling – explicit null assignment")
    void getOptionList_ShouldReturnNull_AfterExplicitNullSet() {
        // When: we explicitly set the option list to null
        converter.setOptionList(null);
        // Then: getOptionList should return null
        assertNull(converter.exposeGetOptionList(), "Option list should be null after calling setOptionList(null)");
    }

    @Test
    @DisplayName("Option list empty list handling")
    void getOptionList_ShouldReturnEmptyList_WhenSetToEmpty() {
        // Given: an empty immutable list
        List<String> empty = Collections.emptyList();
        // When: we set the empty list
        converter.setOptionList(empty);
        List<String> result = converter.exposeGetOptionList();
        // Then: the same empty instance is returned
        assertSame(empty, result, "Empty list instance should be returned unchanged");
        assertTrue(result.isEmpty(), "Returned list should be empty");
    }

    @Test
    @DisplayName("Option list with elements – order preservation")
    void getOptionList_ShouldPreserveOrderAndContent_WithThreeElements() {
        List<String> three = Arrays.asList("first", "second", "third");
        converter.setOptionList(three);
        List<String> result = converter.exposeGetOptionList();
        assertSame(three, result, "Returned list should be the same instance");
        assertEquals(three, result, "Returned list should contain the same elements in the same order");
    }

    @Test
    @DisplayName("Option list reference integrity – mutable list")
    void getOptionList_ShouldReturnSameReference_AndReflectLaterMutations() {
        List<String> mutable = new ArrayList<>(Arrays.asList("alpha", "beta"));
        converter.setOptionList(mutable);
        // Retrieve and verify reference equality
        List<String> firstRetrieval = converter.exposeGetOptionList();
        assertSame(mutable, firstRetrieval, "First retrieval should be the same reference as set");
        // Mutate via the retrieved reference
        firstRetrieval.add("gamma");
        // Retrieve again and verify mutation is visible
        List<String> secondRetrieval = converter.exposeGetOptionList();
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), secondRetrieval, "Mutations via the retrieved list should be reflected in subsequent calls");
    }

    @Test
    @DisplayName("Option list immutable list handling – List.of")
    void getOptionList_ShouldReturnImmutableList_AndThrowOnModification() {
        // immutable by contract
        List<String> immutable = List.of("one", "two");
        converter.setOptionList(immutable);
        List<String> result = converter.exposeGetOptionList();
        assertSame(immutable, result, "Immutable list instance should be returned unchanged");
        assertThrows(UnsupportedOperationException.class, () -> result.add("three"), "Attempting to modify the immutable list should throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Option list containing null element")
    void getOptionList_ShouldPreserveNullElement_InCorrectPosition() {
        List<String> withNull = new ArrayList<>(Arrays.asList(null, "valid"));
        converter.setOptionList(withNull);
        List<String> result = converter.exposeGetOptionList();
        assertSame(withNull, result, "Returned list should be the same reference");
        assertEquals(2, result.size(), "List size should be 2");
        assertNull(result.get(0), "First element should be null");
        assertEquals("valid", result.get(1), "Second element should be 'valid'");
    }

    @Test
    @DisplayName("Option list with duplicate values")
    void getOptionList_ShouldKeepDuplicates_InOriginalOrder() {
        List<String> duplicates = Arrays.asList("dup", "dup", "unique");
        converter.setOptionList(duplicates);
        List<String> result = converter.exposeGetOptionList();
        assertSame(duplicates, result, "Returned list should be the same instance");
        assertEquals(duplicates, result, "List should contain duplicates in the original order");
    }

    @Test
    @DisplayName("Option list cleared after setting")
    void getOptionList_ShouldReflectClearedMutableList() {
        List<String> mutable = new ArrayList<>(Arrays.asList("temp1", "temp2"));
        converter.setOptionList(mutable);
        // Clear the original mutable list before retrieval
        mutable.clear();
        List<String> result = converter.exposeGetOptionList();
        assertSame(mutable, result, "Returned list should be the same mutable instance");
        assertTrue(result.isEmpty(), "After clearing, getOptionList should return an empty list");
    }

    @Test
    @DisplayName("Option list multiple retrieval consistency")
    void getOptionList_ShouldReturnSameInstance_OnRepeatedCalls() {
        List<String> list = Arrays.asList("a", "b");
        converter.setOptionList(list);
        List<String> first = converter.exposeGetOptionList();
        List<String> second = converter.exposeGetOptionList();
        List<String> third = converter.exposeGetOptionList();
        assertSame(first, second, "First and second retrievals should be the same instance");
        assertSame(second, third, "Second and third retrievals should be the same instance");
        assertEquals(list, first, "Content should match the originally set list");
    }

    @Test
    @DisplayName("Option list re-set to null after non‑null")
    void getOptionList_ShouldBeNull_AfterReassigningNull() {
        // First set a non‑null list
        converter.setOptionList(Arrays.asList("keep"));
        // Then set null
        converter.setOptionList(null);
        assertNull(converter.exposeGetOptionList(), "After setting null, getOptionList should return null regardless of previous value");
    }

    @ParameterizedTest(name = "{index} => list={0}, expectedSize={1}")
    @MethodSource("provideListsForSizeVerification")
    @DisplayName("Parameterized size verification for various lists")
    void getOptionList_Parameterized_SizeCheck(List<String> input, int expectedSize) {
        converter.setOptionList(input);
        List<String> result = converter.exposeGetOptionList();
        assertEquals(expectedSize, result.size(), "Size of the retrieved list should match the expected size");
    }
}