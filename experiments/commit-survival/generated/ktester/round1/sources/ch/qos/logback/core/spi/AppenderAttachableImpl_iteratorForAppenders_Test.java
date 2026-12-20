package ch.qos.logback.core.spi;

import java.util.Iterator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import java.util.NoSuchElementException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_iteratorForAppenders_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple placeholder event class used by the mock appenders.
     */
    private static class TestEvent {
        // No fields required – the mock appender does not inspect the event.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        aai = null;
    }

    /**
     * Creates a Mockito mock of {@link Appender} with a given name.
     */
    private static Appender<TestEvent> mockAppender(String name) {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender = mock(Appender.class);
        // Lenient stubbing prevents UnnecessaryStubbingException for tests that
        // never invoke getName().
        lenient().when(appender.getName()).thenReturn(name);
        return appender;
    }

    /**
     * Verify that the iterator is empty when no appenders have been added.
     */
    @Test
    void iteratorIsEmptyWhenNoAppenderAdded() {
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertNotNull(iter, "Iterator should never be null");
        assertFalse(iter.hasNext(), "Iterator should report no elements");
        assertThrows(NoSuchElementException.class, iter::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Verify that the iterator traverses all appenders that have been added.
     * The test adds two distinct {@link NOPAppender}s, obtains the iterator,
     * and checks that both are returned exactly once and in any order.
     */
    @Test
    void testIteratorForAppenders() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        int count = 0;
        while (iter.hasNext()) {
            Appender<TestEvent> app = iter.next();
            assertTrue(app == first || app == second, "Iterator returned an unexpected appender");
            count++;
        }
        assertEquals(2, count, "Iterator should have returned exactly two appenders");
    }

    /**
     * Group: SingleAppender
     *
     * Add a single appender and verify that the iterator yields exactly that
     * appender and then reports no further elements.
     */
    @Test
    void iteratorWithSingleAppender() {
        Appender<TestEvent> app = mockAppender("A1");
        aai.addAppender(app);
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertTrue(iter.hasNext(), "Iterator should have one element");
        assertSame(app, iter.next(), "The returned appender must be the one added");
        assertFalse(iter.hasNext(), "Iterator should be exhausted after one element");
        assertThrows(NoSuchElementException.class, iter::next, "Further calls to next() must throw NoSuchElementException");
    }

    /**
     * Group: MultipleAppendersAndSnapshot
     *
     * Verify copy‑on‑write semantics: an iterator obtained after adding two
     * appenders must not see a third appender added later.
     */
    @Test
    void iteratorSnapshotIgnoresLaterAdditions() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        Appender<TestEvent> a3 = mockAppender("A3");
        aai.addAppender(a1);
        aai.addAppender(a2);
        Iterator<Appender<TestEvent>> snapshotIter = aai.iteratorForAppenders();
        aai.addAppender(a3);
        assertTrue(snapshotIter.hasNext());
        assertSame(a1, snapshotIter.next());
        assertTrue(snapshotIter.hasNext());
        assertSame(a2, snapshotIter.next());
        assertFalse(snapshotIter.hasNext(), "Iterator created before the third addition must not see it");
    }

    /**
     * Group: IteratorUnsupportedOperations
     *
     * The iterator returned by {@code iteratorForAppenders()} must not support
     * {@code remove()}.
     */
    @Test
    void iteratorRemoveIsUnsupported() {
        Appender<TestEvent> app = mockAppender("A1");
        aai.addAppender(app);
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertThrows(UnsupportedOperationException.class, iter::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }

    /**
     * Group: DetachAppenderBeforeIteration
     *
     * After detaching an appender by name, the iterator must reflect the
     * current set of attached appenders.
     */
    @Test
    void iteratorReflectsDetachByName() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        aai.addAppender(a1);
        aai.addAppender(a2);
        boolean detached = aai.detachAppender("A1");
        assertTrue(detached, "Appender A1 should have been detached");
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertTrue(iter.hasNext(), "Iterator should contain the remaining appender");
        assertSame(a2, iter.next(), "The remaining appender must be A2");
        assertFalse(iter.hasNext(), "No further elements after the detached one");
    }

    /**
     * Group: DetachAllAppendersSnapshot
     *
     * After calling {@code detachAndStopAllAppenders()}, the internal list is
     * cleared and any subsequently obtained iterator must be empty.
     */
    @Test
    void iteratorEmptyAfterDetachAndStopAllAppenders() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        Appender<TestEvent> a3 = mockAppender("A3");
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(a3);
        aai.detachAndStopAllAppenders();
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertFalse(iter.hasNext(), "Iterator must be empty after detachAndStopAllAppenders()");
        assertThrows(NoSuchElementException.class, iter::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Group: DuplicateAppenderInstances
     *
     * The implementation prevents duplicate entries. Adding the same appender
     * twice results in a single entry in the iterator.
     */
    @Test
    void duplicateAppenderIsNotAddedTwice() {
        Appender<TestEvent> dup = mockAppender("A1");
        aai.addAppender(dup);
        // second attempt – should be ignored
        aai.addAppender(dup);
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertTrue(iter.hasNext(), "Iterator should contain the appender");
        assertSame(dup, iter.next(), "Returned appender must be the one added");
        assertFalse(iter.hasNext(), "Duplicate should not create a second entry");
    }

    /**
     * Group: MultipleIteratorsIndependence
     *
     * Two iterators created at different times must be independent snapshots.
     */
    @Test
    void multipleIteratorsAreIndependentSnapshots() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        aai.addAppender(a1);
        // after A1
        Iterator<Appender<TestEvent>> iter1 = aai.iteratorForAppenders();
        aai.addAppender(a2);
        // after A2
        Iterator<Appender<TestEvent>> iter2 = aai.iteratorForAppenders();
        // iter1 sees only A1
        assertTrue(iter1.hasNext());
        assertSame(a1, iter1.next());
        assertFalse(iter1.hasNext());
        // iter2 sees both A1 and A2 (in insertion order)
        assertTrue(iter2.hasNext());
        assertSame(a1, iter2.next());
        assertTrue(iter2.hasNext());
        assertSame(a2, iter2.next());
        assertFalse(iter2.hasNext());
    }

    /**
     * Group: IteratorOrderPreservation
     *
     * Verify that the iterator returns appenders in the exact order they were
     * added.
     */
    @Test
    void iteratorPreservesInsertionOrder() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        Appender<TestEvent> a3 = mockAppender("A3");
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(a3);
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertTrue(iter.hasNext());
        assertSame(a1, iter.next());
        assertTrue(iter.hasNext());
        assertSame(a2, iter.next());
        assertTrue(iter.hasNext());
        assertSame(a3, iter.next());
        assertFalse(iter.hasNext());
    }

    /**
     * Group: IteratorUnaffectedByConcurrentModification
     *
     * Demonstrates that modifications performed after iterator creation do
     * not affect the iterator (snapshot behaviour).
     */
    @Test
    void iteratorUnaffectedByAddDuringIteration() {
        Appender<TestEvent> a1 = mockAppender("A1");
        Appender<TestEvent> a2 = mockAppender("A2");
        aai.addAppender(a1);
        // snapshot with only A1
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        // add after iterator creation
        aai.addAppender(a2);
        assertTrue(iter.hasNext());
        assertSame(a1, iter.next());
        assertFalse(iter.hasNext(), "Iterator should not see elements added after its creation");
    }
}
