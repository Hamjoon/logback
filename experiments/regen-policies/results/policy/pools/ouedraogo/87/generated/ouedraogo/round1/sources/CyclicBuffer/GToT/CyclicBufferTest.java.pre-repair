package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBufferTest {

    /* ------------------------------------------------------------------ */
    /*  Constructor & clear()                                            */
    /* ------------------------------------------------------------------ */
    @Test
    public void testConstructorAndClear() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        assertEquals(3, buf.getMaxSize());
        assertEquals(0, buf.length());

        buf.add("a");
        buf.add("b");
        assertEquals(2, buf.length());

        buf.clear();
        assertEquals(0, buf.length());
        assertNull(buf.get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNonPositiveSize() {
        new CyclicBuffer<String>(0);
    }

    /* ------------------------------------------------------------------ */
    /*  add(E) / get(int) / get()                                        */
    /* ------------------------------------------------------------------ */
    @Test
    public void testAddAndGet() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(2);
        buf.add(10);
        buf.add(20);
        // buffer is full, next add overwrites the oldest (10)
        buf.add(30);

        assertEquals(2, buf.length());
        assertEquals(Integer.valueOf(20), buf.get(0));
        assertEquals(Integer.valueOf(30), buf.get(1));

        // get() removes the oldest element
        assertEquals(Integer.valueOf(20), buf.get());
        assertEquals(1, buf.length());
        assertEquals(Integer.valueOf(30), buf.get(0));
    }

    @Test
    public void testAddNullAndOverwrite() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(2);
        buf.add(null);
        buf.add("first");
        buf.add("second"); // overwrites the null entry
        assertEquals(2, buf.length());
        // after overwrite the oldest element is "first"
        assertEquals("first", buf.get(0));
        assertEquals("second", buf.get(1));
    }

    @Test
    public void testGetOutOfRange() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(3);
        buf.add(1);
        assertNull(buf.get(-1));
        assertNull(buf.get(1)); // only index 0 is valid
    }

    @Test
    public void testGetFromEmptyBuffer() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(5);
        assertNull(buf.get());
        assertEquals(0, buf.length());
    }

    /* ------------------------------------------------------------------ */
    /*  asList()                                                         */
    /* ------------------------------------------------------------------ */
    @Test
    public void testAsListIsIndependentCopy() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        buf.add("x");
        buf.add("y");
        List<String> snapshot = buf.asList();
        assertEquals(Arrays.asList("x", "y"), snapshot);

        // modify buffer after snapshot
        buf.add("z");
        assertEquals(3, buf.length());
        // snapshot must stay unchanged
        assertEquals(2, snapshot.size());
        assertEquals("x", snapshot.get(0));
    }

    /* ------------------------------------------------------------------ */
    /*  Copy‑constructor                                                  */
    /* ------------------------------------------------------------------ */
    @Test
    public void testCopyConstructorIndependence() {
        CyclicBuffer<String> original = new CyclicBuffer<>(4);
        original.add("one");
        original.add("two");
        original.add("three");

        CyclicBuffer<String> copy = new CyclicBuffer<>(original);
        assertEquals(original.length(), copy.length());
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.get(0), copy.get(0));

        // Mutate original – copy must stay unchanged
        original.add("four");
        assertNotEquals(original.get(0), copy.get(0));
    }

    /* ------------------------------------------------------------------ */
    /*  resize(int)                                                       */
    /* ------------------------------------------------------------------ */
    @Test
    public void testResizeToLargerKeepsElementsAndOrder() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(2);
        buf.add(1);
        buf.add(2);
        buf.resize(4);
        assertEquals(2, buf.length());
        assertEquals(4, buf.getMaxSize());
        assertEquals(Integer.valueOf(1), buf.get(0));
        assertEquals(Integer.valueOf(2), buf.get(1));

        // add more elements and verify the internal 'last' pointer logic
        buf.add(3);
        buf.add(4);
        assertEquals(4, buf.length());
        assertEquals(Integer.valueOf(1), buf.get(0));
        assertEquals(Integer.valueOf(4), buf.get(3));
    }

    @Test
    public void testResizeToSmallerTruncatesOldest() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(5);
        buf.add("a");
        buf.add("b");
        buf.add("c");
        buf.add("d");
        buf.resize(2); // keep only the two newest: "c","d"
        assertEquals(2, buf.length());
        assertEquals("c", buf.get(0));
        assertEquals("d", buf.get(1));
    }

    @Test
    public void testResizeToZero() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        buf.add("a");
        buf.add("b");
        buf.resize(0);
        assertEquals(0, buf.length());
        assertEquals(0, buf.getMaxSize());
        assertNull(buf.get(0));
    }

    @Test
    public void testResizeNegativeThrows() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        try {
            buf.resize(-2);
            fail("Expected IllegalArgumentException for negative resize");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ------------------------------------------------------------------ */
    /*  length() & getMaxSize()                                          */
    /* ------------------------------------------------------------------ */
    @Test
    public void testLengthAndMaxSizeReporting() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(2);
        assertEquals(0, buf.length());
        assertEquals(2, buf.getMaxSize());

        buf.add("x");
        assertEquals(1, buf.length());
        buf.add("y");
        assertEquals(2, buf.length());
        // overwrite oldest
        buf.add("z");
        assertEquals(2, buf.length());
    }
}
