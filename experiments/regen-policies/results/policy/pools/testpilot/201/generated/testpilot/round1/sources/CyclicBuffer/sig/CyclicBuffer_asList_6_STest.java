package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBuffer_asList_6_STest {

    @Test
    public void testAsList() {
        // 1. Empty buffer should yield an empty list
        CyclicBuffer<String> empty = new CyclicBuffer<>(2);
        List<String> emptyList = empty.asList();
        assertTrue("List from empty buffer must be empty", emptyList.isEmpty());

        // 2. Fill the buffer up to its capacity and verify order
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        List<String> firstSnapshot = cb.asList();
        assertThat("Buffer should contain elements in insertion order",
                firstSnapshot, Matchers.contains("a", "b", "c"));

        // 3. Add one more element to cause overflow; oldest element should be dropped
        cb.add("d");
        List<String> secondSnapshot = cb.asList();
        assertThat("After overflow the oldest element is discarded",
                secondSnapshot, Matchers.contains("b", "c", "d"));

        // 4. Verify that the returned list is a copy (modifying it does not affect the buffer)
        secondSnapshot.add("e"); // mutate the snapshot
        List<String> thirdSnapshot = cb.asList();
        assertThat("Modifying the snapshot must not affect the buffer contents",
                thirdSnapshot, Matchers.contains("b", "c", "d"));
        assertEquals("Buffer size must remain unchanged after snapshot mutation", 3, thirdSnapshot.size());
    }
}
