package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusBase_iterator_Test {

    /**
     * A concrete {@link StatusBase} implementation used for testing.
     */
    private InfoStatus parentStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh parent status for each test case.
        parentStatus = new InfoStatus("parent", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        parentStatus = null;
    }

    @Test
    void iteratorShouldBeEmptyWhenNoChildren() {
        // When: obtaining the iterator from a status that has never had children added.
        Iterator<Status> it = parentStatus.iterator();
        // Then: the iterator must be non‑null but contain no elements.
        assertNotNull(it, "Iterator must not be null");
        assertFalse(it.hasNext(), "Iterator should be empty when there are no children");
        assertFalse(parentStatus.hasChildren(), "hasChildren() must report false when no children are present");
    }

    @Test
    void iteratorShouldReturnAllAddedChildrenInInsertionOrder() {
        // Given: two distinct child statuses.
        ErrorStatus child1 = new ErrorStatus("error-1", this);
        WarnStatus child2 = new WarnStatus("warn-1", this);
        // When: adding them to the parent.
        parentStatus.add(child1);
        parentStatus.add(child2);
        // Then: the iterator must traverse them in insertion order.
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should contain at least one element after adding children");
        assertEquals(child1, it.next(), "First element should be the first child added");
        assertTrue(it.hasNext(), "Iterator should contain a second element");
        assertEquals(child2, it.next(), "Second element should be the second child added");
        assertFalse(it.hasNext(), "Iterator should be exhausted after all children are visited");
        assertTrue(parentStatus.hasChildren(), "hasChildren() must report true after children are added");
    }

    @Test
    void iteratorShouldRemainConsistentAfterMultipleCalls() {
        // Given: a single child status.
        ErrorStatus child = new ErrorStatus("error", this);
        parentStatus.add(child);
        // When: obtaining two iterators sequentially.
        Iterator<Status> firstIt = parentStatus.iterator();
        Iterator<Status> secondIt = parentStatus.iterator();
        // Then: both iterators must behave identically and independently.
        assertTrue(firstIt.hasNext(), "First iterator should have elements");
        assertEquals(child, firstIt.next(), "First iterator should return the added child");
        assertFalse(firstIt.hasNext(), "First iterator should be exhausted after one element");
        assertTrue(secondIt.hasNext(), "Second iterator should also have elements");
        assertEquals(child, secondIt.next(), "Second iterator should return the same added child");
        assertFalse(secondIt.hasNext(), "Second iterator should be exhausted after one element");
    }
}
