package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBuffer}.
 *
 * The tests are written from the perspective of three “experts”:
 *   1. Constructor & basic invariants
 *   2. Normal operation (add, get, get(), asList, clear, length)
 *   3. Resizing behaviour and edge‑case handling
 *
 * Each expert contributed at least one test per public method; the final
 * suite aggregates all of them.
 */
public class CyclicBufferTest {

    // -------------------------------------------------------------------------
    // 1. Construction & basic validation
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNonPositiveSize() {
        new CyclicBuffer<String>(0);
    }

    @Test
    public void constructorShouldInitializeEmptyBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get()); // nothing to retrieve
    }

    @Test
    public void copyConstructorShouldDuplicateState() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("A");
        original.add("B");
        original.add("C"); // buffer full now

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // verify structural attributes
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.length(), copy.length());

        // verify logical content (order must be identical)
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // mutating the copy must not affect the original
        copy.add("D");
        assertEquals(3, original.length()); // original unchanged
        assertEquals(3, copy.length());     // copy still respects maxSize (oldest overwritten)
    }

    // -------------------------------------------------------------------------
    // 2. Normal operation (add, get, pop, clear, asList, length)
    // -------------------------------------------------------------------------

    @Test
    public void addAndGetSimpleSequence() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("first");
        cb.add("second");
        cb.add("third");

        assertEquals(3, cb.length());
        assertEquals("first", cb.get(0));
        assertEquals("second", cb.get(1));
        assertEquals("third", cb.get(2));
    }

    @Test
    public void getReturnsNullWhenIndexOutOfRange() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("only");
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // index == length
        assertNull(cb.get(100));
    }

    @Test
    public void addBeyondCapacityOverwritesOldestElement() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        // buffer is full now: [1,2,3] (1 is oldest)
        cb.add(4); // should overwrite 1
        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));
    }

    @Test
    public void getRemovesOldestElementAndShiftsBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        String first = cb.get(); // removes "a"
        assertEquals("a", first);
        assertEquals(2, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));

        // subsequent removals
        assertEquals("b", cb.get());
        assertEquals("c", cb.get());
        assertNull(cb.get()); // now empty
    }

    @Test
    public void clearResetsBufferToInitialState() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        assertEquals(2, cb.length());

        cb.clear();

        assertEquals(0, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertNull(cb.get(0));
        assertNull(cb.get()); // nothing to pop
    }

    @Test
    public void asListReturnsElementsInCorrectOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("x");
        cb.add("y");
        cb.add("z");
        List<String> list = cb.asList();
        assertThat(list, contains("x", "y", "z"));
    }

    @Test
    public void asListWorksWhenBufferHasWrappedAround() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4); // overwrites 1, buffer now [2,3,4]
        List<Integer> list = cb.asList();
        assertThat(list, contains(2, 3, 4));
    }

    // -------------------------------------------------------------------------
    // 3. Resizing behaviour & edge cases
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void resizeShouldRejectNegativeSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.resize(-5);
    }

    @Test
    public void resizeToLargerCapacityPreservesElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("alpha");
        cb.add("beta");
        cb.resize(5); // grow

        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("alpha", cb.get(0));
        assertEquals("beta", cb.get(1));

        // further additions should use the new space
        cb.add("gamma");
        cb.add("delta");
        assertEquals(4, cb.length());
        assertThat(cb.asList(), contains("alpha", "beta", "gamma", "delta"));
    }

    @Test
    public void resizeToSmallerCapacityTruncatesOldestElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(10);
        cb.add(20);
        cb.add(30);
        cb.add(40);
        cb.add(50); // buffer full: [10,20,30,40,50]

        cb.resize(3); // should keep the 3 newest: 30,40,50

        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains(30, 40, 50));
    }

    @Test
    public void resizeToSameSizeLeavesBufferUnchanged() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("one");
        cb.add("two");
        cb.resize(3); // no-op

        assertEquals(3, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("one", "two"));
    }

    @Test
    public void resizeWhenBufferIsEmptyShouldSimplyChangeCapacity() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        assertEquals(0, cb.length());

        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertEquals(0, cb.length());

        // now add elements up to new capacity
        cb.add("a");
        cb.add("b");
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("a", "b"));
    }

    @Test
    public void resizeHandlesWrapAroundCorrectly() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1); // idx 0
        cb.add(2); // idx 1
        cb.add(3); // idx 2
        cb.add(4); // idx 3 (full)
        cb.add(5); // overwrites 1, buffer now [2,3,4,5] with internal first=1, last=0

        // now shrink to 2: should keep newest two elements (4,5)
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains(4, 5));
    }
}
