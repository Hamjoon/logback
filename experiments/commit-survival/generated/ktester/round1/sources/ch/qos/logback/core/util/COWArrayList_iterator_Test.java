import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class COWArrayList_iterator_Test {

    /**
     * Model array required by the COWArrayList constructor.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test – a fresh list for each test method.
     */
//     private COWArrayList<Integer> list;

    /* ------------------------------------------------- */
    class Point {

        final int x;

        final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + "," + y + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
//         list = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        list = null;
    }

    @Test
    @DisplayName("iterator() on an empty COWArrayList returns an empty iterator")
    void iteratorOnEmptyList() {
        Iterator<Integer> it = list.iterator();
        assertNotNull(it, "Iterator should not be null");
        assertFalse(it.hasNext(), "Iterator on an empty list must have no next element");
    }

    @Test
    @DisplayName("iterator() returns all elements in insertion order")
    void iteratorReturnsElementsInOrder() {
        list.add(10);
        list.add(20);
        list.add(30);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext(), "Iterator should have a first element");
        assertEquals(10, it.next());
        assertTrue(it.hasNext(), "Iterator should have a second element");
        assertEquals(20, it.next());
        assertTrue(it.hasNext(), "Iterator should have a third element");
        assertEquals(30, it.next());
        assertFalse(it.hasNext(), "Iterator should be exhausted after the last element");
    }

    @Test
    @DisplayName("iterator() reflects the state of the list at the moment of creation")
    void iteratorIsSnapshotOfCurrentState() {
        list.add(1);
        list.add(2);
        @SuppressWarnings("unchecked")
        Iterator<Integer> snapshot = (Iterator<Integer>) list.iterator();
        list.add(3);
        list.remove(Integer.valueOf(1));
        assertTrue(snapshot.hasNext());
        assertEquals(1, snapshot.next());
        assertTrue(snapshot.hasNext());
        assertEquals(2, snapshot.next());
        assertFalse(snapshot.hasNext(), "Snapshot iterator should not see elements added after its creation");
    }

    @Test
    @DisplayName("multiple calls to iterator() return independent iterators")
    void multipleIteratorsAreIndependent() {
        list.add(42);
        Iterator<Integer> it1 = list.iterator();
        Iterator<Integer> it2 = list.iterator();
        assertTrue(it1.hasNext());
        assertEquals(42, it1.next());
        assertTrue(it2.hasNext(), "Second iterator must be independent of the first");
        assertEquals(42, it2.next(), "Second iterator should return the same element");
    }

    @Test
    @DisplayName("iterator() on an empty list throws NoSuchElementException when next() is called")
    void iteratorEmptyNextThrows() {
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "Iterator should report no elements");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    @DisplayName("iterator.remove() is unsupported")
    void iteratorRemoveUnsupported() {
        list.add(1);
        Iterator<Integer> it = list.iterator();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

//     @Test
//     @DisplayName("iterator() reflects a snapshot taken at creation – later additions are not visible")
//     void iteratorSnapshotAfterAddition() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         stringList.add("x");
//         stringList.add("y");
//         Iterator<String> it = stringList.iterator();
//         // modification after iterator creation
//         stringList.add("z");
//         List<String> collected = new ArrayList<>();
//         it.forEachRemaining(collected::add);
//         assertEquals(Arrays.asList("x", "y"), collected, "Iterator should not see elements added after its creation");
//     }

    @Test
    @DisplayName("iterator does not throw ConcurrentModificationException after concurrent modifications")
    void iteratorNoConcurrentModificationException() {
        list.add(100);
        Iterator<Integer> it = list.iterator();
        list.add(200);
        list.remove(Integer.valueOf(100));
        assertDoesNotThrow(() -> {
            while (it.hasNext()) {
                it.next();
            }
        }, "Iterator must be immune to ConcurrentModificationException");
    }

    @Test
    @DisplayName("iterator returns a single null element correctly")
    void iteratorWithNullElement() {
        list.add(null);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext(), "Iterator should report a next element (null)");
        assertNull(it.next(), "The element returned by next() should be null");
        assertFalse(it.hasNext(), "Iterator should be exhausted after the null element");
    }

