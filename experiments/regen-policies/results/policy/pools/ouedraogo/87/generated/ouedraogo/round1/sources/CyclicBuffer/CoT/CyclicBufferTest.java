package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link CyclicBuffer}.
 *
 * The tests are organised as follows:
 *
 * <ul>
 *   <li>Verification of public constructors.</li>
 *   <li>Basic behaviour of each public method.</li>
 *   <li>Edge‑case and exception handling (negative sizes, out‑of‑bounds
 *       indices, overwriting when full, resizing, etc.).</li>
 *   <li>Interaction between methods (e.g. {@code clear()} after adds,
 *       copy‑constructor independence).</li>
 * </ul>
 *
 * All tests use {@code Integer} as the element type – any reference type would
 * work the same way.
 */
public class CyclicBufferTest {

    /* --------------------------------------------------------------------- */
    /*  PUBLIC METHODS (extracted from the source)                           */
    /* --------------------------------------------------------------------- */
    // public CyclicBuffer(int maxSize) throws IllegalArgumentException
    // public CyclicBuffer(CyclicBuffer<E> other)
    // public void clear()
    // public void add(E event)
    // public E get(int i)
    // public int getMaxSize()
    // public E get()
    // public List<E> asList()
    // public int length()
    // public void resize(int newSize)

    /* --------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorValid() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroSize() {
        new CyclicBuffer<Integer>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSize() {
        new CyclicBuffer<Integer>(-3);
    }

    @Test
    public void testCopyConstructorCreatesIndependentCopy() {
        CyclicBuffer<Integer> original = new CyclicBuffer<Integer>(3);
        original.add(1);
        original.add(2);
        original.add(3);

        CyclicBuffer<Integer> copy = new CyclicBuffer<Integer>(original);

        // Verify content is identical right after copy
        assertEquals(original.length(), copy.length());
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // Mutate original and ensure copy does not change
        original.add(4); // this overwrites the oldest (1) in original
        assertEquals(3, original.length());
        assertEquals(Integer.valueOf(2), original.get(0)); // oldest now is 2
        assertEquals(Integer.valueOf(2), copy.get(0));     // copy still has 1 as oldest
        assertEquals(Integer.valueOf(1), copy.get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  clear()                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClearResetsBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(4);
        cb.add(10);
        cb.add(20);
        assertEquals(2, cb.length());

        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get(0)); // out of range after clear
        assertEquals(4, cb.getMaxSize()); // capacity unchanged
    }

    /* --------------------------------------------------------------------- */
    /*  add(E) & get() (basic add / retrieve)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndGetSimple() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.add("a");
        cb.add("b");
        assertEquals(2, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
    }

    @Test
    public void testGetWhenEmptyReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        assertNull(cb.get());          // poll when empty
        assertNull(cb.get(0));         // indexed get out of range
    }

    @Test
    public void testAddOverwritesWhenFull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        // Buffer is now full: [1,2,3] (first points to 0)
        cb.add(4); // should overwrite the oldest (1)

        assertEquals(3, cb.length());
        // The order should now be 2,3,4
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));
    }

    @Test
    public void testGetRemovesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(5);
        cb.add("x");
        cb.add("y");
        cb.add("z");

        assertEquals("x", cb.get()); // removes "x"
        assertEquals(2, cb.length());
        assertEquals("y", cb.get(0));
        assertEquals("z", cb.get(1));
    }

    /* --------------------------------------------------------------------- */
    /*  get(int) edge cases                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetWithInvalidIndices() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(3);
        cb.add(100);
        cb.add(200);

        assertNull(cb.get(-1));               // negative index
        assertNull(cb.get(2));                // equal to length
        assertNull(cb.get(10));               // far beyond length
    }

    /* --------------------------------------------------------------------- */
    /*  asList() ordering                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAsListReturnsElementsInChronologicalOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(4);
        cb.add(5);
        cb.add(10);
        cb.add(15);
        List<Integer> list = cb.asList();
        assertThat(list, contains(5, 10, 15));

        // Overwrite one element and check order again
        cb.add(20); // buffer full now: 5,10,15,20
        cb.add(25); // overwrites 5 -> order should be 10,15,20,25
        list = cb.asList();
        assertThat(list, contains(10, 15, 20, 25));
    }

    /* --------------------------------------------------------------------- */
    /*  resize(int) edge cases                                                */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testResizeNegativeThrowsException() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(3);
        cb.resize(-5);
    }

    @Test
    public void testResizeToSameSizeDoesNothing() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(3); // same as current maxSize
        assertEquals(3, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(1), cb.get(0));
        assertEquals(Integer.valueOf(2), cb.get(1));
    }

    @Test
    public void testResizeSmallerTruncatesOldestElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5); // buffer full: 1..5

        cb.resize(3); // keep only the 3 most recent (3,4,5)
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains(3, 4, 5));
    }

    @Test
    public void testResizeLargerPreservesExistingElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<String>(2);
        cb.add("a");
        cb.add("b");
        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains("a", "b"));

        // Adding more after resize should work without overwriting
        cb.add("c");
        cb.add("d");
        cb.add("e");
        assertEquals(5, cb.length());
        assertThat(cb.asList(), contains("a", "b", "c", "d", "e"));
    }

    /* --------------------------------------------------------------------- */
    /*  length() and getMaxSize() simple checks                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLengthAndMaxSize() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<Integer>(4);
        assertEquals(0, cb.length());
        assertEquals(4, cb.getMaxSize());

        cb.add(10);
        assertEquals(1, cb.length());

        cb.add(20);
        cb.add(30);
        cb.add(40);
        assertEquals(4, cb.length());

        // Overwrite one more element
        cb.add(50);
        assertEquals(4, cb.length());
    }
}
