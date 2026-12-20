// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// ch.qos.logback.core.util.COWArrayList
// public Object[] toArray()
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_toArray_5_STest {

    @Test
    public void testToArray() {
        // 1. Verify that an empty COWArrayList returns an empty array.
        // COWArrayList does not provide a zero‑argument constructor, so we
        // initialise it with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Object[] emptyArray = list.toArray();
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);

        // 2. Populate the list and obtain a snapshot via toArray().
        list.add("a");
        list.add("b");
        list.add("c");
        Object[] snapshot = list.toArray();

        // 3. The snapshot must contain all elements in insertion order.
        assertEquals("Snapshot should have three elements", 3, snapshot.length);
        assertEquals("First element should be 'a'", "a", snapshot[0]);
        assertEquals("Second element should be 'b'", "b", snapshot[1]);
        assertEquals("Third element should be 'c'", "c", snapshot[2]);

        // 4. Modifying the returned array must not affect the original list (copy‑on‑write semantics).
        snapshot[0] = "x";
        assertEquals("List element should remain unchanged after array mutation", "a", list.get(0));

        // 5. After mutating the list, a new call to toArray() must reflect the latest state.
        list.add("d");
        Object[] updatedSnapshot = list.toArray();
        assertEquals("Updated snapshot should have four elements", 4, updatedSnapshot.length);
        assertEquals("Elements must retain original order with new element at the end", "a", updatedSnapshot[0]);
        assertEquals("Elements must retain original order with new element at the end", "b", updatedSnapshot[1]);
        assertEquals("Elements must retain original order with new element at the end", "c", updatedSnapshot[2]);
        assertEquals("Newly added element should be present", "d", updatedSnapshot[3]);
    }
}
