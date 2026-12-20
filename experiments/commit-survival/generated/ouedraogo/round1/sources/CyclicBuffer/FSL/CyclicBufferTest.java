package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNonPositiveSize() {
        new CyclicBuffer<String>(0);
    }

    @Test
    public void testConstructorAcceptsPositiveSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    // ----------------------------------------------------------------------
    // Basic add / get(int) behavior
    // ----------------------------------------------------------------------
    @Test
    public void testAddAndGetWithinCapacity() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("A");
        cb.add("B");
        assertEquals(2, cb.length());
        assertEquals("A", cb.get(0));
        assertEquals("B", cb.get(1));
        assertNull(cb.get(2)); // out of range
    }

    @Test
    public void testGetWithInvalidIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        cb.add("X");
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // only index 0 is valid
    }

    // ----------------------------------------------------------------------
    // Wrap‑around behavior when buffer overflows
    // ----------------------------------------------------------------------
    @Test
    public void testWrapAroundOverwriteOldest() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("1");
        cb.add("2");
        cb.add("3"); // buffer is now full: [1,2,3]
        cb.add("4"); // should overwrite "1"
        assertEquals(3, cb.length());
        assertEquals("2", cb.get(0));
        assertEquals("3", cb.get(1));
        assertEquals("4", cb.get(2));
    }

    // ----------------------------------------------------------------------
    // get() (remove oldest) behavior
    // ----------------------------------------------------------------------
    @Test
    public void testGetRemovesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(4);
        cb.add("first");
        cb.add("second");
        cb.add("third");
        assertEquals(3, cb.length());

        String removed = cb.get(); // should remove "first"
        assertEquals("first", removed);
        assertEquals(2, cb.length());
        assertEquals("second", cb.get(0));
        assertEquals("third", cb.get(1));
    }

    @Test
    public void testGetOnEmptyBufferReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        assertNull(cb.get());
        assertEquals(0, cb.length());
    }

    // ----------------------------------------------------------------------
    // clear() resets the buffer
    // ----------------------------------------------------------------------
    @Test
    public void testClearEmptiesBufferAndResetsState() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("a");
        cb.add("b");
        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        assertNull(cb.get());
    }

    // ----------------------------------------------------------------------
    // asList() returns a snapshot in correct order
    // ----------------------------------------------------------------------
    @Test
    public void testAsListPreservesInsertionOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(5);
        cb.add(10);
        cb.add(20);
        cb.add(30);
        List<Integer> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));
    }

    @Test
    public void testAsListAfterWrapAround() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D"); // overwrites "A"
        List<String> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals("B", list.get(0));
        assertEquals("C", list.get(1));
        assertEquals("D", list.get(2));
    }

    // ----------------------------------------------------------------------
    // Copy constructor creates an independent snapshot
    // ----------------------------------------------------------------------
    @Test
    public void testCopyConstructorCreatesEqualButIndependentBuffer() {
        CyclicBuffer<String> original = new CyclicBuffer<String>(4);
        original.add("one");
        original.add("two");
        original.add("three");

        CyclicBuffer<String> copy = new CyclicBuffer<String>(original);
        // Verify same content
        assertEquals(original.length(), copy.length());
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Mutate original and ensure copy does not change
        original.add("four"); // now original has 4 elements
        assertEquals(3, copy.length());
        assertNull(copy.get(3));
    }

    // ----------------------------------------------------------------------
    // resize() enlarges the buffer while preserving elements
    // ----------------------------------------------------------------------
    @Test
    public void testResizeLargerKeepsExistingElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        cb.add("alpha");
        cb.add("beta");
        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("alpha", cb.get(0));
        assertEquals("beta", cb.get(1));

        // Adding more elements should now be possible without overwriting
        cb.add("gamma");
        cb.add("delta");
        assertEquals(4, cb.length());
        assertEquals("gamma", cb.get(2));
        assertEquals("delta", cb.get(3));
    }

    // ----------------------------------------------------------------------
    // resize() smaller than current length truncates oldest elements
    // ----------------------------------------------------------------------
    @Test
    public void testResizeSmallerTruncatesToNewSizePreservingOldestOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E"); // buffer full with [A,B,C,D,E]

        cb.resize(3); // keep only first 3 (A,B,C)
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("A", cb.get(0));
        assertEquals("B", cb.get(1));
        assertEquals("C", cb.get(2));
        // Ensure that elements beyond new size are discarded
        assertNull(cb.get(3));
    }

    // ----------------------------------------------------------------------
    // resize() to zero empties the buffer
    // ----------------------------------------------------------------------
    @Test
    public void testResizeToZeroEmptiesBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(0);
        assertEquals(0, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        assertNull(cb.get());
    }

    // ----------------------------------------------------------------------
    // resize() with same size is a no‑op
    // ----------------------------------------------------------------------
    @Test
    public void testResizeToSameSizeDoesNothing() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(4);
        cb.add("x");
        cb.add("y");
        int oldLength = cb.length();
        cb.resize(4); // same size as maxSize
        assertEquals(4, cb.getMaxSize());
        assertEquals(oldLength, cb.length());
        assertEquals("x", cb.get(0));
        assertEquals("y", cb.get(1));
    }

    // ----------------------------------------------------------------------
    // resize() with negative size throws IllegalArgumentException
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testResizeNegativeThrowsException() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        cb.resize(-1);
    }

    // ----------------------------------------------------------------------
    // Internal consistency after a series of mixed operations
    // ----------------------------------------------------------------------
    @Test
    public void testMixedOperationsMaintainCorrectState() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("first");
        cb.add("second");
        assertEquals("first", cb.get()); // removes "first"
        cb.add("third");
        cb.add("fourth"); // overwrites "second"
        assertEquals(3, cb.length());

        // Expected order now: ["third","fourth"]
        assertEquals("third", cb.get(0));
        assertEquals("fourth", cb.get(1));
        assertNull(cb.get(2));

        // Remove oldest
        assertEquals("third", cb.get());
        assertEquals(1, cb.length());
        assertEquals("fourth", cb.get(0));
    }

    // ----------------------------------------------------------------------
    // Verify that after clear(), internal indices are reset (no residual data)
    // ----------------------------------------------------------------------
    @Test
    public void testClearResetsInternalIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        cb.add("a");
        cb.add("b");
        cb.clear();
        cb.add("c");
        assertEquals(1, cb.length());
        assertEquals("c", cb.get(0));
        assertNull(cb.get(1));
    }
}
