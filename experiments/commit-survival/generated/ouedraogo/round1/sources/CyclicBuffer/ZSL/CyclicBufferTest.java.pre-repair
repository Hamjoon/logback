package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

public class CyclicBufferTest {

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNonPositiveSize() {
        new CyclicBuffer<Integer>(0);
    }

    @Test
    public void basicAddAndGetWorks() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("first");
        cb.add("second");
        assertEquals(2, cb.length());
        assertEquals("first", cb.get(0));
        assertEquals("second", cb.get(1));
        assertNull(cb.get(2)); // out of range
    }

    @Test
    public void getReturnsNullWhenIndexOutOfBounds() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(10);
        assertNull(cb.get(-1));
        assertNull(cb.get(1)); // only index 0 valid
    }

    @Test
    public void bufferWrapAroundKeepsMostRecentElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        // buffer is full now: [1,2,3]
        cb.add(4); // should overwrite the oldest (1)
        assertEquals(3, cb.length());
        assertEquals(Integer.valueOf(2), cb.get(0));
        assertEquals(Integer.valueOf(3), cb.get(1));
        assertEquals(Integer.valueOf(4), cb.get(2));
    }

    @Test
    public void getRemovesOldestElement() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        assertEquals(3, cb.length());

        String oldest = cb.get(); // should remove "a"
        assertEquals("a", oldest);
        assertEquals(2, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
    }

    @Test
    public void asListReflectsCurrentOrder() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(10);
        cb.add(20);
        cb.add(30);
        List<Integer> list = cb.asList();
        assertThat(list, Matchers.contains(10, 20, 30));

        // after a wrap‑around
        cb.add(40);
        cb.add(50); // overwrites 10
        List<Integer> list2 = cb.asList();
        assertThat(list2, Matchers.contains(20, 30, 40, 50));
    }

    @Test
    public void clearResetsBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("x");
        cb.add("y");
        assertEquals(2, cb.length());
        cb.clear();
        assertEquals(0, cb.length());
        assertNull(cb.get(0));
        cb.add("z");
        assertEquals(1, cb.length());
        assertEquals("z", cb.get(0));
    }

    @Test
    public void copyConstructorCreatesIndependentCopy() {
        CyclicBuffer<Integer> original = new CyclicBuffer<>(3);
        original.add(1);
        original.add(2);
        original.add(3);

        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
        assertEquals(3, copy.length());
        assertThat(copy.asList(), Matchers.contains(1, 2, 3));

        // mutate original
        original.get(); // removes 1
        original.add(4); // now contains 2,3,4
        assertThat(original.asList(), Matchers.contains(2, 3, 4));

        // copy must stay unchanged
        assertEquals(3, copy.length());
        assertThat(copy.asList(), Matchers.contains(1, 2, 3));
    }

    @Test
    public void resizeLargerKeepsElementsAndAllowsMoreAdds() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("a");
        cb.add("b");
        cb.resize(4);
        assertEquals(2, cb.length());
        assertEquals(4, cb.getMaxSize());
        assertThat(cb.asList(), Matchers.contains("a", "b"));

        // now we can add two more without overwriting
        cb.add("c");
        cb.add("d");
        assertEquals(4, cb.length());
        assertThat(cb.asList(), Matchers.contains("a", "b", "c", "d"));
    }

    @Test
    public void resizeSmallerTruncatesOldestElements() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5);
        // shrink to 3 – should keep the three oldest (1,2,3)
        cb.resize(3);
        assertEquals(3, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertThat(cb.asList(), Matchers.contains(1, 2, 3));
    }

    @Test
    public void resizeToZeroEmptiesBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("x");
        cb.add("y");
        cb.resize(0);
        assertEquals(0, cb.length());
        assertEquals(0, cb.getMaxSize());
        assertTrue(cb.asList().isEmpty());

        // after resize to zero we can still call add (it will not store anything)
        cb.add("z");
        assertEquals(0, cb.length());
    }

    @Test
    public void resizeToSameSizeDoesNothing() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(10);
        cb.add(20);
        cb.resize(3); // no change
        assertEquals(2, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertThat(cb.asList(), Matchers.contains(10, 20));
    }

    @Test(expected = IllegalArgumentException.class)
    public void resizeRejectsNegativeSize() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(1);
        cb.resize(-5);
    }

    @Test
    public void getMaxSizeReflectsCurrentCapacity() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        assertEquals(4, cb.getMaxSize());
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
    }
}