//     @Test
//     @DisplayName("iterator snapshot after removal reflects current state")
//     void iteratorSnapshotAfterRemoval() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         stringList.add("a");
//         stringList.add("b");
//         stringList.add("c");
//         stringList.remove("b");
//         Iterator<String> it = stringList.iterator();
//         List<String> result = new ArrayList<>();
//         it.forEachRemaining(result::add);
//         assertEquals(Arrays.asList("a", "c"), result, "Iterator should reflect the list state after removal");
//     }

//     @Test
//     @DisplayName("iterator snapshot survives clear() after its creation")
//     void iteratorSnapshotAfterClear() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         stringList.add("p");
//         stringList.add("q");
//         Iterator<String> it = stringList.iterator();
//         stringList.clear();
//         List<String> result = new ArrayList<>();
//         it.forEachRemaining(result::add);
//         assertEquals(Arrays.asList("p", "q"), result, "Iterator should not be affected by clear() after its creation");
//     }

    @Test
    @DisplayName("iterator next() after exhaustion throws NoSuchElementException")
    void iteratorNextAfterExhaustion() {
        list.add(42);
        Iterator<Integer> it = list.iterator();
        assertEquals(42, it.next());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    @Test
    @DisplayName("hasNext() remains false after attempting to call next() on an empty iterator")
    void hasNextConsistencyAfterExhaustion() {
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "hasNext() must be false for an empty iterator");
        assertThrows(NoSuchElementException.class, it::next);
        assertFalse(it.hasNext(), "hasNext() must stay false after a failed next() call");
    }

    @Test
    @DisplayName("multiple independent iterators operate on their own snapshots")
    void multipleIndependentIterators() {
        list.add(1);
        list.add(2);
        list.add(3);
        Iterator<Integer> itA = list.iterator();
        Iterator<Integer> itB = list.iterator();
        assertEquals(1, itA.next());
        assertEquals(2, itA.next());
        List<Integer> remainingB = new ArrayList<>();
        itB.forEachRemaining(remainingB::add);
        assertEquals(Arrays.asList(1, 2, 3), remainingB, "Iterator B must see the full list regardless of iterator A's progress");
    }

//     @Test
//     @DisplayName("forEachRemaining collects the remaining elements correctly")
//     void iteratorForEachRemainingBehavior() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         stringList.add("m");
//         stringList.add("n");
//         stringList.add("o");
//         Iterator<String> it = stringList.iterator();
//         assertEquals("m", it.next());
//         List<String> collected = new ArrayList<>();
//         it.forEachRemaining(collected::add);
//         assertEquals(Arrays.asList("n", "o"), collected, "forEachRemaining must collect the remaining elements after the first next()");
//     }

//     @Test
//     @DisplayName("iterator.remove() remains unsupported after underlying list modifications")
//     void iteratorRemoveAfterModificationsUnsupported() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         stringList.add("x");
//         stringList.add("y");
//         Iterator<String> it = stringList.iterator();
//         stringList.add("z");
//         assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must stay unsupported even after list modifications");
//     }

//     @Test
//     @DisplayName("iterator works with a custom POJO type")
//     void iteratorWithCustomObjectType() {
//         COWArrayList<Point> pointList = new COWArrayList<>(new Point[0]);
//         Point p1 = new Point(1, 2);
//         Point p2 = new Point(3, 4);
//         Point p3 = new Point(5, 6);
//         pointList.add(p1);
//         pointList.add(p2);
//         pointList.add(p3);
//         Iterator<Point> it = pointList.iterator();
//         assertEquals(p1, it.next(), "First point should be p1");
//         assertEquals(p2, it.next(), "Second point should be p2");
//         assertEquals(p3, it.next(), "Third point should be p3");
//         assertFalse(it.hasNext(), "Iterator should be exhausted after all points");
//     }
}