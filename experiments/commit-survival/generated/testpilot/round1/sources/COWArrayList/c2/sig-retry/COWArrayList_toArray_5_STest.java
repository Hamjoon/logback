package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_toArray_5_STest {

    @Test
    public void testToArray() {
        // 1. Verify toArray on a populated list returns a correct snapshot
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        Object[] snapshot = list.toArray();
        assertEquals("Snapshot size should match list size", 3, snapshot.length);
        assertArrayEquals("Snapshot content must match list order", new Object[]{"a", "b", "c"}, snapshot);

        // 2. Verify the returned array is a copy – mutating it does not affect the list
        snapshot[0] = "z";
        assertEquals("Original list must remain unchanged after array mutation", "a", list.get(0));

        // 3. Verify that subsequent modifications to the list are reflected in a new array
        list.add("d");
        Object[] newSnapshot = list.toArray();
        assertEquals("New snapshot size should reflect added element", 4, newSnapshot.length);
        assertEquals("Last element should be the newly added value", "d", newSnapshot[3]);

        // 4. Verify toArray on an empty COWArrayList returns an empty array
        COWArrayList<Integer> emptyList = new COWArrayList<Integer>();
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);
    }
}
