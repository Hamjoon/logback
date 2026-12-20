package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBuffer#resize(int)}.
 */
public class CyclicBuffer_resize_8_SBDTest {

    @Test
    public void testResize() {
        // -----------------------------------------------------------------
        // 1. Initialise a buffer of size 3 and fill it.
        // -----------------------------------------------------------------
        CyclicBuffer<Integer> buffer = new CyclicBuffer<>(3);
        buffer.add(1);
        buffer.add(2);
        buffer.add(3);

        assertEquals(Integer.valueOf(1), buffer.get(0));
        assertEquals(Integer.valueOf(2), buffer.get(1));
        assertEquals(Integer.valueOf(3), buffer.get(2));

        // -----------------------------------------------------------------
        // 2. Resize to a larger capacity (5) and verify existing elements
        //    are still present and that new elements can be added.
        // -----------------------------------------------------------------
        buffer.resize(5);
        // existing elements must stay unchanged
        assertEquals(Integer.valueOf(1), buffer.get(0));
        assertEquals(Integer.valueOf(2), buffer.get(1));
        assertEquals(Integer.valueOf(3), buffer.get(2));

        // add two more elements – they should occupy the new slots
        buffer.add(4);
        buffer.add(5);
        assertEquals(Integer.valueOf(4), buffer.get(3));
        assertEquals(Integer.valueOf(5), buffer.get(4));

        // -----------------------------------------------------------------
        // 3. Resize to a smaller capacity (2). According to the implementation,
        //    the oldest elements are retained (the first two in this case).
        // -----------------------------------------------------------------
        buffer.resize(2);
        assertEquals(Integer.valueOf(1), buffer.get(0));
        assertEquals(Integer.valueOf(2), buffer.get(1));

        // The buffer is now full (size == maxSize). Adding another element
        // should overwrite the oldest one (behaviour of CyclicBuffer.add).
        buffer.add(99);
        // After the overwrite the element at index 0 becomes the former
        // element at index 1 (value 2) and index 1 becomes the newly added 99.
        assertEquals(Integer.valueOf(2), buffer.get(0));
        assertEquals(Integer.valueOf(99), buffer.get(1));

        // -----------------------------------------------------------------
        // 4. Verify that a negative size triggers IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            buffer.resize(-1);
            fail("Expected IllegalArgumentException for negative resize value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Negative"));
        }
    }
}
