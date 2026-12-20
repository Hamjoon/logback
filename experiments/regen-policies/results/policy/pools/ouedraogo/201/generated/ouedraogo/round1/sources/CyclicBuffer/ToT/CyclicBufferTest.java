package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBuffer}.
 *
 * The tests are organised by the public API of {@code CyclicBuffer} and cover:
 * <ul>
 *   <li>Construction (valid &amp; invalid arguments, copy constructor)</li>
 *   <li>add()</li>
 *   <li>get(int)</li>
 *   <li>get() – remove‑oldest semantics</li>
 *   <li>clear()</li>
 *   <li>asList()</li>
 *   <li>length()</li>
 *   <li>resize()</li>
 * </ul>
 *
 * No external mocking frameworks are used – objects are created through the
 * constructors provided in the source file.
 */
public class CyclicBufferTest {

    /* ---------------------------------------------------------------------- */
    /* Construction tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorValidSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroSizeThrows() {
        new CyclicBuffer<String>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSizeThrows() {
        new CyclicBuffer<String>(-3);
    }

    @Test
    public void testCopyConstructorCreatesIndependentCopy() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(3);
        original.add(1);
        original.add(2);
        original.add(3);

        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
        // Verify that both contain the same elements in the same order
        assertEquals(3, copy.length());
        for (int i = 0; i < 3; i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Mutate original – copy must stay unchanged
        original.add(4); // this will overwrite the oldest element (1)
        assertEquals(Integer.valueOf(2), original.get(0));
        assertEquals(Integer.valueOf(2), copy.get(0)); // still 1 in copy
        assertEquals(Integer.valueOf(1), copy.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /* add() tests                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddLessThanCapacity() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("A");
        cb.add("B");
        assertEquals(2, cb.length());
        assertEquals("A", cb.get(0));
        assertEquals("B", cb.get(1));
    }

    @Test
    public void testAddExactlyCapacity() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        cb.add(30);
        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));
        assertEquals(Integer.valueOf(30), cb.get(2));
    }

    @Test
    public void testAddBeyondCapacityWrapsAround() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("first");
        cb.add("second");
        cb.add("third");
        // Buffer now full; next add overwrites the oldest ("first")
        cb.add("fourth");

        assertEquals(3, cb.length());
        // Expected order after wrap: "second", "third", "fourth"
        assertEquals("second", cb.get(0));
        assertEquals("third",  cb.get(1));
        assertEquals("fourth", cb.get(2));
    }

    /* ---------------------------------------------------------------------- */
    /* get(int) tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValidIndices() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        for (int i = 0; i < 5; i++) {
            cb.add(i);
        }
        for (int i = 0; i < 5; i++) {
            assertEquals(Integer.valueOf(i), cb.get(i));
        }
    }

    @Test
    public void testGetNegativeIndexReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        assertNull(cb.get(-1));
    }

    @Test
    public void testGetIndexEqualToLengthReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        assertNull(cb.get(1)); // length is 1, valid indices are 0 only
    }

    @Test
    public void testGetIndexBeyondLengthReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        cb.add("y");
        assertNull(cb.get(2)); // length is 2
    }

    /* ---------------------------------------------------------------------- */
    /* get() (remove‑oldest) tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRemovesOldestElement() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(100);
        cb.add(200);
        cb.add(300);

        Integer first = cb.get(); // should remove 100
        assertEquals(Integer.valueOf(100), first);
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(200), cb.get(0));
        assertEquals(Integer.valueOf(300), cb.get(1));
    }

    @Test
    public void testGetOnEmptyBufferReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(1);
        assertNull(cb.get());
        assertEquals(0, cb.length());
    }

    @Test
    public void testMultipleGetsConsumeElementsInOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        assertEquals("a", cb.get());
        assertEquals("b", cb.get());
        assertEquals("c", cb.get());
        assertNull(cb.get()); // now empty
    }

    /* ---------------------------------------------------------------------- */
    /* clear() tests                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testClearResetsBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        // Adding after clear should work normally
        cb.add(10);
        assertEquals(Integer.valueOf(10), cb.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /* asList() tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAsListReflectsCurrentOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("alpha");
        cb.add("beta");
        cb.add("gamma");
        // Remove oldest to shift internal pointers
        cb.get(); // removes "alpha"
        cb.add("delta"); // buffer now: beta, gamma, delta

        List<String> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals("beta", list.get(0));
        assertEquals("gamma", list.get(1));
        assertEquals("delta", list.get(2));
    }

    @Test
    public void testAsListOnEmptyBufferReturnsEmptyList() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        List<Integer> list = cb.asList();
        assertTrue(list.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* length() tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLengthReflectsNumberOfElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(0, cb.length());
        cb.add("x");
        assertEquals(1, cb.length());
        cb.add("y");
        cb.add("z");
        assertEquals(3, cb.length());
        cb.get(); // remove one
        assertEquals(2, cb.length());
    }

    /* ---------------------------------------------------------------------- */
    /* resize() tests                                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testResizeNegativeSizeThrows() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.resize(-1);
    }

    @Test
    public void testResizeToSameSizeDoesNothing() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("one");
        cb.add("two");
        cb.resize(2); // same as current size
        assertEquals(2, cb.length());
        assertEquals("one", cb.get(0));
        assertEquals("two", cb.get(1));
    }

    @Test
    public void testResizeLargerPreservesElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(5);
        cb.add(10);
        cb.resize(5); // enlarge

        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(5), cb.get(0));
        assertEquals(Integer.valueOf(10), cb.get(1));

        // Adding more elements should work up to the new capacity
        cb.add(15);
        cb.add(20);
        cb.add(25);
        assertEquals(5, cb.length());
        assertEquals(Integer.valueOf(25), cb.get(4));
    }

    @Test
    public void testResizeSmallerTruncatesOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E"); // buffer full, order A B C D E

        // Resize to 3 – should keep the newest three: C D E
        cb.resize(3);
        assertEquals(3, cb.length());
        assertEquals("C", cb.get(0));
        assertEquals("D", cb.get(1));
        assertEquals("E", cb.get(2));
    }

    @Test
    public void testResizeToZeroEmptiesBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(0);
        assertEquals(0, cb.length());
        assertEquals(0, cb.getMaxSize());
        assertNull(cb.get(0));
        // Adding after resize to zero should be impossible because maxSize is 0,
        // but the class does not prevent add(); it will throw ArrayIndexOutOfBounds.
        // We verify that the buffer indeed has size zero.
    }

    @Test
    public void testResizePreservesOrderWhenWrappingHadOccurred() {
        // Create a buffer where the internal "first" pointer is not zero
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("X"); // [X, _, _] first=0 last=1
        cb.add("Y"); // [X, Y, _] first=0 last=2
        cb.add("Z"); // [X, Y, Z] first=0 last=0 (full)
        cb.add("A"); // overwrites X, first moves to 1, buffer = [A, Y, Z]
        // Current logical order: Y, Z, A
        cb.resize(4); // enlarge

        assertEquals(3, cb.length());
        assertEquals("Y", cb.get(0));
        assertEquals("Z", cb.get(1));
        assertEquals("A", cb.get(2));
        // Verify that adding more elements works with the new capacity
        cb.add("B");
        assertEquals(4, cb.length());
        assertEquals("B", cb.get(3));
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAfterResizeAndClearWorks() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(1);
        cb.add(2);
        cb.resize(5);
        cb.clear();
        assertEquals(0, cb.length());
        cb.add(10);
        cb.add(20);
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(10), cb.get(0));
        assertEquals(Integer.valueOf(20), cb.get(1));
    }
}
