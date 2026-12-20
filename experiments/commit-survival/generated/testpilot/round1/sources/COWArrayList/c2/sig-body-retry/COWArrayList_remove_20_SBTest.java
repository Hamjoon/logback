package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#remove(int)}.
 */
public class COWArrayList_remove_20_SBTest {

    @Test
    public void testRemove() throws Exception {
        // arrange – create a list with three elements
        // COWArrayList does not have a zero‑argument constructor in this version,
        // so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // pre‑condition: the list is not marked as stale
        assertFalse("list should not be stale before removal",
                (boolean) getPrivateField(list, "stale"));

        // act – remove the element at index 1
        String removed = list.remove(1);

        // assert – the returned element is correct
        assertEquals("b", removed);

        // assert – the list now contains the remaining elements in order
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // assert – the list has been marked as stale after the mutation
        assertTrue("list should be stale after removal",
                (boolean) getPrivateField(list, "stale"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
