package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectZeroSize() {
        new CyclicBuffer<Integer>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativeSize() {
        new CyclicBuffer<String>(-5);
    }

    @Test
    public void constructorCreatesEmptyBufferWithCorrectMaxSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        assertEquals(4, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertTrue(cb.asList().isEmpty());
    }

    // ----------------------------------------------------------------------
    // Basic add / get / get() behavior
    // ----------------------------------------------------------------------
    @Test
    public void addAndGetWithinCapacity() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(10);
        cb.add(20);
        cb.add(30);

        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));
        assertEquals(Integer.valueOf(30), cb.get(2));

        // get() removes the oldest element
        assertEquals(Integer.valueOf(10), cb.get());
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(20), cb.get(0));
    }

    @Test
    public void getReturnsNullForInvalidIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");

        assertNull(cb.get(-1));
        assertNull(cb.get(2)); // index == length
        assertNull(cb.get(100));
    }

    // ----------------------------------------------------------------------
    // Wrap‑around behavior when the buffer becomes full
    // ----------------------------------------------------------------------
    @Test
    public void addOverwritesOldestWhenFull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1); // buffer: [1]
        cb.add(2); // buffer: [1,2]
        cb.add(3); // buffer: [1,2,3] (full)
        cb.add(4); // should overwrite 1 -> buffer: [4,2,3] logically [2,3,4]

        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));

        // get() now returns 2, then 3, then 4
        assertEquals(Integer.valueOf(2), cb.get());
        assertEquals(Integer.valueOf(3), cb.get());
        assertEquals(Integer.valueOf(4), cb.get());
        assertNull(cb.get()); // empty now
    }

    // ----------------------------------------------------------------------
    // asList reflects the logical order of elements
    // ----------------------------------------------------------------------
    @Test
    public void asListReturnsElementsInOldest‑to‑newestOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("first");
        cb.add("second");
        cb.add("third");
        List<String> list = cb.asList();
        assertThat(list, contains("first", "second", "third"));
    }

    @Test
    public void asListAfterWrapAround() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("A");
        cb.add("B"); // buffer full: [A,B]
        cb.add("C"); // overwrites A -> logical order [B,C]
        List<String> list = cb.asList();
        assertThat(list, contains("B", "C"));
    }

    // ----------------------------------------------------------------------
    // clear resets the buffer completely
    // ----------------------------------------------------------------------
    @Test
    public void clearEmptiesBufferAndResetsState() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.clear();

        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        assertTrue(cb.asList().isEmpty());
        // after clear we can reuse the buffer normally
        cb.add(5);
        assertEquals(Integer.valueOf(5), cb.get(0));
    }

    // ----------------------------------------------------------------------
    // Copy‑constructor creates an independent snapshot
    // ----------------------------------------------------------------------
    @Test
    public void copyConstructorCreatesExactSnapshot() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("x");
        original.add("y");
        original.add("z");

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // both buffers should have identical logical content
        assertEquals(original.length(), copy.length());
        assertThat(copy.asList(), contains("x", "y", "z"));

        // modifications to original must not affect the copy
        original.add("new"); // overwrites "x" in original
        assertEquals(3, original.length());
        assertEquals(3, copy.length());
        assertThat(original.asList(), contains("y", "z", "new"));
        assertThat(copy.asList(), contains("x", "y", "z"));
    }

    // ----------------------------------------------------------------------
    // resize – enlarge
    // ----------------------------------------------------------------------
    @Test
    public void resizeLargerKeepsExistingElementsAndAllowsMoreAdds() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3); // full

        cb.resize(5); // enlarge

        assertEquals(5, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains(1, 2, 3));

        // now we can add two more elements without overwriting
        cb.add(4);
        cb.add(5);
        assertEquals(5, cb.length());
        assertThat(cb.asList(), contains(1, 2, 3, 4, 5));
    }

    // ----------------------------------------------------------------------
    // resize – shrink (truncate older elements)
    // ----------------------------------------------------------------------
    @Test
    public void resizeSmallerTruncatesToOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E"); // buffer full, logical order A..E

        cb.resize(3); // shrink to 3

        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        // According to implementation, the three *oldest* elements are kept
        assertThat(cb.asList(), contains("A", "B", "C"));
        // Adding more elements now respects the new size
        cb.add("X"); // overwrites "A"
        assertThat(cb.asList(), contains("B", "C", "X"));
    }

    // ----------------------------------------------------------------------
    // resize to zero (valid) clears the buffer
    // ----------------------------------------------------------------------
    @Test
    public void resizeToZeroEmptiesBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(99);
        cb.resize(0);
        assertEquals(0, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertTrue(cb.asList().isEmpty());
    }

    // ----------------------------------------------------------------------
    // resize to the same size does nothing
    // ----------------------------------------------------------------------
    @Test
    public void resizeToSameSizeLeavesBufferUnchanged() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("one");
        cb.add("two");
        cb.resize(4); // no-op

        assertEquals(4, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("one", "two"));
    }

    // ----------------------------------------------------------------------
    // getMaxSize returns the current capacity
    // ----------------------------------------------------------------------
    @Test
    public void getMaxSizeReflectsCurrentCapacityAfterResizes() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        assertEquals(3, cb.getMaxSize());
        cb.resize(6);
        assertEquals(6, cb.getMaxSize());
        cb.resize(1);
        assertEquals(1, cb.getMaxSize());
    }

    // ----------------------------------------------------------------------
    // Internal consistency after a series of operations
    // ----------------------------------------------------------------------
    @Test
    public void complexSequenceMaintainsCorrectOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10); // [10]
        cb.add(20); // [10,20]
        cb.add(30); // [10,20,30]
        cb.add(40); // overwrites 10 -> [20,30,40]
        assertThat(cb.asList(), contains(20, 30, 40));

        // remove oldest
        assertEquals(Integer.valueOf(20), cb.get()); // now [30,40]
        assertEquals(2, cb.length());

        // add more
        cb.add(50); // [30,40,50]
        assertThat(cb.asList(), contains(30, 40, 50));

        // resize smaller than current length
        cb.resize(2); // keep oldest two -> [30,40]
        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains(30, 40));
    }
}
