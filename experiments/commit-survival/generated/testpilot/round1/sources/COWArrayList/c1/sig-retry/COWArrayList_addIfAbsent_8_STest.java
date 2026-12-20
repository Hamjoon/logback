package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // COWArrayList does not provide a no‑arg constructor, use the constructor that
        // accepts an underlying delegate list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Adding a new element should increase the size and make the element present.
        int sizeBefore = list.size();
        list.addIfAbsent("alpha");
        assertEquals("List size should increase by 1 after first insertion", sizeBefore + 1, list.size());
        assertTrue("List should contain the inserted element 'alpha'", list.contains("alpha"));

        // Adding the same element again should NOT change the size.
        sizeBefore = list.size();
        list.addIfAbsent("alpha");
        assertEquals("List size should remain unchanged after duplicate insertion", sizeBefore, list.size());

        // Adding a different element should increase the size again.
        sizeBefore = list.size();
        list.addIfAbsent("beta");
        assertEquals("List size should increase by 1 after inserting a distinct element", sizeBefore + 1, list.size());
        assertTrue("List should contain the newly added element 'beta'", list.contains("beta"));

        // Verify that null can be added once and is treated like any other element.
        sizeBefore = list.size();
        list.addIfAbsent(null);
        assertEquals("List size should increase by 1 after adding null", sizeBefore + 1, list.size());
        assertTrue("List should contain null after insertion", list.contains(null));

        // Adding null again should be rejected (size unchanged).
        sizeBefore = list.size();
        list.addIfAbsent(null);
        assertEquals("List size should remain unchanged after duplicate null insertion", sizeBefore, list.size());
    }
}
