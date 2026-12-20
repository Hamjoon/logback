package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectZeroSize() {
        new CyclicBuffer<Object>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativeSize() {
        new CyclicBuffer<Object>(-5);
    }

    // ----------------------------------------------------------------------
    // Basic add / get / length behavior
    // ----------------------------------------------------------------------
    @Test
    public void addAndGetBasicOperations() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        assertEquals(0, cb.length());

        cb.add("a");
        cb.add("b");
        cb.add("c");

        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // out‑of‑range indexes
        assertNull(cb.get(-1));
        assertNull(cb.get(3));
    }

    // ----------------------------------------------------------------------
    // Overwrite behavior when buffer is full
    // ----------------------------------------------------------------------
    @Test
    public void addWhenFullOverwritesOldest() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        // Buffer is full now; next add overwrites the oldest ("a")
        cb.add("d");

        assertEquals(3, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
        assertEquals("d", cb.get(2));

        // Removing elements with get()
        assertEquals("b", cb.get()); // removes oldest
        assertEquals(2, cb.length());
        assertEquals("c", cb.get(0));
        assertEquals("d", cb.get(1));
    }

    // ----------------------------------------------------------------------
    // clear() resets the buffer
    // ----------------------------------------------------------------------
    @Test
    public void clearResetsAllState() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        assertEquals(3, cb.length());

        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get());
        assertNull(cb.get(0));
        assertEquals(4, cb.getMaxSize());
    }

    // ----------------------------------------------------------------------
    // asList() returns elements in correct order
    // ----------------------------------------------------------------------
    @Test
    public void asListReflectsCurrentOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("first");
        cb.add("second");
        cb.add("third");

        List<String> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));
    }

    // ----------------------------------------------------------------------
    // Copy constructor creates an independent snapshot
    // ----------------------------------------------------------------------
    @Test
    public void copyConstructorCreatesIndependentCopy() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("x");
        original.add("y");
        original.add("z");

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // Verify structural equality
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.length(), copy.length());
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Modify original and ensure copy does NOT change
        original.add("new"); // overwrites "x"
        assertEquals("y", copy.get(0)); // still "x" should be present in copy
        assertEquals("x", copy.get(0));
        assertEquals(3, copy.length());
    }

    // ----------------------------------------------------------------------
    // resize() to a larger capacity retains elements
    // ----------------------------------------------------------------------
    @Test
    public void resizeLargerKeepsExistingElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(10);
        cb.add(20);
        assertEquals(2, cb.length());

        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));

        // Adding more elements up to the new capacity works
        cb.add(30);
        cb.add(40);
        cb.add(50);
        assertEquals(5, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(50), cb.get(4));
    }

    // ----------------------------------------------------------------------
    // resize() to a smaller capacity discards newest elements (keeps oldest)
    // ----------------------------------------------------------------------
    @Test
    public void resizeSmallerKeepsOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A"); // oldest
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E"); // newest

        // Resize to 3 – should keep "A","B","C"
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("A", cb.get(0));
        assertEquals("B", cb.get(1));
        assertEquals("C", cb.get(2));

        // Verify that the discarded elements are no longer accessible
        assertNull(cb.get(3));
    }

    // ----------------------------------------------------------------------
    // resize() with newSize equal to current number of elements does nothing
    // ----------------------------------------------------------------------
    @Test
    public void resizeEqualToNumElemsIsNoOp() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1);
        cb.add(2);
        cb.add(3); // numElems == 3

        int originalMaxSize = cb.getMaxSize();
        cb.resize(3); // same as numElems

        // No change expected
        assertEquals(originalMaxSize, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(1), cb.get(0));
        assertEquals(Integer.valueOf(2), cb.get(1));
        assertEquals(Integer.valueOf(3), cb.get(2));
    }

    // ----------------------------------------------------------------------
    // resize() with negative size throws IllegalArgumentException
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void resizeNegativeSizeThrowsException() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    // ----------------------------------------------------------------------
    // Adding null values should be allowed and counted
    // ----------------------------------------------------------------------
    @Test
    public void addNullValuesAreHandledCorrectly() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add(null);
        cb.add("present");
        assertEquals(2, cb.length());

        assertNull(cb.get(0));
        assertEquals("present", cb.get(1));

        // Removing the null element with get()
        assertNull(cb.get()); // should return null (the stored null)
        assertEquals(1, cb.length());
        assertEquals("present", cb.get(0));
    }

    // ----------------------------------------------------------------------
    // get() removes and returns the oldest element, shifting internal pointers
    // ----------------------------------------------------------------------
    @Test
    public void getRemovesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("old");
        cb.add("mid");
        cb.add("new");

        // First removal
        String removed = cb.get();
        assertEquals("old", removed);
        assertEquals(2, cb.length());
        assertEquals("mid", cb.get(0));
        assertEquals("new", cb.get(1));

        // Second removal
        removed = cb.get();
        assertEquals("mid", removed);
        assertEquals(1, cb.length());
        assertEquals("new", cb.get(0));

        // Final removal
        removed = cb.get();
        assertEquals("new", removed);
        assertEquals(0, cb.length());
        assertNull(cb.get());
    }
}
