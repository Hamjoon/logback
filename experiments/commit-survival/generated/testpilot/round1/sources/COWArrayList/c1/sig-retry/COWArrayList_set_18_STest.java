package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Iterator;

public class COWArrayList_set_18_STest {

    @Test
    public void testSet() throws Exception {
        // Prepare a COWArrayList with three elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Capture the internal array before the mutation
        Field arrayField = COWArrayList.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        Object[] beforeArray = (Object[]) arrayField.get(list);

        // Obtain an iterator *before* the set operation – it should hold a snapshot
        Iterator<String> snapshotIterator = list.iterator();

        // Perform the set operation
        String oldElement = list.set(1, "B");

        // Capture the internal array after the mutation
        Object[] afterArray = (Object[]) arrayField.get(list);

        // Verify that a new array instance was created (copy‑on‑write semantics)
        assertNotSame("Internal array should be replaced after set()", beforeArray, afterArray);

        // Verify the returned old element
        assertEquals("Returned old element should be the previous value at index 1", "b", oldElement);

        // Verify the list reflects the new element
        assertEquals("Element at index 1 should be updated to the new value", "B", list.get(1));

        // Verify size is unchanged
        assertEquals("Size should remain unchanged after set()", 3, list.size());

        // Verify that the iterator obtained before the mutation still sees the original data
        assertTrue("Iterator should have next element", snapshotIterator.hasNext());
        assertEquals("First element via snapshot iterator", "a", snapshotIterator.next());
        assertTrue("Iterator should have next element", snapshotIterator.hasNext());
        assertEquals("Second element via snapshot iterator should be the original value", "b", snapshotIterator.next());
        assertTrue("Iterator should have next element", snapshotIterator.hasNext());
        assertEquals("Third element via snapshot iterator", "c", snapshotIterator.next());
        assertFalse("Iterator should be exhausted", snapshotIterator.hasNext());
    }
}
