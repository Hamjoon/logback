package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() {
        // Create an empty COWArrayList. The concrete Logback implementation
        // does not provide a no‑arg constructor, so we initialise it with an
        // empty array of the appropriate type.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        // First addition of a new element should succeed
        list.addIfAbsent("first");
        assertTrue("List should contain the element after first addIfAbsent", list.contains("first"));
        int sizeAfterFirstAdd = list.size();
        assertEquals("Size should be 1 after adding a single element", 1, sizeAfterFirstAdd);

        // Adding the same element again must not change the list
        list.addIfAbsent("first");
        assertEquals("Size must remain unchanged when adding an existing element", sizeAfterFirstAdd, list.size());
        assertEquals("List should still contain only one occurrence of the element", 1,
                list.stream().filter(e -> "first".equals(e)).count());

        // Adding a different element should increase the size
        list.addIfAbsent("second");
        assertTrue("List should contain the second element after addIfAbsent", list.contains("second"));
        assertEquals("Size should be 2 after adding a distinct element", 2, list.size());

        // Adding null for the first time should be allowed
        list.addIfAbsent(null);
        assertTrue("List should contain null after first addIfAbsent(null)", list.contains(null));
        int sizeAfterNullAdd = list.size();
        assertEquals("Size should be 3 after adding null", 3, sizeAfterNullAdd);

        // Adding null again must not change the list
        list.addIfAbsent(null);
        assertEquals("Size must remain unchanged when adding null a second time", sizeAfterNullAdd, list.size());
    }
}
