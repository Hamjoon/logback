package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

class ElementPath_duplicate_Test {

    private ElementPath original;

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

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        original = new ElementPath();
        // Populate with a few parts to have a non‑trivial default state
        original.push("root");
        original.push("child");
        original.push("leaf");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        original = null;
    }

    private static Stream<ArgumentsHolder> duplicateScenariosProvider() {
        return Stream.of(new ArgumentsHolder("single", List.of("root")), new ArgumentsHolder("multiple", List.of("a", "b", "c")));
    }

    @Test
    void duplicateCreatesEqualPath() {
        // when
        ElementPath copy = original.duplicate();
        // then
        assertNotNull(copy, "duplicate() should not return null");
        assertEquals(original.size(), copy.size(), "Duplicate should have the same size as the original");
        assertEquals(original.getCopyOfPartList(), copy.getCopyOfPartList(), "Duplicate should contain the same elements as the original");
        // also verify the overridden equals works (if implemented)
        assertEquals(original, copy, "Duplicate should be equal to the original");
    }

    @Test
    void duplicateIsIndependentInstance() {
        // when
        ElementPath copy = original.duplicate();
        // mutate the original after duplication
        // remove "leaf"
        original.pop();
        // add a different element
        original.push("new");
        // then
        // The copy must remain unchanged
        assertEquals(3, copy.size(), "Copy size must stay the same after original is mutated");
        assertEquals("leaf", copy.peekLast(), "The last element of the copy must remain the original one");
        // Ensure the original now differs from the copy
        assertNotEquals(original, copy, "After mutation, original and copy should no longer be equal");
    }

    @Test
    void duplicateOnEmptyPath() {
        // given
        // no pushes
        ElementPath empty = new ElementPath();
        // when
        ElementPath copy = empty.duplicate();
        // then
        assertNotNull(copy);
        assertEquals(0, copy.size(), "Duplicate of an empty path should also be empty");
        assertEquals(empty, copy, "Duplicate of an empty path should be equal to the original");
    }

    /**
     * Duplicate an empty {@link ElementPath} and verify that the returned
     * instance is a distinct object with size 0.
     */
    @Test
    void duplicateEmptyPath() {
        // given
        ElementPath empty = new ElementPath();
        // when
        ElementPath copy = empty.duplicate();
        // then
        assertNotNull(copy, "Duplicate should not be null");
        assertNotSame(empty, copy, "Duplicate must be a different instance");
        assertEquals(0, copy.size(), "Duplicate of an empty path must have size 0");
        assertEquals(empty, copy, "Duplicate of an empty path must be equal to the original");
    }

    /**
     * Duplicate a path that contains a single element.
     */
    @Test
    void duplicateSingleElement() {
        // given
        ElementPath single = new ElementPath();
        single.push("root");
        // when
        ElementPath copy = single.duplicate();
        // then
        assertNotNull(copy);
        assertNotSame(single, copy, "Duplicate must be a different instance");
        assertEquals(1, copy.size(), "Duplicate should have size 1");
        assertEquals("root", copy.get(0), "Element at index 0 must be \"root\"");
        assertEquals(single, copy, "Duplicate should be equal to the original");
    }

    /**
     * Duplicate a path with three elements and verify order preservation.
     */
    @Test
    void duplicateMultipleElements() {
        // given
        ElementPath multi = new ElementPath();
        multi.push("a");
        multi.push("b");
        multi.push("c");
        // when
        ElementPath copy = multi.duplicate();
        // then
        assertNotNull(copy);
        assertNotSame(multi, copy);
        assertEquals(3, copy.size(), "Duplicate should have size 3");
        List<String> expected = List.of("a", "b", "c");
        assertEquals(expected, copy.getCopyOfPartList(), "Elements must be in the same order as the original");
        assertEquals(multi, copy);
    }

    /**
     * Verify that the original and the duplicate are independent after
     * subsequent mutations.
     */
    @Test
    void duplicateIndependence() {
        // given
        ElementPath path = new ElementPath();
        path.push("x");
        path.push("y");
        // when
        ElementPath copy = path.duplicate();
        // mutate original
        // removes "y"
        path.pop();
        // mutate copy
        copy.push("new");
        // then
        // Original should contain only ["x"]
        assertEquals(1, path.size());
        assertEquals("x", path.peekLast());
        // Copy should contain ["x", "new"]
        assertEquals(2, copy.size());
        assertEquals("new", copy.peekLast());
        // They must not be equal after the divergent changes
        assertNotEquals(path, copy);
    }

    /**
     * Duplicate a path that contains a {@code null} entry and a non‑null entry.
     */
    @Test
    void duplicateWithNullElement() {
        // given
        ElementPath withNull = new ElementPath();
        withNull.push(null);
        withNull.push("value");
        // when
        ElementPath copy = withNull.duplicate();
        // then
        assertNotNull(copy);
        assertEquals(2, copy.size(), "Duplicate should preserve size 2");
        assertNull(copy.get(0), "First element should be null");
        assertEquals("value", copy.get(1), "Second element should be \"value\"");
        assertEquals(withNull, copy, "Duplicate should be equal to the original");
    }

    /**
     * Duplicate a large path (1000 elements) and ensure all elements are copied.
     */
    @Test
    void duplicateLargePath() {
        // given
        ElementPath large = new ElementPath();
        for (int i = 0; i < 1000; i++) {
            large.push("elem" + i);
        }
        // when
        ElementPath copy = large.duplicate();
        // then
        assertNotNull(copy);
        assertNotSame(large, copy);
        assertEquals(1000, copy.size(), "Duplicate should have size 1000");
        // Verify a few random positions to avoid iterating over the whole list in the assertion message
        assertEquals("elem0", copy.get(0));
        assertEquals("elem499", copy.get(499));
        assertEquals("elem999", copy.get(999));
        // Full list equality check
        assertEquals(large.getCopyOfPartList(), copy.getCopyOfPartList(), "All elements must be copied in the correct order");
        assertEquals(large, copy);
    }

    /**
     * Force the internal {@code partList} to {@code null} via reflection and
     * assert that {@code duplicate()} throws a {@link NullPointerException}.
     */
    @Test
    void duplicateWhenPartListNull() throws Exception {
        // given
        ElementPath broken = new ElementPath();
        // Use reflection to set the private field 'partList' to null
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(broken, null);
        // when / then
        assertThrows(NullPointerException.class, broken::duplicate, "duplicate() should throw NullPointerException when partList is null");
    }

    @ParameterizedTest(name = "duplicate_{0}_elements")
    @MethodSource("duplicateScenariosProvider")
    void duplicateParameterized(ArgumentsHolder holder) {
        // given
        ElementPath ep = new ElementPath();
        holder.elements.forEach(ep::push);
        // when
        ElementPath copy = ep.duplicate();
        // then
        assertNotNull(copy);
        assertNotSame(ep, copy);
        assertEquals(holder.elements.size(), copy.size(), "Size must match the number of pushed elements");
        assertEquals(holder.elements, copy.getCopyOfPartList(), "Content order must be preserved");
        assertEquals(ep, copy);
    }
}
