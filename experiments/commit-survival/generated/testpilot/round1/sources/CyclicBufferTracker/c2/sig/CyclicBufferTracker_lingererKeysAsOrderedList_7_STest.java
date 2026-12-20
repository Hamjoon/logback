package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // create a tracker for String messages
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // add two buffers with distinct keys
        CyclicBuffer<String> bufferA = new CyclicBuffer<>(3);
        bufferA.add("msgA1");
        tracker.add("a", bufferA);

        CyclicBuffer<String> bufferB = new CyclicBuffer<>(3);
        bufferB.add("msgB1");
        tracker.add("b", bufferB);

        // remove the first key – it should now appear in the lingerer list
        tracker.remove("a");
        List<String> lingerersAfterFirstRemove = tracker.lingererKeysAsOrderedList();
        assertThat("Lingerer list should contain exactly the removed key 'a'",
                lingerersAfterFirstRemove, contains("a"));

        // remove the second key – the lingerer list should preserve insertion order
        tracker.remove("b");
        List<String> lingerersAfterSecondRemove = tracker.lingererKeysAsOrderedList();
        assertThat("Lingerer list should preserve removal order: first 'a', then 'b'",
                lingerersAfterSecondRemove, contains("a", "b"));

        // re‑add a key that is already lingering; it should be removed from the lingerer list
        CyclicBuffer<String> bufferA2 = new CyclicBuffer<>(3);
        bufferA2.add("msgA2");
        tracker.add("a", bufferA2);
        List<String> lingerersAfterReAdd = tracker.lingererKeysAsOrderedList();
        assertThat("Re‑adding a lingering key should remove it from the lingerer list",
                lingerersAfterReAdd, not(hasItem("a")));
        assertThat("The remaining lingerer should be only 'b'",
                lingerersAfterReAdd, contains("b"));
    }
}
