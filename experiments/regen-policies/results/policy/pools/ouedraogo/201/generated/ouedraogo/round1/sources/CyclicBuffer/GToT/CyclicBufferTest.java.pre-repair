package ch.qos.logback.core.helpers;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Public constructors                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_positiveSize_initializesEmptyBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get());               // get() on empty buffer returns null
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_zeroSize_throwsException() {
        new CyclicBuffer<String>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativeSize_throwsException() {
        new CyclicBuffer<String>(-3);
    }

    @Test
    public void copyConstructor_createsIndependentCopy() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(3);
        original.add(1);
        original.add(2);
        original.add(3);

        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);

        // verify same content initially
        assertEquals(3, copy.length());
        assertEquals(Integer.valueOf(1), copy.get(0));
        assertEquals(Integer.valueOf(2), copy.get(1));
        assertEquals(Integer.valueOf(3), copy.get(2));

        // mutate original
        original.add(4); // this overwrites the oldest (1)

        // copy must stay unchanged
        assertEquals(3, copy.length());
        assertEquals(Integer.valueOf(1), copy.get(0));
        assertEquals(Integer.valueOf(2), copy.get(1));
        assertEquals(Integer.valueOf(3), copy.get(2));
    }

    /* --------------------------------------------------------------------- */
    /*  2.  clear()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void clear_resetsBufferToInitialState() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        assertEquals(3, cb.length());

        cb.clear();

        assertEquals(0, cb.length());
        assertNull(cb.get());               // buffer is empty after clear
        assertEquals(4, cb.getMaxSize());    // maxSize unchanged
    }

    /* --------------------------------------------------------------------- */
    /*  3.  add(E) and overwrite behaviour                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void add_fillsBufferAndPreservesOrder() {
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
    public void add_overwritesOldestWhenFull() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second");
        // buffer now full: ["first","second"]
        cb.add("third"); // should overwrite "first"

        assertEquals(2, cb.length());
        assertEquals("second", cb.get(0)); // oldest now is "second"
        assertEquals("third",  cb.get(1));
    }

    /* --------------------------------------------------------------------- */
    /*  4.  get(int) – normal and out‑of‑range indices                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void get_validIndex_returnsCorrectElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("x");
        cb.add("y");
        cb.add("z");

        assertEquals("x", cb.get(0));
        assertEquals("y", cb.get(1));
        assertEquals("z", cb.get(2));
    }

    @Test
    public void get_negativeOrTooLargeIndex_returnsNull() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);

        assertNull(cb.get(-1));
        assertNull(cb.get(2));   // valid indices are 0 and 1
        assertNull(cb.get(100));
    }

    /* --------------------------------------------------------------------- */
    /*  5.  get() – retrieve & remove oldest element                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void get_removesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("old");
        cb.add("mid");
        cb.add("new");

        assertEquals(3, cb.length());

        String removed = cb.get(); // should remove "old"
        assertEquals("old", removed);
        assertEquals(2, cb.length());

        // remaining order should be ["mid","new"]
        assertEquals("mid", cb.get(0));
        assertEquals("new", cb.get(1));
    }

    @Test
    public void get_onEmptyBuffer_returnsNull() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        assertNull(cb.get());
    }

    /* --------------------------------------------------------------------- */
    /*  6.  asList() – snapshot of current buffer                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void asList_returnsElementsInOldestToNewestOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(5);
        cb.add(6);
        cb.add(7);
        cb.add(8); // buffer full now

        List<Integer> list = cb.asList();
        assertEquals(4, list.size());
        assertArrayEquals(new Integer[]{5,6,7,8}, list.toArray());

        // after overwriting oldest
        cb.add(9); // overwrites 5
        List<Integer> list2 = cb.asList();
        assertArrayEquals(new Integer[]{6,7,8,9}, list2.toArray());
    }

    /* --------------------------------------------------------------------- */
    /*  7.  length() and getMaxSize()                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void length_reflectsNumberOfStoredElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        assertEquals(0, cb.length());
        cb.add("a");
        assertEquals(1, cb.length());
        cb.add("b");
        cb.add("c");
        assertEquals(3, cb.length());
        cb.add("d"); // overwrites "a"
        assertEquals(3, cb.length());
    }

    @Test
    public void getMaxSize_returnsConfiguredMaximum() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(10);
        assertEquals(10, cb.getMaxSize());
        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
    }

    /* --------------------------------------------------------------------- */
    /*  8.  resize(int) – growing, shrinking, and error handling                */
    /* --------------------------------------------------------------------- */

    @Test
    public void resize_growPreservesExistingElementsInOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("a");
        cb.add("b");

        cb.resize(4); // grow

        assertEquals(2, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));

        // add more elements to new slots
        cb.add("c");
        cb.add("d");
        assertEquals(4, cb.length());
        assertArrayEquals(new String[]{"a","b","c","d"}, cb.asList().toArray());
    }

    @Test
    public void resize_shrinkTruncatesOldestElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5); // buffer full [1,2,3,4,5]

        cb.resize(3); // keep the three newest: 3,4,5

        assertEquals(3, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertArrayEquals(new Integer[]{3,4,5}, cb.asList().toArray());
    }

    @Test
    public void resize_toSameSize_isNoOp() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");

        cb.resize(3); // same as current maxSize
        assertEquals(2, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertArrayEquals(new String[]{"x","y"}, cb.asList().toArray());
    }

    @Test(expected = IllegalArgumentException.class)
    public void resize_negativeSize_throwsException() {
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    /* --------------------------------------------------------------------- */
    /*  9.  Integration scenario – mix of operations                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void mixedOperations_behaveConsistently() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("A");
        cb.add("B");
        assertEquals("A", cb.get()); // removes oldest -> "A"
        cb.add("C");
        cb.add("D"); // overwrites "B"

        // current buffer should contain ["C","D"]
        assertEquals(2, cb.length());
        assertEquals("C", cb.get(0));
        assertEquals("D", cb.get(1));

        // asList should reflect same order
        List<String> list = cb.asList();
        assertArrayEquals(new String[]{"C","D"}, list.toArray());

        // resize larger and add another element
        cb.resize(5);
        cb.add("E");
        assertEquals(3, cb.length());
        assertArrayEquals(new String[]{"C","D","E"}, cb.asList().toArray());
    }
}
