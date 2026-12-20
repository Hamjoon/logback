package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class COWArrayList_remove_10_STest {

    @Test
    public void testRemove() {
        // COWArrayList does not provide a no‑arg constructor, so we initialise it with an empty collection
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // remove an existing element
        assertTrue("remove should return true for an existing element", list.remove("beta"));
        assertEquals(2, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));

        // attempt to remove a non‑existing element
        assertFalse("remove should return false for a non‑existing element", list.remove("delta"));
        assertEquals(2, list.size());
        assertThat(list, contains("alpha", "gamma"));

        // remove null when null is not present
        assertFalse(list.remove(null));

        // add null and then remove it
        list.add(null);
        assertEquals(3, list.size());
        assertTrue(list.remove(null));
        assertEquals(2, list.size());
        assertThat(list, not(hasItem(nullValue())));
    }
}
