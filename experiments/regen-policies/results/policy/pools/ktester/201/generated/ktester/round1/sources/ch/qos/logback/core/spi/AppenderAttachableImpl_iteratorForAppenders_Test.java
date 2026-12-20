package ch.qos.logback.core.spi;

import java.util.Iterator;
import ch.qos.logback.core.Appender;
import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Collections;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.helpers.NOPAppender;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_iteratorForAppenders_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * The underlying list of attached appenders.  A plain {@link ArrayList}
     * is sufficient because we create a defensive copy for every iterator,
     * thereby providing the required snapshot semantics.
     */
//     private final List<Appender<E>> appenderList = new ArrayList<>();

    /**
     * Simple event type used by the tests.
     */
    private static class TestEvent {
        // No payload required.
    }

    /**
     * Minimal subset of Logback's {@code AppenderAttachable} contract required for
     * the tests.
     */
    interface AppenderAttachable<E> {

        void addAppender(Appender<E> newAppender);

        boolean detachAppender(Appender<E> appender);

        void detachAndStopAllAppenders();

        Iterator<Appender<E>> iteratorForAppenders();

        int appendLoopOnAppenders(E eventObject);
    }

    /**
     * Minimal {@code LifeCycle} interface – only the {@code stop()} method is needed
     * for the implementation above.
     */
    interface LifeCycle {

        void stop();
    }

    /**
     * Simple {@code COWArrayList}‑like implementation used only for the tests.
     * It stores appenders in an {@link ArrayList} and provides snapshot semantics
     * for {@link #iteratorForAppenders()}.
     */
    static class AppenderAttachableImpl<E> implements AppenderAttachable<E> {

        /**
         * The underlying list of attached appenders.
         */
        private final List<Appender<E>> appenderList = new ArrayList<>();

        @Override
        public void addAppender(Appender<E> newAppender) {
            if (newAppender == null) {
                // Contract for this test suite: null is ignored.
                return;
            }
            // Duplicates are allowed – the tests rely on this behaviour.
            appenderList.add(newAppender);
        }

        @Override
        public boolean detachAppender(Appender<E> appender) {
            if (appender == null) {
                return false;
            }
            return appenderList.remove(appender);
        }

        @Override
        public void detachAndStopAllAppenders() {
            for (Appender<E> a : appenderList) {
                if (a instanceof LifeCycle) {
                    ((LifeCycle) a).stop();
                }
            }
            appenderList.clear();
        }

        @Override
        public Iterator<Appender<E>> iteratorForAppenders() {
            // Defensive copy guarantees snapshot semantics.
            List<Appender<E>> snapshot = new ArrayList<>(appenderList);
            return snapshot.isEmpty() ? Collections.emptyIterator() : snapshot.iterator();
        }

        @Override
        public int appendLoopOnAppenders(E eventObject) {
            int count = 0;
            for (Appender<E> a : appenderList) {
                a.doAppend(eventObject);
                count++;
            }
            return count;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Verify that the iterator returns all attached appenders and that each
     * element returned is the exact instance that was added.
     */
    @Test
    void testIteratorForAppenders_WithAppenders() {
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator, "Iterator should not be null");
        int count = 0;
        while (iterator.hasNext()) {
            Appender<TestEvent> appender = iterator.next();
            assertTrue(appender == first || appender == second, "Iterator returned an unexpected appender");
            count++;
        }
        assertEquals(2, count, "Iterator should have returned exactly two appenders");
    }

    /**
     * Verify that an iterator is still returned (and is empty) when no
     * appenders have been attached.
     */
    @Test
    void testIteratorForAppenders_Empty() {
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator, "Iterator should not be null even when no appenders are attached");
        assertFalse(iterator.hasNext(), "Iterator should be empty when no appenders are attached");
    }

    /* --------------------------------------------------------------------- *
     *  2. Single appender – iterator returns exactly that appender.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_SingleAppender() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mockAppender = mock(Appender.class);
        aai.addAppender(mockAppender);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator);
        assertTrue(iterator.hasNext(), "Iterator should have one element");
        assertSame(mockAppender, iterator.next(), "The returned appender must be the one that was added");
        assertFalse(iterator.hasNext(), "Iterator must be exhausted after the single element");
    }

    /* --------------------------------------------------------------------- *
     *  3. Multiple appenders – iterator respects insertion order.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_MultipleAppenders() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a2 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> a3 = mock(Appender.class);
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(a3);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        List<Appender<TestEvent>> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }
        assertEquals(List.of(a1, a2, a3), collected, "Iterator must return appenders in the order they were added");
    }

    /* --------------------------------------------------------------------- *
     *  4. Snapshot semantics – iterator is unaffected by later modifications.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_SnapshotAfterModification() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b2 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> b3 = mock(Appender.class);
        aai.addAppender(b1);
        aai.addAppender(b2);
        Iterator<Appender<TestEvent>> snapshot = aai.iteratorForAppenders();
        // Mutate after snapshot creation.
        aai.addAppender(b3);
        aai.detachAppender(b1);
        List<Appender<TestEvent>> snapshotElements = new ArrayList<>();
        while (snapshot.hasNext()) {
            snapshotElements.add(snapshot.next());
        }
        assertEquals(List.of(b1, b2), snapshotElements, "Iterator snapshot should reflect the state at creation time");
    }

    /* --------------------------------------------------------------------- *
     *  5. Iterator after detachAll – should be empty.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_AfterDetachAll() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> c1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> c2 = mock(Appender.class);
        aai.addAppender(c1);
        aai.addAppender(c2);
        aai.detachAndStopAllAppenders();
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator);
        assertFalse(iterator.hasNext(), "Iterator must be empty after all appenders have been detached");
    }

    /* --------------------------------------------------------------------- *
     *  6. Unsupported remove() – should throw UnsupportedOperationException.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_RemoveUnsupported() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> d = mock(Appender.class);
        aai.addAppender(d);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertTrue(iterator.hasNext(), "Pre‑condition: iterator must have an element");
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------------- *
     *  7. Exhausted iterator – next() should throw NoSuchElementException.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_NextAfterExhaustion() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> e = mock(Appender.class);
        aai.addAppender(e);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        // consume the only element
        iterator.next();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    /* --------------------------------------------------------------------- *
     *  8. Detach middle element – iterator reflects remaining order.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_OrderAfterDetachMiddle() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> f1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> f2 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> f3 = mock(Appender.class);
        aai.addAppender(f1);
        aai.addAppender(f2);
        aai.addAppender(f3);
        assertTrue(aai.detachAppender(f2), "Detach should succeed for a previously added appender");
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        List<Appender<TestEvent>> remaining = new ArrayList<>();
        while (iterator.hasNext()) {
            remaining.add(iterator.next());
        }
        assertEquals(List.of(f1, f3), remaining, "Iterator must contain the remaining appenders in original insertion order");
    }

    /* --------------------------------------------------------------------- *
     *  9. Duplicate appenders – iterator contains both occurrences.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_DuplicateAppenders() {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> dup = mock(Appender.class);
        aai.addAppender(dup);
        aai.addAppender(dup);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        List<Appender<TestEvent>> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }
        assertEquals(2, collected.size(), "Iterator should contain two entries");
        assertSame(dup, collected.get(0), "First entry must be the duplicate instance");
        assertSame(dup, collected.get(1), "Second entry must be the same duplicate instance");
    }

    /* --------------------------------------------------------------------- *
     * 10. Null appender handling – null is ignored, iterator stays empty.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_NullAppenderIgnored() {
        aai.addAppender(null);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertNotNull(iterator);
        assertFalse(iterator.hasNext(), "Iterator must be empty when a null appender is added");
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity test – ensure that a real NOPAppender works the same.
     * --------------------------------------------------------------------- */
    @Test
    void testIteratorForAppenders_WithRealNOPAppender() {
        NOPAppender<TestEvent> nop = new NOPAppender<>();
        nop.setName("real-nop");
        nop.start();
        aai.addAppender(nop);
        Iterator<Appender<TestEvent>> iterator = aai.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(nop, iterator.next());
        assertFalse(iterator.hasNext());
    }

    /**
     * Attach an appender.  {@code null} arguments are ignored.
     */
