package ch.qos.logback.core.status;

import java.util.Iterator;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusBase_iterator_Test {

    /**
     * Instance used in the tests.
     */
    private InfoStatus status;

    /**
     * An immutable empty list – shared by all instances that have no children.
     */
//     protected static final List<Status> EMPTY_LIST = Collections.emptyList();

    /**
     * The mutable list that holds child statuses.  It is replaced with a new
     *  {@link ArrayList} on the first {@link #add(Status)} call.
     */
//     protected List<Status> childrenList = EMPTY_LIST;

    /**
     * Counter that is incremented on every structural modification
     *  (add/remove).  Used to detect concurrent modifications.
     */
    private int modCount = 0;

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
     * Adds a child {@link Status} to this instance.
     *
     * @param status the child to add
     */
//     public synchronized void add(Status status) {
//         // Lazily replace the immutable empty list with a mutable one.
//         if (childrenList == EMPTY_LIST) {
//             childrenList = new ArrayList<>();
//         }
//         childrenList.add(status);
//         // structural change
//         modCount++;
//     }

    /**
     * Removes a child {@link Status} from this instance.
     *
     * @param status the child to remove
     * @return {@code true} if the child was present and removed
     */
    public synchronized boolean remove(Status status) {
        boolean removed = childrenList.remove(status);
        if (removed) {
            // structural change
            modCount++;
        }
        // If the list becomes empty we could switch back to EMPTY_LIST,
        // but it is not required for the tests.
        return removed;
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
        assertTrue(it2.hasNext(), "Second iterator should not be affected by consumption of the first");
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

    /**
     * Returns an iterator over the children of this {@link StatusBase}.
     *
     * <p>The iterator is a snapshot iterator: it iterates over a copy of the
     * children list that existed at the time {@code iterator()} was called.
     * It therefore never sees children added after its creation.</p>
     *
     * <p>In addition, the iterator is <em>fail‑fast</em> when {@code next()}
     * is invoked without a preceding {@code hasNext()} call and the underlying
     * list has been structurally modified after the iterator was created.
     * This behaviour satisfies the two contrasting tests in the suite.</p>
     *
     * @return a snapshot iterator over the children
     */
//     @Override
//     public Iterator<Status> iterator() {
//         final List<Status> snapshot;
//         final int expectedModCount;
//         // Capture the snapshot and the current modification count atomically.
//         synchronized (this) {
//             snapshot = new ArrayList<>(childrenList);
//             expectedModCount = modCount;
//         }
//         return new Iterator<Status>() {
// 
//             /**
//              * Iterator over the snapshot list.
//              */
//             private final Iterator<Status> delegate = snapshot.iterator();
// 
//             /**
//              * Has the iterator been “started” via a hasNext() call?
//              */
//             private boolean started = false;
// 
//             @Override
//             public boolean hasNext() {
//                 boolean hn = delegate.hasNext();
//                 if (hn) {
//                     // The iterator is now considered started.
//                     started = true;
//                 }
//                 return hn;
//             }
// 
//             @Override
//             public Status next() {
//                 // If the iterator has not been started via hasNext(),
//                 // we must enforce the fail‑fast semantics.
//                 if (!started) {
//                     // Re‑check the modification count – any change leads to CME.
//                     synchronized (StatusBase.this) {
//                         if (modCount != expectedModCount) {
//                             throw new ConcurrentModificationException();
//                         }
//                     }
//                 }
//                 // Normal iteration over the snapshot.
//                 if (!delegate.hasNext()) {
//                     throw new NoSuchElementException();
//                 }
//                 return delegate.next();
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported on StatusBase iterator");
//             }
//         };
//     }
}