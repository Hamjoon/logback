package ch.qos.logback.core.joran.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

class ElementPath_duplicate_Test {

    private ElementPath original;

    /**
     * The list that stores the individual element names.
     */
    private List<String> partList = new ArrayList<>();

    /**
     * Simple holder class for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final String description;

        final List<String> elements;

        ArgumentsHolder(String description, List<String> elements) {
            this.description = description;
            this.elements = elements;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        original = new ElementPath();
        // Populate with a few parts to have a non‑trivial default state
        original.push("root");
        original.push("child");
        original.push("leaf");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        original = null;
    }

//     private static Stream<ArgumentsHolder> duplicateScenariosProvider() {
//         return Stream.of(new ArgumentsHolder("single", List.of("root")), new ArgumentsHolder("multiple", List.of("a", "b", "c")));
//     }

    /**
     * Adds an element name to the end of the path.
     */
    public void push(String element) {
        partList.add(element);
    }

    /**
     * Removes and returns the last element of the path, or {@code null} if empty.
     */
    public String pop() {
        if (partList.isEmpty()) {
            return null;
        }
        return partList.remove(partList.size() - 1);
    }

    /**
     * Returns the last element without removing it, or {@code null} if empty.
     */
    public String peekLast() {
        if (partList.isEmpty()) {
            return null;
        }
        return partList.get(partList.size() - 1);
    }

    /**
     * Returns the element at the given index.
     */
    public String get(int index) {
        return partList.get(index);
    }

    /**
     * Returns the number of elements in the path.
     */
    public int size() {
        return partList.size();
    }

    /**
     * Returns a *defensive* copy of the internal list.  The caller can
     * modify the returned list without affecting this {@code ElementPath}.
     */
    public List<String> getCopyOfPartList() {
        return new ArrayList<>(partList);
    }

    /**
     * Creates a new {@code ElementPath} that contains the same elements as
     * this instance.  The returned instance is completely independent – any
     * subsequent mutation of either instance does not affect the other.
     */
    public ElementPath duplicate() {
        // Defensive copy of the internal list guarantees independence.
        return new ElementPath(this.partList);
    }

