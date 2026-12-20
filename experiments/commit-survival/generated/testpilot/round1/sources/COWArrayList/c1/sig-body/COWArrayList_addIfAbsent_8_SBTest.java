package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class COWArrayList_addIfAbsent_8_SBTest {

    @Test
    public void testAddIfAbsent() throws Exception {
        // create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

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
