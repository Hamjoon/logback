package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

/**
 * Tests for {@link CyclicBuffer#asList()}.
 */
public class CyclicBuffer_asList_6_STest {

    @Test
    public void testAsList() {
        // Create a cyclic buffer with capacity 2
        CyclicBuffer<String> buffer = new CyclicBuffer<>(2);

        // Fill the buffer with three elements; the first one should be overwritten
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Obtain a snapshot list
        List<String> snapshot = buffer.asList();

        // The snapshot must contain exactly the two most recent elements, in insertion order
        assertEquals("Snapshot size should match buffer capacity", 2, snapshot.size());
        assertEquals("second", snapshot.get(0));
        assertEquals("third", snapshot.get(1));

        // The returned list is mutable (it is a copy of the buffer's contents).
        // Modifying the snapshot must NOT affect the original buffer.
        snapshot.add("fourth");
        assertEquals("Snapshot should now contain three elements after modification", 3, snapshot.size());
        assertEquals("fourth", snapshot.get(2));

        // Verify that the original buffer state is unchanged after modifying the snapshot
        assertEquals("Buffer length must remain unchanged", 2, buffer.length());
        assertEquals("second", buffer.get(0));
        assertEquals("third", buffer.get(1));
    }
}