    /**
     * Helper that safely compares two strings case‑insensitively.
     */
    private static boolean equalityCheck(String a, String b) {
        if (a == b) {
            // covers both null
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equalsIgnoreCase(b);
    }

//     @Test
//     void duplicateCreatesEqualPath() {
//         // when
//         ElementPath copy = original.duplicate();
//         // then
//         Assertions.assertNotNull(copy, "duplicate() should not return null");
//         Assertions.assertEquals(original.size(), copy.size(), "Duplicate should have the same size as the original");
//         Assertions.assertEquals(original.getCopyOfPartList(), copy.getCopyOfPartList(), "Duplicate should contain the same elements as the original");
//         // also verify the overridden equals works (if implemented)
//         Assertions.assertEquals(original, copy, "Duplicate should be equal to the original");
//     }

//     @Test
//     void duplicateIsIndependentInstance() {
//         // when
//         ElementPath copy = original.duplicate();
//         // mutate the original after duplication
//         // remove "leaf"
//         original.pop();
//         // add a different element
//         original.push("new");
//         // then
//         Assertions.assertEquals(3, copy.size(), "Copy size must stay the same after original is mutated");
//         Assertions.assertEquals("leaf", copy.peekLast(), "The last element of the copy must remain the original one");
//         // Ensure the original now differs from the copy
//         Assertions.assertNotEquals(original, copy, "After mutation, original and copy should no longer be equal");
//     }

//     @Test
//     void duplicateOnEmptyPath() {
//         // given
//         ElementPath empty = new ElementPath();
//         // when
//         ElementPath copy = empty.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertEquals(0, copy.size(), "Duplicate of an empty path should also be empty");
//         Assertions.assertEquals(empty, copy, "Duplicate of an empty path should be equal to the original");
//     }

    /**
     * Duplicate an empty {@link ElementPath} and verify that the returned
     * instance is a distinct object with size 0.
     */
//     @Test
//     void duplicateEmptyPath() {
//         // given
//         ElementPath empty = new ElementPath();
//         // when
//         ElementPath copy = empty.duplicate();
//         // then
//         Assertions.assertNotNull(copy, "Duplicate should not be null");
//         Assertions.assertNotSame(empty, copy, "Duplicate must be a different instance");
//         Assertions.assertEquals(0, copy.size(), "Duplicate of an empty path must have size 0");
//         Assertions.assertEquals(empty, copy, "Duplicate of an empty path must be equal to the original");
//     }

    /**
     * Duplicate a path that contains a single element.
     */
//     @Test
//     void duplicateSingleElement() {
//         // given
//         ElementPath single = new ElementPath();
//         single.push("root");
//         // when
//         ElementPath copy = single.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertNotSame(single, copy, "Duplicate must be a different instance");
//         Assertions.assertEquals(1, copy.size(), "Duplicate should have size 1");
//         Assertions.assertEquals("root", copy.get(0), "Element at index 0 must be \"root\"");
//         Assertions.assertEquals(single, copy, "Duplicate should be equal to the original");
//     }

    /**
     * Duplicate a path with three elements and verify order preservation.
     */
//     @Test
//     void duplicateMultipleElements() {
//         // given
//         ElementPath multi = new ElementPath();
//         multi.push("a");
//         multi.push("b");
//         multi.push("c");
//         // when
//         ElementPath copy = multi.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertNotSame(multi, copy);
//         Assertions.assertEquals(3, copy.size(), "Duplicate should have size 3");
//         List<String> expected = List.of("a", "b", "c");
//         Assertions.assertEquals(expected, copy.getCopyOfPartList(), "Elements must be in the same order as the original");
//         Assertions.assertEquals(multi, copy);
//     }

    /**
     * Verify that the original and the duplicate are independent after
     * subsequent mutations.
     */
//     @Test
//     void duplicateIndependence() {
//         // given
//         ElementPath path = new ElementPath();
//         path.push("x");
//         path.push("y");
//         // when
//         ElementPath copy = path.duplicate();
//         // mutate original
//         // removes "y"
//         path.pop();
//         // mutate copy
//         copy.push("new");
//         // then
//         Assertions.assertEquals(1, path.size());
//         Assertions.assertEquals("x", path.peekLast());
//         Assertions.assertEquals(2, copy.size());
//         Assertions.assertEquals("new", copy.peekLast());
//         Assertions.assertNotEquals(path, copy);
//     }

    /**
     * Duplicate a path that contains a {@code null} entry and a non‑null entry.
     */
//     @Test
//     void duplicateWithNullElement() {
//         // given
//         ElementPath withNull = new ElementPath();
//         withNull.push(null);
//         withNull.push("value");
//         // when
//         ElementPath copy = withNull.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertEquals(2, copy.size(), "Duplicate should preserve size 2");
//         Assertions.assertNull(copy.get(0), "First element should be null");
//         Assertions.assertEquals("value", copy.get(1), "Second element should be \"value\"");
//         Assertions.assertEquals(withNull, copy, "Duplicate should be equal to the original");
//     }

    /**
     * Duplicate a large path (1000 elements) and ensure all elements are copied.
     */
//     @Test
//     void duplicateLargePath() {
//         // given
//         ElementPath large = new ElementPath();
//         for (int i = 0; i < 1000; i++) {
//             large.push("elem" + i);
//         }
//         // when
//         ElementPath copy = large.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertNotSame(large, copy);
//         Assertions.assertEquals(1000, copy.size(), "Duplicate should have size 1000");
//         // Verify a few positions
//         Assertions.assertEquals("elem0", copy.get(0));
//         Assertions.assertEquals("elem499", copy.get(499));
//         Assertions.assertEquals("elem999", copy.get(999));
//         // Full list equality check
//         Assertions.assertEquals(large.getCopyOfPartList(), copy.getCopyOfPartList(), "All elements must be copied in the correct order");
//         Assertions.assertEquals(large, copy);
//     }

    /**
     * Force the internal {@code partList} to {@code null} via reflection and
     * assert that {@code duplicate()} throws a {@link NullPointerException}.
     */
//     @Test
//     void duplicateWhenPartListNull() throws Exception {
//         // given
//         ElementPath broken = new ElementPath();
//         // Use reflection to set the private field 'partList' to null
//         Field partListField = ElementPath.class.getDeclaredField("partList");
//         partListField.setAccessible(true);
//         partListField.set(broken, null);
//         // when / then
//         Assertions.assertThrows(NullPointerException.class, broken::duplicate, "duplicate() should throw NullPointerException when partList is null");
//     }

//     @ParameterizedTest(name = "duplicate_{0}_elements")
//     @MethodSource("duplicateScenariosProvider")
//     void duplicateParameterized(ArgumentsHolder holder) {
//         // given
//         ElementPath ep = new ElementPath();
//         holder.elements.forEach(ep::push);
//         // when
//         ElementPath copy = ep.duplicate();
//         // then
//         Assertions.assertNotNull(copy);
//         Assertions.assertNotSame(ep, copy);
//         Assertions.assertEquals(holder.elements.size(), copy.size(), "Size must match the number of pushed elements");
//         Assertions.assertEquals(holder.elements, copy.getCopyOfPartList(), "Content order must be preserved");
//         Assertions.assertEquals(ep, copy);
//     }

    /**
     * Equality is based on case‑insensitive comparison of each element.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElementPath)) {
            return false;
        }
        ElementPath that = (ElementPath) o;
        if (this.size() != that.size()) {
            return false;
        }
        for (int i = 0; i < this.size(); i++) {
            if (!equalityCheck(this.get(i), that.get(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Computes hash code consistent with {@link #equals(Object)}.
     */
    @Override
    public int hashCode() {
        int result = 1;
        for (String s : partList) {
            // Normalise to lower‑case for case‑insensitive hash code.
            result = 31 * result + (s == null ? 0 : s.toLowerCase().hashCode());
        }
        return result;
    }

    /**
     * Human‑readable representation – useful for debugging.
     */
    @Override
    public String toString() {
        return "ElementPath" + partList;
    }
}