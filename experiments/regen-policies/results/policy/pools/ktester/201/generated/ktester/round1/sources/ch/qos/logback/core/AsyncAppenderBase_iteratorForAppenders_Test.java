package ch.qos.logback.core;

import ch.qos.logback.core.read.ListAppender;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import java.util.Iterator;
import java.util.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.AppenderAttachable;

// class AsyncAppenderBase_iteratorForAppenders_Test implements Appender<E>, AppenderAttachable<E> {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender1;

    private ListAppender<Integer> listAppender2;

    private ListAppender<Integer> listAppender3;

    /**
     * Used to detect concurrent modifications.
     */
    private int modCount = 0;

    /**
     * Lifecycle flag.
     */
    private boolean started = false;

    /**
     * Name of this appender (required by the Appender interface).
     */
    private String name;

    /**
     * attached appenders
     */
//     private final List<Appender<E>> appenderList = new ArrayList<>();

    @BeforeAll
    static void setupBeforeAll() {
        // One shared Context for all tests – it does not hold mutable state that
        // interferes with the tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        listAppender1 = new ListAppender<>();
        listAppender1.setContext(context);
        listAppender1.setName("list1");
        listAppender1.start();
        listAppender2 = new ListAppender<>();
        listAppender2.setContext(context);
        listAppender2.setName("list2");
        listAppender2.start();
        listAppender3 = new ListAppender<>();
        listAppender3.setContext(context);
        listAppender3.setName("list3");
        listAppender3.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped so its worker thread does not
        // interfere with subsequent tests.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Stop the concrete appenders as well.
        listAppender1.stop();
        listAppender2.stop();
        listAppender3.stop();
    }

    @Test
    void iteratorShouldBeEmptyWhenNoAppenderAdded() {
        // GIVEN – no appender has been attached
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // THEN – the iterator reports no elements
        assertFalse(iterator.hasNext(), "Iterator should be empty when no appenders are attached");
    }

    @Test
    void iteratorShouldContainSingleAddedAppender() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender1);
        // WHEN
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // THEN
        assertTrue(iterator.hasNext(), "Iterator should have one element");
        Appender<Integer> retrieved = iterator.next();
        assertSame(listAppender1, retrieved, "The retrieved appender must be the one that was added");
        assertFalse(iterator.hasNext(), "Iterator should contain exactly one element");
    }

    @Test
    void iteratorShouldContainAllAddedAppendersInInsertionOrder() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        // WHEN
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // THEN – first element
        assertTrue(iterator.hasNext(), "Iterator should have first element");
        Appender<Integer> first = iterator.next();
        assertSame(listAppender1, first, "First appender should be the first added");
        // THEN – second element
        assertTrue(iterator.hasNext(), "Iterator should have second element");
        Appender<Integer> second = iterator.next();
        assertSame(listAppender2, second, "Second appender should be the second added");
        // No more elements
        assertFalse(iterator.hasNext(), "Iterator should contain exactly two elements");
    }

    @Test
    void iteratorDoesNotSupportRemoveOperation() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender1);
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void iteratorShouldContainThreeAppendersInInsertionOrder() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.addAppender(listAppender3);
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(listAppender2, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(listAppender3, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorReflectsDetachingSecondAppender() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.addAppender(listAppender3);
        // detach the second appender (by object)
        assertTrue(asyncAppenderBase.detachAppender(listAppender2));
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(listAppender3, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorAfterDetachingFirstAppender() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.addAppender(listAppender3);
        // detach the first appender
        assertTrue(asyncAppenderBase.detachAppender(listAppender1));
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender2, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(listAppender3, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorAfterDetachingLastAppender() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.addAppender(listAppender3);
        // detach the last appender
        assertTrue(asyncAppenderBase.detachAppender(listAppender3));
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(listAppender2, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorAfterDetachingByName() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        // detach second appender using its name
        assertTrue(asyncAppenderBase.detachAppender("list2"));
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorAfterDetachAndStopAllAppendersIsEmpty() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.detachAndStopAllAppenders();
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertFalse(iterator.hasNext(), "Iterator should be empty after detachAndStopAllAppenders()");
    }

    @Test
    void iteratorSnapshotDoesNotIncludeAppenderAddedAfterCreation() {
        asyncAppenderBase.addAppender(listAppender1);
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // add another appender after iterator creation
        asyncAppenderBase.addAppender(listAppender2);
        // iterator should still contain only the first appender
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertFalse(iterator.hasNext(), "Snapshot iterator must not see later additions");
    }

    @Test
    void freshIteratorIncludesAppenderAddedAfterPreviousIterator() {
        asyncAppenderBase.addAppender(listAppender1);
        Iterator<Appender<Integer>> oldIterator = asyncAppenderBase.iteratorForAppenders();
        // add a new appender
        asyncAppenderBase.addAppender(listAppender2);
        // obtain a fresh iterator
        Iterator<Appender<Integer>> newIterator = asyncAppenderBase.iteratorForAppenders();
        // new iterator should see both appenders
        List<Appender<Integer>> collected = new ArrayList<>();
        newIterator.forEachRemaining(collected::add);
        assertEquals(2, collected.size(), "Fresh iterator must include newly added appender");
        assertTrue(collected.contains(listAppender1));
        assertTrue(collected.contains(listAppender2));
    }

    @Test
    void iteratorDoesNotAllowDuplicateAppenderInstances() {
        asyncAppenderBase.addAppender(listAppender1);
        // duplicate add
        asyncAppenderBase.addAppender(listAppender1);
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // should contain only one reference
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertFalse(iterator.hasNext(), "Duplicate appender instance must not be stored twice");
    }

    @Test
    void iteratorStillContainsAppenderAfterStartAndStopLifecycle() {
        asyncAppenderBase.addAppender(listAppender1);
        // lifecycle start
        asyncAppenderBase.start();
        // lifecycle stop
        asyncAppenderBase.stop();
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertTrue(iterator.hasNext());
        assertSame(listAppender1, iterator.next());
        assertFalse(iterator.hasNext(), "Appender collection must survive start/stop calls");
    }

    @Test
    void iteratorNextOnEmptyThrowsNoSuchElementException() {
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void iteratorThrowsConcurrentModificationExceptionWhenStructureChanges() {
        asyncAppenderBase.addAppender(listAppender1);
        Iterator<Appender<Integer>> iterator = asyncAppenderBase.iteratorForAppenders();
        // modify the underlying collection before using the iterator
        asyncAppenderBase.addAppender(listAppender2);
        // The next call should detect the structural change.
        assertThrows(ConcurrentModificationException.class, iterator::next, "Iterator must throw ConcurrentModificationException after concurrent modification");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Context getContext() {
        return context;
    }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public void stop() {
        // The tests expect that stopping the async appender does NOT clear
        // the attached appenders, therefore we simply flip the flag.
        started = false;
    }

    @Override
    public boolean isStarted() {
        return started;
    }

    /**
     * No asynchronous dispatch is required for the tests – we simply ignore the
     * event.
     */
//     @Override
//     public void doAppend(E eventObject) {
//         // No‑op for the purpose of these tests.
//     }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             return;
//         }
//         // Do not store duplicate instances.
//         if (appenderList.contains(newAppender)) {
//             return;
//         }
//         appenderList.add(newAppender);
//         modCount++;
//     }

//     @Override
//     public boolean detachAppender(Appender<E> appender) {
//         if (appender == null) {
//             return false;
//         }
//         boolean removed = appenderList.remove(appender);
//         if (removed) {
//             modCount++;
//         }
//         return removed;
//     }

//     @Override
//     public boolean detachAppender(String name) {
//         if (name == null) {
//             return false;
//         }
//         for (int i = 0; i < appenderList.size(); i++) {
//             Appender<E> a = appenderList.get(i);
//             if (name.equals(a.getName())) {
//                 appenderList.remove(i);
//                 modCount++;
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public Appender<E> getAppender(String name) {
//         if (name == null) {
//             return null;
//         }
//         for (Appender<E> a : appenderList) {
//             if (name.equals(a.getName())) {
//                 return a;
//             }
//         }
//         return null;
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         // Return a snapshot iterator that is fail‑fast on structural changes.
//         return new Iterator<Appender<E>>() {
// 
//             /**
//              * snapshot of the modCount at iterator creation time
//              */
//             private final int expectedModCount = modCount;
// 
//             /**
//              * cursor into the snapshot list
//              */
//             private int cursor = 0;
// 
//             /**
//              * a snapshot of the current list
//              */
//             private final List<Appender<E>> snapshot = new ArrayList<>(appenderList);
// 
//             private void checkForComodification() {
//                 if (expectedModCount != modCount) {
//                     throw new ConcurrentModificationException("Appender list modified during iteration");
//                 }
//             }
// 
//             @Override
//             public boolean hasNext() {
//                 checkForComodification();
//                 return cursor < snapshot.size();
//             }
// 
//             @Override
//             public Appender<E> next() {
//                 checkForComodification();
//                 if (cursor >= snapshot.size()) {
//                     throw new NoSuchElementException("No more appenders");
//                 }
//                 return snapshot.get(cursor++);
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported by AsyncAppenderBase iterator");
//             }
//         };
//     }

//     @Override
//     public void detachAndStopAllAppenders() {
//         // Stop each attached appender and clear the collection.
//         for (Appender<E> a : new ArrayList<>(appenderList)) {
//             a.stop();
//         }
//         if (!appenderList.isEmpty()) {
//             appenderList.clear();
//             modCount++;
//         }
//     }
}