package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CyclicBufferTest {

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures extracted from CyclicBuffer                  */
    /* ---------------------------------------------------------------------- */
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

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorValid() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidZero() {
        new CyclicBuffer<String>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidNegative() {
        new CyclicBuffer<String>(-3);
    }

    @Test
    public void testAddAndGet() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
    }

    @Test
    public void testAddOverflowWrapAround() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("1");
        cb.add("2");
        cb.add("3");
        // buffer is now full: ["1","2","3"]
        cb.add("4"); // this should overwrite the oldest element ("1")

        assertEquals(3, cb.length());
        assertEquals("2", cb.get(0));
        assertEquals("3", cb.get(1));
        assertEquals("4", cb.get(2));
    }

    @Test
    public void testGetInvalidIndex() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");

        assertNull(cb.get(-1));
        assertNull(cb.get(2)); // index equal to length
        assertNull(cb.get(100));
    }

    @Test
    public void testGetAndRemove() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("first");
        cb.add("second");
        cb.add("third");

        assertEquals(3, cb.length());

        String removed = cb.get();
        assertEquals("first", removed);
        assertEquals(2, cb.length());

        removed = cb.get();
        assertEquals("second", removed);
        assertEquals(1, cb.length());

        removed = cb.get();
        assertEquals("third", removed);
        assertEquals(0, cb.length());

        // now empty
        assertNull(cb.get());
    }

    @Test
    public void testClear() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.clear();

        assertEquals(0, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertNull(cb.get(0));
    }

    @Test
    public void testAsList() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("one");
        cb.add("two");
        cb.add("three");

        List<String> list = cb.asList();
        assertEquals(3, list.size());
        assertEquals("one", list.get(0));
        assertEquals("two", list.get(1));
        assertEquals("three", list.get(2));
    }

    @Test
    public void testCopyConstructorIndependence() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("A");
        original.add("B");
        original.add("C");

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // Verify copy has same content
        assertEquals(3, copy.length());
        assertEquals("A", copy.get(0));
        assertEquals("B", copy.get(1));
        assertEquals("C", copy.get(2));

        // Mutate original and ensure copy does NOT change
        original.add("D"); // this overwrites "A" in original
        assertEquals(3, original.length());
        assertEquals("B", original.get(0)); // oldest now "B"

        // copy should still hold the original three elements
        assertEquals(3, copy.length());
        assertEquals("A", copy.get(0));
        assertEquals("B", copy.get(1));
        assertEquals("C", copy.get(2));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testResizeNegative() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    @Test
    public void testResizeLargerPreservesOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // add two more elements to fill the new capacity
        cb.add("d");
        cb.add("e");
        assertEquals(5, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));
    }

    @Test
    public void testResizeSmallerTruncatesOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("1");
        cb.add("2");
        cb.add("3");
        cb.add("4");
        cb.add("5");

        // Resize to smaller size (3). Expected to keep the three oldest elements.
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("1", cb.get(0));
        assertEquals("2", cb.get(1));
        assertEquals("3", cb.get(2));
    }

    @Test
    public void testResizeSameSizeNoSideEffect() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("alpha");
        cb.add("beta");
        cb.add("gamma");

        int beforeLength = cb.length();
        cb.resize(4); // same as current maxSize

        assertEquals(4, cb.getMaxSize());
        assertEquals(beforeLength, cb.length());
        assertEquals("alpha", cb.get(0));
        assertEquals("beta", cb.get(1));
        assertEquals("gamma", cb.get(2));
    }

    @Test
    public void testGetWhenEmptyReturnsNull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        assertNull(cb.get()); // remove from empty buffer
        assertNull(cb.get(0)); // indexed get from empty buffer
    }
}
