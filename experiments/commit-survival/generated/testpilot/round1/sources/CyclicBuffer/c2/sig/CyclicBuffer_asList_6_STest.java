package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link CyclicBuffer#asList()}.
 */
public class CyclicBuffer_asList_6_STest {

    @Test
    public void testAsList() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // 1. Empty buffer should yield an empty list
        List<String> empty = buffer.asList();
        assertTrue("List should be empty for a new buffer", empty.isEmpty());

        // 2. Fill the buffer exactly to its capacity
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        List<String> first = buffer.asList();
        assertEquals("List size should match buffer length", 3, first.size());
        assertThat("Elements should be in insertion order", first, Matchers.contains("A", "B", "C"));

        // 3. Add one more element – the oldest element ("A") should be overwritten
        buffer.add("D");
        List<String> second = buffer.asList();
        assertEquals("List size should stay at capacity after overflow", 3, second.size());
        assertThat("Oldest element should be dropped", second, Matchers.contains("B", "C", "D"));

        // 4. Verify that the returned list is a copy (modifying it does not affect the buffer)
        second.set(0, "X"); // mutate the list we just obtained
        List<String> third = buffer.asList();
        assertThat("Buffer content must remain unchanged after external list mutation",
                third, Matchers.contains("B", "C", "D"));

        // 5. The list returned by asList() should be mutable itself (it is a copy)
        third.add("E");
        assertEquals("Modified copy should reflect the addition", 4, third.size());

        // 6. Ensure the buffer itself is still unchanged
        List<String> fourth = buffer.asList();
        assertEquals("Buffer size must still be at capacity", 3, fourth.size());
        assertThat("Buffer content must still be the same after external list changes",
                fourth, Matchers.contains("B", "C", "D"));
    }
}
