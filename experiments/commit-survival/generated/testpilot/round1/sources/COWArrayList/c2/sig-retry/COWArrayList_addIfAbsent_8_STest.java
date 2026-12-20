package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_addIfAbsent_8_STest {

    @Test
    public void testAddIfAbsent() {
        // Use explicit generic type on the constructor – the diamond operator is not supported
        COWArrayList<String> list = new COWArrayList<String>();

        // first addition of a new element should succeed
        list.addIfAbsent("first");
        assertEquals("List size should be 1 after first addition", 1, list.size());
        assertTrue("List should contain the added element", list.contains("first"));

        // adding the same element again should be ignored
        list.addIfAbsent("first");
        assertEquals("List size should remain 1 after duplicate addition", 1, list.size());

        // adding a different element should succeed
        list.addIfAbsent("second");
        assertEquals("List size should be 2 after adding a second distinct element", 2, list.size());
        assertTrue("List should contain the second element", list.contains("second"));

        // null handling: first null should be added, second null should be ignored
        list.addIfAbsent(null);
        assertEquals("List size should be 3 after adding null", 3, list.size());
        assertTrue("List should contain null", list.contains(null));

        list.addIfAbsent(null);
        assertEquals("List size should remain 3 after duplicate null addition", 3, list.size());
    }
}
