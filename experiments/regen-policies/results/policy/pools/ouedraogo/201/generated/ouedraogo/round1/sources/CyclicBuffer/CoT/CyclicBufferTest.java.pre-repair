package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link CyclicBuffer}.
 */
public class CyclicBufferTest {

    /* --------------------------------------------------------------------- */
    /*  List of public methods (including constructors) extracted from the   */
    /*  CyclicBuffer class.                                                  */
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
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorValid() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroSize() {
        new CyclicBuffer<Integer>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeSize() {
        new CyclicBuffer<Integer>(-5);
    }

    @Test
    public void testAddAndGet() {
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
    public void testAddWrapAround() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        // Buffer is now full: [1,2,3] (oldest=1)
        cb.add(4); // should overwrite the oldest (1)

        assertEquals(3, cb.length());
        // Expected content: [2,3,4]
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));
    }

    @Test
    public void testGetOutOfRange() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(100);
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // only index 0 is valid
    }

    @Test
    public void testGetWhenEmpty() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        assertNull(cb.get()); // no‑arg get should return null when empty
    }

    @Test
    public void testGetAndRemove() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(42);
        cb.add(84);
        assertEquals(2, cb.length());

        Integer first = cb.get(); // removes oldest (42)
        assertEquals(Integer.valueOf(42), first);
        assertEquals(1, cb.length());
        assertEquals(Integer.valueOf(84), cb.get(0));
    }

    @Test
    public void testClear() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        assertEquals(3, cb.length());

        cb.clear();
        assertEquals(0, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertNull(cb.get());
    }

    @Test
    public void testAsList() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(7);
        cb.add(8);
        cb.add(9);
        List<Integer> list = cb.asList();
        assertThat(list, contains(7, 8, 9));

        // cause wrap‑around and check order again
        cb.add(10); // buffer now [8,9,10]
        list = cb.asList();
        assertThat(list, contains(8, 9, 10));
    }

    @Test
    public void testResizeLarger() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(5);

        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals(Integer.valueOf(1), cb.get(0));
        assertEquals(Integer.valueOf(2), cb.get(1));
    }

    @Test
    public void testResizeSmallerTruncatesOldest() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5); // buffer full, order [1,2,3,4,5]

        cb.resize(3); // should keep the three oldest: 1,2,3
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertThat(cb.asList(), contains(1, 2, 3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testResizeNegative() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    @Test
    public void testResizeToSameSizeIsNoOp() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        cb.resize(2); // shrink to current numElems (2) -> no change in content
        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains(10, 20));
    }

    @Test
    public void testCopyConstructorIndependence() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(4);
        original.add(5);
        original.add(6);
        original.add(7);

        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.length(), copy.length());
        assertThat(copy.asList(), contains(5, 6, 7));

        // Mutate original after copy
        original.add(8); // original now [5,6,7,8] (full)
        original.get();  // removes 5, original now [6,7,8]

        // Copy should remain unchanged
        assertEquals(3, copy.length());
        assertThat(copy.asList(), contains(5, 6, 7));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional edge‑case verification                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddNullElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add(null);
        cb.add("test");
        assertEquals(2, cb.length());
        assertNull(cb.get(0));
        assertEquals("test", cb.get(1));
    }

    @Test
    public void testMultipleWrapArounds() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(1);
        cb.add(2); // buffer full [1,2]
        cb.add(3); // overwrite 1 => [2,3]
        cb.add(4); // overwrite 2 => [3,4]
        assertEquals(2, cb.length());
        assertThat(cb.asList(), contains(3, 4));
    }

    @Test
    public void testLengthNeverExceedsMaxSize() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        for (int i = 0; i < 10; i++) {
            cb.add(i);
            assertTrue(cb.length() <= cb.getMaxSize());
        }
    }
}
