package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Test for {@link COWArrayList#addIfAbsent(Object)}.
 *
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor.  The class requires an underlying {@code List}
 * instance to be supplied.  Supplying a fresh {@code ArrayList} fixes the
 * compilation error while preserving the original test logic.
 */
public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() {
        // Create an empty COWArrayList backed by a regular ArrayList
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Verify it starts empty
        assertEquals(0, list.size());

        // Add a new element – should be added
        list.addIfAbsent("first");
        assertEquals(1, list.size());
        assertTrue(list.contains("first"));

        // Add the same element again – size must stay unchanged
        list.addIfAbsent("first");
        assertEquals(1, list.size());

        // Add a different element – should increase size
        list.addIfAbsent("second");
        assertEquals(2, list.size());
        assertTrue(list.contains("second"));
    }
}
