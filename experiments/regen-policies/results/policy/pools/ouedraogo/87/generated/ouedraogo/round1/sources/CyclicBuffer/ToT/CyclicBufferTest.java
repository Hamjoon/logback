package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBuffer}.
 *
 * The tests are organised as if three independent experts contributed one test
 * per public method, then refined the suite together.
 *
 * @author  Test‑suite author
 */
public class CyclicBufferTest {

    /* --------------------------------------------------------------------- */
    /*  Constructor & basic invariants (Expert 1)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorShouldRejectNonPositiveSize() {
        try {
            new CyclicBuffer<Integer>(0);
            fail("Expected IllegalArgumentException for size 0");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("not a positive integer"));
        }

        try {
            new CyclicBuffer<String>(-5);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("not a positive integer"));
        }
    }

    @Test
    public void constructorShouldCreateEmptyBufferWithCorrectMaxSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test
    public void copyConstructorCreatesIndependentClone() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(4);
        original.add(10);
        original.add(20);
        original.add(30);

        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
        // Both buffers have the same content initially
        assertEquals(original.length(), copy.length());
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Mutating the original does not affect the copy
        original.add(40);
        assertEquals(4, original.length());
        assertEquals(3, copy.length()); // unchanged
        assertNull(copy.get(3));
    }

    /* --------------------------------------------------------------------- */
    /*  add(..) and internal wrap‑around (Expert 2)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addShouldStoreElementsInOrderUntilFull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("A");
        cb.add("B");
        cb.add("C");

        assertEquals(3, cb.length());
        assertEquals("A", cb.get(0));
        assertEquals("B", cb.get(1));
        assertEquals("C", cb.get(2));
    }

    @Test
    public void addShouldOverwriteOldestWhenBufferIsFull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3); // buffer is now full
        cb.add(4); // should overwrite '1'

        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));
    }

    @Test
    public void addShouldHandleMultipleWrapArounds() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second"); // full
        cb.add("third");  // overwrites "first"
        cb.add("fourth"); // overwrites "second"

        assertEquals(2, cb.length());
        assertEquals("third", cb.get(0));
        assertEquals("fourth", cb.get(1));
    }

    /* --------------------------------------------------------------------- */
    /*  get(int) – bounds checking (Expert 3)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void getShouldReturnNullForNegativeIndex() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        assertNull(cb.get(-1));
    }

    @Test
    public void getShouldReturnNullForIndexEqualToLength() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        assertNull(cb.get(1)); // length is 1
    }

    @Test
    public void getShouldReturnCorrectElementForValidIndex() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        for (int i = 0; i < 5; i++) {
            cb.add(i * 10);
        }
        for (int i = 0; i < 5; i++) {
            assertEquals(Integer.valueOf(i * 10), cb.get(i));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  get() – removal semantics                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void getShouldRemoveAndReturnOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("old1");
        cb.add("old2");
        cb.add("old3");

        String removed = cb.get(); // should remove "old1"
        assertEquals("old1", removed);
        assertEquals(2, cb.length());
        assertEquals("old2", cb.get(0));
        assertEquals("old3", cb.get(1));
    }

    @Test
    public void getOnEmptyBufferShouldReturnNull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        assertNull(cb.get());
    }

    /* --------------------------------------------------------------------- */
    /*  clear – resets internal state                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void clearShouldResetBufferToEmptyState() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.clear();

        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        assertEquals(4, cb.getMaxSize()); // maxSize unchanged
    }

    /* --------------------------------------------------------------------- */
    /*  asList – returns snapshot in logical order                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void asListShouldReflectCurrentLogicalOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(100);
        cb.add(200);
        cb.add(300);
        List<Integer> snapshot = cb.asList();
        assertThat(snapshot, contains(100, 200, 300));

        // Overwrite oldest and check order again
        cb.add(400);
        snapshot = cb.asList();
        assertThat(snapshot, contains(200, 300, 400));
    }

    /* --------------------------------------------------------------------- */
    /*  length – size reporting                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void lengthShouldReportNumberOfStoredElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        assertEquals(0, cb.length());
        cb.add("x");
        assertEquals(1, cb.length());
        cb.add("y");
        assertEquals(2, cb.length());
        cb.add("z"); // overwrites "x"
        assertEquals(2, cb.length());
    }

    /* --------------------------------------------------------------------- */
    /*  resize – various scenarios                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void resizeToLargerShouldPreserveElementsAndAdjustIndices() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(1);
        cb.add(2);
        cb.resize(5); // enlarge

        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(1), cb.get(0));
        assertEquals(Integer.valueOf(2), cb.get(1));

        // Adding more elements should work without overwriting existing ones
        cb.add(3);
        cb.add(4);
        cb.add(5);
        assertEquals(5, cb.length());
        assertThat(cb.asList(), contains(1, 2, 3, 4, 5));
    }

    @Test
    public void resizeToSmallerShouldTruncateOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d");
        cb.add("e"); // buffer full

        // Resize to 3, expect only the three newest ("c","d","e")
        cb.resize(3);
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains("c", "d", "e"));
    }

    @Test
    public void resizeToZeroShouldResultInEmptyBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        cb.resize(0);
        assertEquals(0, cb.length());
        assertEquals(0, cb.getMaxSize());
        assertNull(cb.get());
    }

    @Test
    public void resizeToSameSizeShouldBeNoOp() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");
        cb.resize(3); // no change
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("x", "y"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void resizeToNegativeShouldThrowException() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    @Test
    public void resizeWhenFirstWrapsAroundShouldHandleInternalPointerCorrectly() {
        // Build a buffer where 'first' is not 0 (due to previous removals)
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.get(); // removes 1, first points to index 1
        cb.add(4); // buffer now has [2,3,4]

        // Now resize to 2 (smaller) – should keep the two newest (3,4)
        cb.resize(2);
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains(3, 4));
        // Ensure internal indices are reset (first == 0, last == 2)
        // (cannot access directly, but behavior confirms it)
    }

    /* --------------------------------------------------------------------- */
    /*  Additional behavioural checks (integration of methods)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void mixedOperationsShouldMaintainConsistency() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("A");
        cb.add("B");
        assertEquals("A", cb.get()); // removes "A"
        cb.add("C");
        cb.add("D"); // overwrites "B"
        assertThat(cb.asList(), contains("C", "D"));
        cb.clear();
        assertEquals(0, cb.length());
        cb.add("E");
        cb.resize(2);
        assertThat(cb.asList(), contains("E"));
    }
}