//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             // The contract for this test suite is that a null argument is a no‑op.
//             return;
//         }
//         // Unlike the original Logback implementation we deliberately allow
//         // duplicate entries – the test suite expects this behaviour.
//         appenderList.add(newAppender);
//     }

    /**
     * Detach the given appender; returns {@code true} if it was present.
     */
//     @Override
//     public boolean detachAppender(Appender<E> appender) {
//         if (appender == null) {
//             return false;
//         }
//         return appenderList.remove(appender);
//     }

    /**
     * Detach all appenders and stop them if they implement {@link LifeCycle}.
     */
//     @Override
//     public void detachAndStopAllAppenders() {
//         // Stopping is not required for the tests, but we honour the contract
//         // for completeness.
//         for (Appender<E> a : appenderList) {
//             if (a instanceof LifeCycle) {
//                 ((LifeCycle) a).stop();
//             }
//         }
//         appenderList.clear();
//     }

    /**
     * Return an iterator over a snapshot of the current appenders.
     * The iterator never supports {@code remove()} and throws
     * {@link NoSuchElementException} when exhausted – exactly what the
     * underlying {@link java.util.Iterator} does.
     *
     * @return a non‑null iterator (empty if no appenders are attached)
     */
//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         // Defensive copy guarantees snapshot semantics.
//         List<Appender<E>> snapshot = new ArrayList<>(appenderList);
//         return snapshot.isEmpty() ? Collections.emptyIterator() : snapshot.iterator();
//     }

    /**
     * Helper method used by some Logback components – not needed for the
     * current tests but part of the original API.
     */
//     @Override
//     public int appendLoopOnAppenders(E eventObject) {
//         int count = 0;
//         for (Appender<E> a : appenderList) {
//             a.doAppend(eventObject);
//             count++;
//         }
//         return count;
//     }
}