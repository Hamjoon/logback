package ch.qos.logback.core.status;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class StatusBase_iterator_Test implements Status {

    private InfoStatus parentStatus;

    private ErrorStatus childStatus;

    /* package‑private for the test suite */
    List<Status> childrenList;

    /**
     * An immutable empty list used when there are no children.
     */
    static final List<Status> EMPTY_LIST = Collections.emptyList();

    private final String message;

    private final Object origin;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh parent StatusBase implementation before each test
        parentStatus = new InfoStatus("parent", this);
        childStatus = new ErrorStatus("child", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy
        parentStatus = null;
        childStatus = null;
    }

    /**
     * Adds a child {@link Status} to this instance.
     *
     * @param child the child status to add; may be {@code null}
     */
    public synchronized void add(Status child) {
        if (childrenList == null) {
            childrenList = new ArrayList<>();
        }
        childrenList.add(child);
    }

    /**
     * Removes a child {@link Status} from this instance.
     *
     * @param child the child status to remove; may be {@code null}
     * @return {@code true} if the list contained the specified element
     */
    public synchronized boolean remove(Status child) {
        if (childrenList == null) {
            return false;
        }
        return childrenList.remove(child);
    }

    @Test
    void iteratorReturnsEmptyWhenNoChildren() {
        // Given: a StatusBase instance with no children (childrenList == null)
        // When
        Iterator<Status> it = parentStatus.iterator();
        // Then
        assertNotNull(it, "Iterator should never be null");
        assertFalse(it.hasNext(), "Iterator should be empty when no children are present");
    }

    @Test
    void iteratorReturnsAddedChildrenInInsertionOrder() {
        // Given
        parentStatus.add(childStatus);
        // When
        Iterator<Status> it = parentStatus.iterator();
        // Then
        assertTrue(it.hasNext(), "Iterator should contain the added child");
        Status retrieved = it.next();
        assertSame(childStatus, retrieved, "Iterator should return the exact child that was added");
        assertFalse(it.hasNext(), "Iterator should have no more elements after the single child");
    }

    @Test
    void iteratorIsIndependentFromParentAfterCreation() {
        // Given
        parentStatus.add(childStatus);
        Iterator<Status> it = parentStatus.iterator();
        // When: remove the child from the parent after obtaining the iterator
        parentStatus.remove(childStatus);
        // Then: the iterator should still see the child because it was created before removal
        assertTrue(it.hasNext(), "Iterator should still have the child even after removal from parent");
        assertSame(childStatus, it.next(), "Iterator should still return the original child");
        assertFalse(it.hasNext(), "Iterator should be exhausted after returning the child");
    }

    /**
     * {@code childrenList} is non‑null but empty.
     * The iterator must still be empty.
     */
    @Test
    void iteratorEmptyChildrenList() {
        // Manually initialise an empty children list (non‑null)
        parentStatus.childrenList = new ArrayList<>();
        Iterator<Status> it = parentStatus.iterator();
        assertNotNull(it, "Iterator should never be null even when childrenList is empty");
        assertFalse(it.hasNext(), "Iterator should be empty when childrenList contains no elements");
    }

    /**
     * Add three distinct children and verify that the iterator yields them
     * in the exact order they were added.
     */
    @Test
    void iteratorMultipleChildrenPreservesInsertionOrder() {
        // Create three different child statuses
        InfoStatus childA = new InfoStatus("A", this);
        ErrorStatus childB = new ErrorStatus("B", this);
        WarnStatus childC = new WarnStatus("C", this);
        // Add them in order A → B → C
        parentStatus.add(childA);
        parentStatus.add(childB);
        parentStatus.add(childC);
        Iterator<Status> it = parentStatus.iterator();
        // Verify order
        assertTrue(it.hasNext(), "First element should be present");
        assertSame(childA, it.next(), "First element should be childA");
        assertTrue(it.hasNext(), "Second element should be present");
        assertSame(childB, it.next(), "Second element should be childB");
        assertTrue(it.hasNext(), "Third element should be present");
        assertSame(childC, it.next(), "Third element should be childC");
        assertFalse(it.hasNext(), "No more elements should remain");
    }

    /**
     * Two successive calls to {@code iterator()} must return distinct {@link Iterator}
     * instances. Modifying one iterator must not affect the other.
     */
    @Test
    void iteratorMultipleCallsIndependence() {
        // Add a single child to have a non‑empty iterator
        parentStatus.add(childStatus);
        Iterator<Status> iterator1 = parentStatus.iterator();
        Iterator<Status> iterator2 = parentStatus.iterator();
        // The two iterator objects must be different references
        assertNotSame(iterator1, iterator2, "Each call to iterator() should return a new Iterator instance");
        // Both iterators should independently see the same element
        assertTrue(iterator1.hasNext(), "Iterator1 should have the child");
        assertTrue(iterator2.hasNext(), "Iterator2 should have the child");
        // Consume the element from iterator1 only
        assertSame(childStatus, iterator1.next(), "Iterator1 should return the child");
        // iterator2 should still have the element because it is independent
        assertTrue(iterator2.hasNext(), "Iterator2 should still have the child after iterator1 consumed it");
        assertSame(childStatus, iterator2.next(), "Iterator2 should also return the child");
    }

    /**
     * Verify that a {@code null} child stored in {@code childrenList}
     * is exposed by the iterator (i.e., {@code next()} returns {@code null}).
     */
    @Test
    void iteratorContainsNullChild() {
        // Directly manipulate the internal list to insert a null entry
        parentStatus.childrenList = new ArrayList<>();
        parentStatus.childrenList.add(null);
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should report a next element when a null child is present");
        assertNull(it.next(), "Iterator should return null for the stored null child");
        assertFalse(it.hasNext(), "Iterator should be exhausted after the single null element");
    }

    /**
     * Returns an {@link Iterator} over the child statuses. The iterator is
     * independent from the parent – it iterates over a snapshot taken at the
     * time this method is invoked.  If there are no children the iterator is
     * empty but never {@code null}.
     *
     * @return an iterator over the children (may iterate over {@code null}
     *         elements if they were stored)
     */
    @Override
    public synchronized Iterator<Status> iterator() {
        // No children at all – return an empty iterator.
        if (childrenList == null) {
            return Collections.emptyIterator();
        }
        // Snapshot the current list to guarantee iterator independence.
        // The snapshot preserves any {@code null} entries.
        List<Status> snapshot = new ArrayList<>(childrenList);
        return snapshot.iterator();
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Object getOrigin() {
        return origin;
    }

    // iterator tests, so they are left with default (no‑op) implementations.
//     @Override
//     public Level getLevel() {
//         // Use the Level enum defined in the Status interface.
//         return Status.Level.INFO;
//     }

    @Override
    public long getTimestamp() {
        return System.currentTimeMillis();
    }

    @Override
    public Throwable getThrowable() {
        return null;
    }

    @Override
    public boolean hasChildren() {
        return childrenList != null && !childrenList.isEmpty();
    }

//     @Override
//     public Level getEffectiveLevel() {
//         // For this test implementation the effective level is the same as the level.
//         return getLevel();
//     }
}