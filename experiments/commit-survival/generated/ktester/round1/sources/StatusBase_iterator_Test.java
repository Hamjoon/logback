package ch.qos.logback.core.status;

import java.util.Iterator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class StatusBase_iterator_Test {

    /**
     * Instance used in the tests.
     */
    private InfoStatus status;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh StatusBase concrete implementation before each test.
        // level = INFO (200), message = "root", origin = this test instance.
        status = new InfoStatus("root", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage between tests.
        status = null;
    }

    /**
     * Verify that {@code iterator()} returns an empty iterator when no children have
     * been added to the {@link StatusBase} instance.
     */
    @Test
    void iteratorReturnsEmptyWhenNoChildren() {
        // When
        Iterator<Status> it = status.iterator();
        // Then
        assertNotNull(it, "Iterator should never be null");
        assertFalse(it.hasNext(), "Iterator should be empty when no children are present");
    }

    /**
     * Verify that {@code iterator()} returns an iterator that traverses the
     * children added via {@link StatusBase#add(Status)} in the order they were added.
     */
    @Test
    void iteratorTraversesAddedChildren() {
        // Given
        ErrorStatus child1 = new ErrorStatus("error-1", this);
        ErrorStatus child2 = new ErrorStatus("error-2", this);
        status.add(child1);
        status.add(child2);
        // When
        Iterator<Status> it = status.iterator();
        // Then
        assertTrue(it.hasNext(), "Iterator should contain at least one element");
        assertSame(child1, it.next(), "First element should be the first child added");
        assertTrue(it.hasNext(), "Iterator should contain a second element");
        assertSame(child2, it.next(), "Second element should be the second child added");
        assertFalse(it.hasNext(), "Iterator should be exhausted after all children are visited");
    }

    /**
     * Ensure that successive calls to {@code iterator()} return independent iterator
     * instances (i.e., the state StatusBase_iterator_Testone iterator does not affect another).
     */
    @Test
    void iteratorReturnsIndependentIterators() {
        // Given
        ErrorStatus child = new ErrorStatus("error", this);
        status.add(child);
        // When
        Iterator<Status> it1 = status.iterator();
        Iterator<Status> it2 = status.iterator();
        // Consume the first iterator partially
        assertTrue(it1.hasNext());
        assertSame(child, it1.next());
        // The second iterator should still be at the beginning
        assertTrue(it2.hasNext(), "Second iterator should not be affected by consumption StatusBase_iterator_Testthe first");
        assertSame(child, it2.next(), "Second iterator should return the same first element");
    }

    /**
     * After confirming that an empty iterator reports {@code hasNext()} as {@code false},
     * invoking {@code next()} must throw {@link NoSuchElementException}.
     */
    @Test
    void emptyIteratorThrowsNoSuchElementException() {
        // When
        Iterator<Status> it = status.iterator();
        // Then
        assertFalse(it.hasNext(), "Iterator should be empty");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Verify that an iterator obtained before a structural modification does **not**
     * reflect the newly added child (snapshot behaviour). The iterator should simply
     * report no further elements after the original ones are exhausted.
     */
    @Test
    void iteratorSnapshotDoesNotReflectNewChild() {
        // Given: add a single child and obtain an iterator
        InfoStatus child1 = new InfoStatus("child1", this);
        status.add(child1);
        Iterator<Status> it = status.iterator();
        // When: add another child after the iterator has been created
        InfoStatus child2 = new InfoStatus("child2", this);
        status.add(child2);
        // Then: iterator should only see the first child
        assertTrue(it.hasNext(), "Iterator should still have the original element");
        assertSame(child1, it.next(), "Iterator should return the originally added child");
        assertFalse(it.hasNext(), "Iterator must not see the newly added child");
    }

    /**
     * Structural modifications after iterator creation must cause a
     * {@link ConcurrentModificationException} when the iterator is used.
     */
    @Test
    void iteratorConcurrentModificationThrowsCME() {
        // Given: one child and an iterator
        InfoStatus child1 = new InfoStatus("child1", this);
        status.add(child1);
        Iterator<Status> it = status.iterator();
        // When: modify the underlying list
        status.add(new InfoStatus("child2", this));
        // Then: any subsequent call to next() should throw CME
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after underlying list modification");
    }

    /**
     * After removing the only child, the iterator must be empty and calling {@code next()}
     * should throw {@link NoSuchElementException}.
     */
    @Test
    void iteratorAfterRemovalIsEmptyAndThrows() {
        // Given: add then remove a child
        InfoStatus child = new InfoStatus("child", this);
        status.add(child);
        assertTrue(status.remove(child), "Removal should succeed");
        // When: obtain a fresh iterator
        Iterator<Status> it = status.iterator();
        // Then: iterator is empty and next() throws
        assertFalse(it.hasNext(), "Iterator should be empty after removal");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator after removal must throw NoSuchElementException");
    }
}
