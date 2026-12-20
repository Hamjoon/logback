package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

class ElementPath_getCopyOfPartList_Test {

    @Test
    void getCopyOfPartList_returnsCopyWithSameElements() {
        // given
        List<String> initial = new ArrayList<>();
        initial.add("first");
        initial.add("second");
        ElementPath path = new ElementPath(initial);
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(2, copy.size(), "Copy should contain two elements");
        assertEquals("first", copy.get(0));
        assertEquals("second", copy.get(1));
        // The copy must be independent – modifying it must not affect the original path.
        copy.add("third");
        assertEquals(2, path.size(), "Original path size must remain unchanged after modifying the copy");
        assertEquals(3, copy.size(), "Copy size should reflect the added element");
    }

    @Test
    void getCopyOfPartList_onEmptyPath_returnsEmptyList() {
        // given
        ElementPath emptyPath = new ElementPath();
        // when
        List<String> copy = emptyPath.getCopyOfPartList();
        // then
        assertTrue(copy.isEmpty(), "Copy of an empty path should be empty");
        // Ensure that the returned list is mutable (it should be a new ArrayList)
        copy.add("new");
        assertTrue(copy.contains("new"));
        assertEquals(0, emptyPath.size(), "Original empty path must stay empty");
    }

    @Test
    void getCopyOfPartList_isUnaffectedBySubsequentModificationsToPath() {
        // given
        ElementPath path = new ElementPath();
        path.push("alpha");
        path.push("beta");
        // when
        List<String> snapshot = path.getCopyOfPartList();
        // then – snapshot reflects the state at the time of call
        assertEquals(2, snapshot.size());
        assertEquals("alpha", snapshot.get(0));
        assertEquals("beta", snapshot.get(1));
        // when – we modify the original path after taking the snapshot
        // removes "beta"
        path.pop();
        // adds "gamma"
        path.push("gamma");
        // then – snapshot must stay unchanged
        assertEquals(2, snapshot.size(), "Snapshot size must stay the same after path mutation");
        assertEquals("alpha", snapshot.get(0));
        assertEquals("beta", snapshot.get(1));
        // and the path reflects the new state
        assertEquals(2, path.size());
        assertEquals("alpha", path.get(0));
        assertEquals("gamma", path.get(1));
    }

    /**
     * Empty partList – the method should return an empty mutable list.
     */
    @Test
    void emptyPartList_returnsEmptyList() {
        // given
        // partList is empty
        ElementPath path = new ElementPath();
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertTrue(copy.isEmpty(), "Copy of an empty path should be empty");
        // verify that the returned list is a new mutable instance
        copy.add("new");
        assertTrue(copy.contains("new"));
        assertEquals(0, path.size(), "Original path must stay empty after mutating the copy");
    }

    /**
     * Non‑empty partList – verify that the copy contains the same elements in the same order.
     */
    @Test
    void nonEmptyPartList_returnsSameElementsInOrder() {
        // given
        ElementPath path = new ElementPath();
        path.push("alpha");
        path.push("beta");
        path.push("gamma");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(3, copy.size(), "Copy should contain three elements");
        assertEquals("alpha", copy.get(0));
        assertEquals("beta", copy.get(1));
        assertEquals("gamma", copy.get(2));
    }

    /**
     * Modifications to the returned list must not affect the original {@link ElementPath}.
     */
    @Test
    void copyIndependence_modificationsToReturnedList() {
        // given
        ElementPath path = new ElementPath();
        path.push("one");
        path.push("two");
        // when
        List<String> copy = path.getCopyOfPartList();
        // mutate the copy
        copy.add("three");
        // then
        assertEquals(2, path.size(), "Original path size must remain unchanged");
        assertEquals(3, copy.size(), "Copy size should reflect the added element");
        assertEquals("one", path.get(0));
        assertEquals("two", path.get(1));
    }

    /**
     * Modifications to the original {@link ElementPath} after obtaining a copy must not affect the copy.
     */
    @Test
    void copyIndependence_modificationsToOriginalAfterCopy() {
        // given
        ElementPath path = new ElementPath();
        path.push("x");
        path.push("y");
        // when
        List<String> copy = path.getCopyOfPartList();
        // mutate the original
        path.push("z");
        // then
        assertEquals(3, path.size(), "Original path should now contain three elements");
        assertEquals(2, copy.size(), "Copy must stay at the original size");
        assertEquals("x", copy.get(0));
        assertEquals("y", copy.get(1));
    }

    /**
     * Each call must return a distinct list instance.
     */
    @Test
    void returnedListIsNewInstance_perCall() {
        // given
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        // when
        List<String> copy1 = path.getCopyOfPartList();
        List<String> copy2 = path.getCopyOfPartList();
        // then
        assertNotSame(copy1, copy2, "Two successive copies must be different objects");
        // Mutating one must not affect the other
        copy1.add("c");
        assertFalse(copy2.contains("c"));
    }

    /**
     * Removing elements from the returned list must not affect the internal partList.
     */
    @Test
    void returnedListSupportsRemovalWithoutAffectingOriginal() {
        // given
        ElementPath path = new ElementPath();
        path.push("alpha");
        path.push("beta");
        // when
        List<String> copy = path.getCopyOfPartList();
        copy.remove("beta");
        // then
        assertEquals(1, copy.size(), "Copy should have one element after removal");
        assertEquals(2, path.size(), "Original path must still contain both elements");
        assertEquals("alpha", path.get(0));
        assertEquals("beta", path.get(1));
    }

    /**
     * The copy must preserve {@code null} elements.
     */
    @Test
    void copyIncludesNullElement() {
        // given
        ElementPath path = new ElementPath();
        path.push("first");
        path.push(null);
        path.push("third");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(3, copy.size());
        assertEquals("first", copy.get(0));
        assertNull(copy.get(1), "Second element should be null");
        assertEquals("third", copy.get(2));
    }

    /**
     * After a {@code pop()} operation, the copy should reflect the new state.
     */
    @Test
    void copyAfterPopOperation() {
        // given
        ElementPath path = new ElementPath();
        path.push("first");
        path.push("second");
        // removes "second"
        path.pop();
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(1, copy.size());
        assertEquals("first", copy.get(0));
    }

    /**
     * Large partList (1000 elements) – verify size and order are preserved.
     */
    @Test
    void copyOfLargePartListPreservesOrderAndSize() {
        // given
        ElementPath path = new ElementPath();
        int total = 1000;
        for (int i = 0; i < total; i++) {
            path.push("item" + i);
        }
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(total, copy.size(), "Copy should contain 1000 elements");
        assertEquals("item0", copy.get(0), "First element must match");
        assertEquals("item999", copy.get(total - 1), "Last element must match");
    }

    /**
     * Using reflection, set the internal {@code partList} to {@code null}
     * and verify that {@code getCopyOfPartList()} throws {@link NullPointerException}.
     */
    @Test
    void nullInternalPartList_throwsNullPointerException() throws Exception {
        // given
        ElementPath path = new ElementPath();
        // Use reflection to set the private field to null
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(path, null);
        // when / then
        assertThrows(NullPointerException.class, path::getCopyOfPartList, "Calling getCopyOfPartList() when internal partList is null should throw NPE");
    }
}
