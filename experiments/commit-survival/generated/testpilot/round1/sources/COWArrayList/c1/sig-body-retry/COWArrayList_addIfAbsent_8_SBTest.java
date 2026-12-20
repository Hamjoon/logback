package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() throws Exception {
        // COWArrayList does not provide a zero‑arg constructor in this version,
        // so we create it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // initially empty
        assertEquals(0, list.size());

        // add a new element – should be present and size becomes 1
        list.addIfAbsent("first");
        assertEquals(1, list.size());
        assertTrue(list.contains("first"));

        // add the same element again – size must stay unchanged (no duplicate)
        list.addIfAbsent("first");
        assertEquals(1, list.size());

        // add a different element – size should increase
        list.addIfAbsent("second");
        assertEquals(2, list.size());
        assertTrue(list.contains("second"));

        // verify that the internal stale flag was set by addIfAbsent
        Field staleField = COWArrayList.class.getDeclaredField("stale");
        staleField.setAccessible(true);
        boolean stale = (boolean) staleField.get(list);
        assertTrue("COWArrayList should be marked as stale after addIfAbsent", stale);
    }
}
