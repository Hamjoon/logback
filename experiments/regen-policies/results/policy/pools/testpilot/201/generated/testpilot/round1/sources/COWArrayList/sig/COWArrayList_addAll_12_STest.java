package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public class COWArrayList_addAll_12_STest {

    @Test
    public void testAddAll() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();
        assertTrue("List should start empty", list.isEmpty());

        // 1. Adding an empty collection should return false and leave the list unchanged
        Collection<String> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(empty);
        assertFalse("addAll on empty collection must return false", emptyResult);
        assertTrue("List should still be empty after adding empty collection", list.isEmpty());

        // 2. Adding a non‑empty collection should return true and copy all elements
        List<String> source = new ArrayList<>();
        source.add("alpha");
        source.add("beta");
        boolean result = list.addAll(source);
        assertTrue("addAll on non‑empty collection must return true", result);
        assertEquals("List size should reflect added elements", 2, list.size());
        assertEquals("First element should be 'alpha'", "alpha", list.get(0));
        assertEquals("Second element should be 'beta'", "beta", list.get(1));

        // 3. Modifying the source collection after addAll must NOT affect the COWArrayList
        source.add("gamma");
        assertEquals("List size must remain unchanged after source modification", 2, list.size());
        assertFalse("List must not contain 'gamma' added later to source", list.contains("gamma"));
    }
}
