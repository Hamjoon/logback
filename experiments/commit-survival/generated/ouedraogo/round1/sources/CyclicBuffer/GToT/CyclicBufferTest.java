package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBuffer}.
 *
 * Covered aspects:
 * <ul>
 *   <li>Public constructors</li>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge cases: buffer wrap‑around, out‑of‑range access, zero/negative sizes, resize shrinking/enlarging</li>
 *   <li>Exception handling</li>
 *   <li>State preservation in copy‑constructor</li>
 * </ul>
 */
public class CyclicBufferTest {

    /*** 1. Public constructors ***/

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNonPositiveSize() {
        new CyclicBuffer<String>(0);
    }

    @Test
    public void constructorCreatesEmptyBufferWithGivenSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(0, cb.length());
    }

    @Test
    public void copyConstructorDuplicatesState() {
        CyclicBuffer<String> original = new CyclicBuffer<>(3);
        original.add("A");
        original.add("B");
        original.add("C"); // buffer is now full
        CyclicBuffer<String> copy = new CyclicBuffer<>(original);

        // verify structural fields via public API
        assertEquals(original.getMaxSize(), copy.getMaxSize());
        assertEquals(original.length(), copy.length());

        // verify element order
        for (int i = 0; i < original.length(); i++) {
            assertEquals(original.get(i), copy.get(i));
        }

        // mutating one should not affect the other
        original.add("D");
        assertEquals(3, copy.length()); // unchanged
        assertEquals("A", copy.get(0));
    }

    /*** 2. clear() ***/

    @Test
    public void clearResetsBufferToEmptyState() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(1);
        cb.add(2);
        cb.clear();

        assertEquals(0, cb.length());
        assertNull(cb.get()); // get() should return null on empty buffer
        // internal array should be cleared – indirect verification via get(i)
        assertNull(cb.get(0));
    }

    /*** 3. add(E) & get(int) ***/

    @Test
    public void addAndGetMaintainInsertionOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("first");
        cb.add("second");
        cb.add("third");

        assertEquals("first", cb.get(0));
        assertEquals("second", cb.get(1));
        assertEquals("third", cb.get(2));
    }

    @Test
    public void addBeyondCapacityOverwritesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("A");
        cb.add("B");
        cb.add("C"); // buffer full: [A,B,C]
        cb.add("D"); // should overwrite A

        assertEquals(3, cb.length());
        assertEquals("B", cb.get(0));
        assertEquals("C", cb.get(1));
        assertEquals("D", cb.get(2));
    }

    @Test
    public void getReturnsNullForInvalidIndices() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("only");
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // out of current range
        assertNull(cb.get(100));
    }

    /*** 4. get() – retrieve & remove oldest ***/

    @Test
    public void getRemovesAndReturnsOldestElement() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(10);
        cb.add(20);
        assertEquals(Integer.valueOf(10), cb.get()); // removes 10
        assertEquals(1, cb.length());
        assertEquals(Integer.valueOf(20), cb.get()); // removes 20
        assertEquals(0, cb.length());
        assertNull(cb.get()); // now empty
    }

    /*** 5. asList() ***/

    @Test
    public void asListReflectsCurrentBufferOrder() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("x");
        cb.add("y");
        cb.add("z");
        List<String> list = cb.asList();

        assertEquals(3, list.size());
        assertEquals("x", list.get(0));
        assertEquals("y", list.get(1));
        assertEquals("z", list.get(2));
    }

    /*** 6. resize(int) – enlarge ***/

    @Test
    public void resizeLargerKeepsExistingElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("one");
        cb.add("two");
        cb.resize(5); // enlarge

        assertEquals(5, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("one", cb.get(0));
        assertEquals("two", cb.get(1));

        // after enlargement we can add more without overwriting
        cb.add("three");
        cb.add("four");
        assertEquals(4, cb.length());
        assertEquals("three", cb.get(2));
        assertEquals("four", cb.get(3));
    }

    /*** 7. resize(int) – shrink ***/

    @Test
    public void resizeSmallerTruncatesOldestElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d");
        cb.add("e"); // buffer full

        // shrink to size 3 -> should keep the three newest: c,d,e
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("c", cb.get(0));
        assertEquals("d", cb.get(1));
        assertEquals("e", cb.get(2));
    }

    /*** 8. resize(int) – zero size ***/

    @Test
    public void resizeToZeroEmptiesBuffer() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.resize(0);

        assertEquals(0, cb.getMaxSize());
        assertEquals(0, cb.length());
        assertNull(cb.get());
        assertNull(cb.get(0));
    }

    /*** 9. resize(int) – illegal arguments ***/

    @Test(expected = IllegalArgumentException.class)
    public void resizeRejectsNegativeSize() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.resize(-1);
    }

    /*** 10. length() and getMaxSize() basics ***/

    @Test
    public void lengthReflectsNumberOfStoredElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        assertEquals(0, cb.length());
        cb.add("a");
        assertEquals(1, cb.length());
        cb.add("b");
        cb.add("c");
        assertEquals(3, cb.length());
        cb.add("d");
        assertEquals(4, cb.length());
        cb.add("e"); // overwrites oldest
        assertEquals(4, cb.length());
    }

    /*** 11. Internal wrap‑around verification via get() after many adds ***/

    @Test
    public void bufferWrapAroundWorksCorrectly() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3); // full: [1,2,3]
        cb.add(4); // overwrites 1 -> [4,2,3] (logical order 2,3,4)
        cb.add(5); // overwrites 2 -> [4,5,3] (order 3,4,5)

        assertEquals(Integer.valueOf(3), cb.get(0));
        assertEquals(Integer.valueOf(4), cb.get(1));
        assertEquals(Integer.valueOf(5), cb.get(2));
    }

    /*** 12. Verify that after clear the buffer can be reused ***/

    @Test
    public void afterClearBufferAcceptsNewElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("old1");
        cb.add("old2");
        cb.clear();

        cb.add("new1");
        assertEquals(1, cb.length());
        assertEquals("new1", cb.get(0));
    }
}
