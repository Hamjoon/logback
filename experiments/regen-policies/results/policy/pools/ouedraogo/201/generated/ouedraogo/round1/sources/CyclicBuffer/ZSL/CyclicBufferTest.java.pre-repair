package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    /* --------------------------------------------------------------------- */
    /* Constructor tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorCreatesEmptyBufferWithGivenSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        assertNull(cb.get());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsZeroSize() {
        new CyclicBuffer<String>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativeSize() {
        new CyclicBuffer<String>(-3);
    }

    @Test
    public void copyConstructorCreatesIndependentClone() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("one");
        original.add("two");
        original.add("three");

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // Verify that both contain the same elements in the same order
        assertEquals(3, copy.length());
        assertEquals("one", copy.get(0));
        assertEquals("two", copy.get(1));
        assertEquals("three", copy.get(2));

        // Mutate original and ensure copy does not change
        original.add("four"); // this will overwrite "one"
        assertEquals("four", original.get(0)); // oldest after overwrite
        assertEquals("one", copy.get(0)); // still "one" in the copy
    }

    /* --------------------------------------------------------------------- */
    /* add() and get(int) tests                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void addAndGetWithinCapacity() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(10);
        cb.add(20);
        cb.add(30);

        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));
        assertEquals(Integer.valueOf(30), cb.get(2));
    }

    @Test
    public void getReturnsNullForInvalidIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("a");
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // only index 0 is valid
        cb.add("b");
        assertNull(cb.get(2));
    }

    @Test
    public void addOverwritesOldestWhenFull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("first");
        cb.add("second");
        cb.add("third"); // buffer now full

        // Adding fourth element should overwrite "first"
        cb.add("fourth");

        assertEquals(3, cb.length());
        // Expected order: second, third, fourth
        assertEquals("second", cb.get(0));
        assertEquals("third", cb.get(1));
        assertEquals("fourth", cb.get(2));
    }

    /* --------------------------------------------------------------------- */
    /* get() (removing oldest) tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getRemovesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        String removed = cb.get(); // should remove "a"
        assertEquals("a", removed);
        assertEquals(2, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
    }

    @Test
    public void getReturnsNullWhenBufferIsEmpty() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        assertNull(cb.get()); // empty buffer
        cb.add(5);
        cb.get(); // now empty again
        assertNull(cb.get());
    }

    /* --------------------------------------------------------------------- */
    /* clear() tests                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void clearResetsBufferToEmptyState() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("x");
        cb.add("y");
        cb.clear();

        assertEquals(0, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertNull(cb.get(0));
        assertNull(cb.get());

        // After clear we should be able to add new elements normally
        cb.add("z");
        assertEquals(1, cb.length());
        assertEquals("z", cb.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* asList() tests                                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void asListReflectsCurrentOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        List<Integer> list = cb.asList();

        assertThat(list, contains(1, 2, 3));
    }

    @Test
    public void asListAfterOverwriteShowsCorrectElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d"); // overwrites "a"

        List<String> list = cb.asList();
        assertThat(list, contains("b", "c", "d"));
    }

    /* --------------------------------------------------------------------- */
    /* resize() tests                                                        */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void resizeRejectsNegativeSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.resize(-1);
    }

    @Test
    public void resizeToLargerKeepsExistingElementsAndUpdatesMaxSize() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(100);
        cb.add(200);

        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(100), cb.get(0));
        assertEquals(Integer.valueOf(200), cb.get(1));

        // Adding more elements should now be possible up to new capacity
        cb.add(300);
        cb.add(400);
        cb.add(500);
        assertEquals(5, cb.length());
        assertThat(cb.asList(), contains(100, 200, 300, 400, 500));
    }

    @Test
    public void resizeToSmallerTruncatesOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("one");
        cb.add("two");
        cb.add("three");
        cb.add("four");
        cb.add("five"); // buffer full, order: one..five

        // Resize to 3 -> should keep the three oldest: one, two, three
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains("one", "two", "three"));
    }

    @Test
    public void resizeToSameSizeIsNoOp() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.resize(4); // should do nothing

        assertEquals(4, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("a", "b"));
    }

    @Test
    public void resizeToZeroEmptiesBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(0);

        assertEquals(0, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertTrue(cb.asList().isEmpty());

        // Adding after resize to zero would cause ArrayIndexOutOfBounds;
        // we simply verify that the buffer is indeed empty and unusable.
    }

    @Test
    public void resizePreservesCorrectLastIndexAfterExpansion() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second"); // buffer full, last wraps to 0
        cb.resize(4); // expand

        // After expansion, last should point to position after the last element (i.e., index 2)
        // Adding more elements should continue the logical order.
        cb.add("third");
        cb.add("fourth");

        assertEquals(4, cb.length());
        assertThat(cb.asList(), contains("first", "second", "third", "fourth"));
    }

    @Test
    public void clearAfterResizeWorksAsExpected() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");
        cb.resize(5);
        cb.clear();

        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
        cb.add("z");
        assertEquals(1, cb.length());
        assertEquals("z", cb.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* Additional behavioural checks                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getAndAddMaintainCircularIndicesCorrectly() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        cb.add(30); // full

        // Remove the oldest (10)
        Integer removed = cb.get();
        assertEquals(Integer.valueOf(10), removed);
        assertEquals(2, cb.length());

        // Add another element; should occupy the slot freed by removal
        cb.add(40);
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains(20, 30, 40));
    }
}
