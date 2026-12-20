package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    // -------------------------------------------------------------------------
    // Constructor validation
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectZeroSize() {
        new CyclicBuffer<Integer>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativeSize() {
        new CyclicBuffer<Integer>(-5);
    }

    @Test
    public void constructorShouldAcceptPositiveSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    // -------------------------------------------------------------------------
    // Basic add / get / get() / clear behaviour
    // -------------------------------------------------------------------------

    @Test
    public void addAndGetShouldWorkWithinCapacity() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(10);
        cb.add(20);
        cb.add(30);

        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));
        assertEquals(Integer.valueOf(30), cb.get(2));

        // get() removes the oldest element
        Integer oldest = cb.get();
        assertEquals(Integer.valueOf(10), oldest);
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(20), cb.get(0));
    }

    @Test
    public void getShouldReturnNullForInvalidIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("a");
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // only index 0 is valid
        assertNull(cb.get(100));
    }

    @Test
    public void getShouldReturnNullWhenBufferIsEmpty() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(3);
        assertNull(cb.get()); // nothing to remove
    }

    @Test
    public void clearShouldResetBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("x");
        cb.add("y");
        assertEquals(2, cb.length());
        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get()); // still empty after clear
        // After clear we can reuse the buffer normally
        cb.add("z");
        assertEquals(1, cb.length());
        assertEquals("z", cb.get(0));
    }

    // -------------------------------------------------------------------------
    // Overwrite behaviour when capacity is exceeded
    // -------------------------------------------------------------------------

    @Test
    public void addShouldOverwriteOldestWhenFull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        // buffer now full: [1,2,3]
        cb.add(4); // should overwrite 1
        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));

        cb.add(5); // overwrite 2
        assertEquals(Integer.valueOf(3), cb.get(0));
        assertEquals(Integer.valueOf(4), cb.get(1));
        assertEquals(Integer.valueOf(5), cb.get(2));
    }

    // -------------------------------------------------------------------------
    // asList and length
    // -------------------------------------------------------------------------

    @Test
    public void asListShouldReturnElementsInCorrectOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        List<String> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }

    @Test
    public void asListReflectsOverwriteBehaviour() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(10);
        cb.add(20);
        cb.add(30); // overwrites 10
        List<Integer> list = cb.asList();
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(20), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));
    }

    // -------------------------------------------------------------------------
    // Resize tests
    // -------------------------------------------------------------------------

    @Test
    public void resizeLargerShouldPreserveExistingElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second");
        // buffer is full
        cb.resize(4);
        assertEquals(2, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertEquals("first", cb.get(0));
        assertEquals("second", cb.get(1));

        // Adding more elements should use the new capacity
        cb.add("third");
        cb.add("fourth");
        assertEquals(4, cb.length());
        assertEquals("first", cb.get(0));
        assertEquals("second", cb.get(1));
        assertEquals("third", cb.get(2));
        assertEquals("fourth", cb.get(3));
    }

    @Test
    public void resizeSmallerShouldDropOldestElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5); // buffer full [1,2,3,4,5]

        // shrink to size 3 -> should keep the three most recent (3,4,5)
        cb.resize(3);
        assertEquals(3, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertEquals(Integer.valueOf(3), cb.get(0));
        assertEquals(Integer.valueOf(4), cb.get(1));
        assertEquals(Integer.valueOf(5), cb.get(2));
    }

    @Test
    public void resizeToZeroShouldEmptyBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.resize(0);
        assertEquals(0, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get()); // still empty
    }

    @Test(expected = IllegalArgumentException.class)
    public void resizeShouldRejectNegativeSize() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    @Test
    public void resizeToSameSizeShouldLeaveBufferUnchanged() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");
        cb.resize(3); // same size
        assertEquals(3, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("x", cb.get(0));
        assertEquals("y", cb.get(1));
    }

    // -------------------------------------------------------------------------
    // Copy constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void copyConstructorShouldDuplicateState() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(4);
        original.add(100);
        original.add(200);
        original.add(300);
        // create a copy
        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);

        // both should have same size and elements
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.length(), copy.length());
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Modifying the copy must not affect the original
        copy.add(400);
        assertEquals(3, original.length()); // unchanged
        assertEquals(4, copy.length());
        assertNull(original.get(3));
        assertEquals(Integer.valueOf(400), copy.get(3));
    }

    @Test
    public void copyConstructorWithFullBufferShouldPreserveOverwriteOrder() {
        CyclicBuffer<String> original = new CyclicBuffer<>(2);
        original.add("first");
        original.add("second");
        original.add("third"); // overwrites "first"
        // now buffer holds ["second","third"]
        CyclicBuffer<String> copy = new CyclicBuffer<>(original);
        assertEquals(2, copy.length());
        assertEquals("second", copy.get(0));
        assertEquals("third", copy.get(1));
    }

    // -------------------------------------------------------------------------
    // Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void bufferOfSizeOneShouldAlwaysContainOnlyLastAddedElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(1);
        cb.add("a");
        assertEquals(1, cb.length());
        assertEquals("a", cb.get(0));

        cb.add("b"); // overwrites "a"
        assertEquals(1, cb.length());
        assertEquals("b", cb.get(0));
        assertNull(cb.get(-1));
        assertNull(cb.get(1));
    }

    @Test
    public void getShouldNotModifyBufferState() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(7);
        cb.add(8);
        int before = cb.length();
        Integer val = cb.get(0);
        assertEquals(Integer.valueOf(7), val);
        assertEquals(before, cb.length()); // length unchanged
    }

    @Test
    public void getWhenEmptyShouldReturnNullAndLeaveStateIntact() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        assertNull(cb.get());
        assertEquals(0, cb.length());
        cb.add("only");
        assertEquals("only", cb.get());
        assertNull(cb.get()); // now empty again
    }

    @Test
    public void asListOnEmptyBufferReturnsEmptyList() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(5);
        List<Object> list = cb.asList();
        assertTrue(list.isEmpty());
    }
}
