import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class ElementPath_getCopyOfPartList_Test {

//     private ElementPath elementPath;

    /**
     * A list whose iterator always throws {@link ConcurrentModificationException}.
     * Used to verify that {@code getCopyOfPartList()} propagates the exception
     * when the internal list cannot be safely iterated.
     */
    class BadList extends ArrayList<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                @Override
                public boolean hasNext() {
                    throw new ConcurrentModificationException();
                }

                @Override
                public String next() {
                    throw new ConcurrentModificationException();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ElementPath for each test using the constructor
        // that accepts a List<String>. This guarantees a known initial state.
        List<String> initialParts = new ArrayList<>();
        initialParts.add("root");
        initialParts.add("child");
        initialParts.add("leaf");
//         elementPath = new ElementPath(initialParts);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        elementPath = null;
    }

    /**
     * Directly injects a given list into the package‑private {@code partList}
     * field of {@link ElementPath}. Used for tests that need a custom internal
     * state (e.g., null, custom subclass, special content).
     */
//     private void injectPartList(ElementPath path, List<String> list) throws Exception {
//         Field f = ElementPath.class.getDeclaredField("partList");
//         f.setAccessible(true);
//         f.set(path, list);
//     }

    /**
     * Provides data for parameterized tests covering simple content scenarios.
     */
    private static Stream<Arguments> simpleContentProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), "Empty partList"), Arguments.of(Arrays.asList("first", "second", "third"), "Non‑empty partList"), Arguments.of(Arrays.asList("dup", "dup", "unique"), "Duplicate elements preservation"), Arguments.of(Arrays.asList(null, "value"), "Handling of null elements"), Arguments.of(Arrays.asList("", " ", "\t"), "Empty string and whitespace handling"));
    }

    @Test
    void getCopyOfPartList_returnsCopyNotReference() {
        // given
        List<String> copy = elementPath.getCopyOfPartList();
        // when
        copy.add("newPart");
        // then
        // The original ElementPath's internal list must remain unchanged.
        assertEquals(3, elementPath.size(), "Original ElementPath should still contain 3 parts after mutating the copy");
        assertEquals(4, copy.size(), "The copy should reflect the mutation performed on it");
        // Also verify that the new element is not present in the original.
        assertFalse(elementPath.getCopyOfPartList().contains("newPart"));
    }

    @Test
    void getCopyOfPartList_reflectsCurrentState() {
        // given
        // modify the original ElementPath after creation
        elementPath.push("extra");
        // remove "extra" to restore original state
        elementPath.pop();
        elementPath.push("added");
        // when
        List<String> copy = elementPath.getCopyOfPartList();
        // then
        assertEquals(4, copy.size(), "Copy should contain the current number of parts (including the newly added one)");
        assertEquals("added", copy.get(copy.size() - 1), "The last element in the copy should be the one most recently pushed");
    }

//     @Test
//     void getCopyOfPartList_onEmptyElementPath_returnsEmptyList() {
//         // given
//         // default constructor -> empty
//         ElementPath emptyPath = new ElementPath();
//         // when
//         List<String> copy = emptyPath.getCopyOfPartList();
//         // then
//         assertNotNull(copy, "Returned list should never be null");
//         assertTrue(copy.isEmpty(), "Copy of an empty ElementPath should be an empty list");
//     }

//     @ParameterizedTest(name = "{1}")
//     @MethodSource("simpleContentProvider")
//     void getCopyOfPartList_contentScenarios(List<String> internal, String description) throws Exception {
//         // Prepare a fresh ElementPath with the supplied internal list.
//         ElementPath path = new ElementPath();
//         // ensure mutable list
//         injectPartList(path, new ArrayList<>(internal));
//         // when
//         List<String> copy = path.getCopyOfPartList();
//         // then
//         assertEquals(internal, copy, "The copy must contain exactly the same elements (including nulls) in order");
//         assertNotSame(internal, copy, "The returned list must be a different object (reference inequality)");
//     }

    @Test
    void getCopyOfPartList_snapshotAfterFurtherModifications_addition() throws Exception {
        // given
        List<String> initial = Arrays.asList("alpha", "beta");
        injectPartList(elementPath, new ArrayList<>(initial));
        List<String> snapshot = elementPath.getCopyOfPartList();
        // mutate internal state after snapshot
        elementPath.push("gamma");
        // then
        assertEquals(Arrays.asList("alpha", "beta"), snapshot, "Snapshot must remain unchanged after internal list is modified (addition)");
    }

    @Test
    void getCopyOfPartList_snapshotAfterFurtherModifications_removal() throws Exception {
        // given
        List<String> initial = new ArrayList<>(Arrays.asList("one", "two"));
        injectPartList(elementPath, initial);
        List<String> snapshot = elementPath.getCopyOfPartList();
        // mutate internal state after snapshot
        // removes "two"
        elementPath.pop();
        // then
        assertEquals(Arrays.asList("one", "two"), snapshot, "Snapshot must remain unchanged after internal list is modified (removal)");
    }

    @Test
    void getCopyOfPartList_returnedListIsMutableAndIndependent() throws Exception {
        // given
        List<String> internal = new ArrayList<>(Arrays.asList("x", "y"));
        injectPartList(elementPath, internal);
        List<String> copy = elementPath.getCopyOfPartList();
        // when
        copy.add("z");
        // then
        assertEquals(2, elementPath.size(), "Original partList must stay unchanged after mutating the returned copy");
        assertEquals(3, copy.size(), "Returned copy must reflect the added element");
    }

    @Test
    void getCopyOfPartList_largeListOrderPreservation() throws Exception {
        // given
        List<String> large = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            large.add(String.valueOf(i));
        }
        injectPartList(elementPath, large);
        // when
        List<String> copy = elementPath.getCopyOfPartList();
        // then
        assertEquals(100, copy.size(), "Copy must contain 100 elements");
        assertEquals(large, copy, "Copy must preserve order of a large list");
    }

    @Test
    void getCopyOfPartList_returnsArrayListInstance() {
        // when
        List<String> copy = elementPath.getCopyOfPartList();
        // then
        assertTrue(copy instanceof ArrayList, "Implementation should return an instance of java.util.ArrayList");
    }

    @Test
    void getCopyOfPartList_nullInternalPartList_throwsNPE() throws Exception {
        // given
        injectPartList(elementPath, null);
        // when / then
        assertThrows(NullPointerException.class, () -> elementPath.getCopyOfPartList(), "Calling getCopyOfPartList() when internal partList is null must throw NPE");
    }

    @Test
    void getCopyOfPartList_concurrentModificationDuringCopy_throwsCME() throws Exception {
        // given: a custom list whose iterator throws CME
        BadList bad = new BadList();
        bad.addAll(Arrays.asList("a", "b"));
        injectPartList(elementPath, bad);
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> elementPath.getCopyOfPartList(), "Copy constructor iterates over the list, so a BadList should cause CME");
    }
}