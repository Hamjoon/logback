package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_add_9_SBTest {

    @Test
    public void testAdd() {
        COWArrayList<String> list = new COWArrayList<>();

        // first addition
        boolean result = list.add("first");
        assertTrue("add should return true", result);
        assertEquals("size should be 1 after first add", 1, list.size());
        assertEquals("element at index 0 should be 'first'", "first", list.get(0));

        // second addition
        result = list.add("second");
        assertTrue("add should return true for second element", result);
        assertEquals("size should be 2 after second add", 2, list.size());
        assertEquals("element at index 1 should be 'second'", "second", list.get(1));
    }
}
