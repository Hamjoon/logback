package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;

public class COWArrayList_add_9_STest {

    @Test
    public void testAdd() {
        // create an empty COWArrayList with an initial capacity (the zero‑arg constructor does not exist)
        COWArrayList<String> list = new COWArrayList<>(10);

        // add first element and verify return value and state
        assertTrue("add should return true for a non‑null element", list.add("first"));
        assertEquals("size should be 1 after first add", 1, list.size());
        assertEquals("element at index 0 should be the one added", "first", list.get(0));

        // obtain an iterator *before* a second modification
        Iterator<String> snapshot = list.iterator();

        // add a second element
        assertTrue("add should return true for a second element", list.add("second"));
        assertEquals("size should be 2 after second add", 2, list.size());
        assertEquals("element at index 1 should be the second one added", "second", list.get(1));

        // the iterator obtained before the second add must not see the new element
        assertTrue("snapshot iterator should have a next element", snapshot.hasNext());
        assertEquals("snapshot iterator should return the first element", "first", snapshot.next());
        assertFalse("snapshot iterator should not see the element added after its creation", snapshot.hasNext());

        // a fresh iterator must see both elements
        Iterator<String> fresh = list.iterator();
        assertTrue(fresh.hasNext());
        assertEquals("first", fresh.next());
        assertTrue(fresh.hasNext());
        assertEquals("second", fresh.next());
        assertFalse(fresh.hasNext());
    }
}
