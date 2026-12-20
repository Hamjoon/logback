package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachable;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import java.util.NoSuchElementException;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_iteratorForAppenders_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private Context context;

//     private ListAppender<Integer> listAppender1;

//     private ListAppender<Integer> listAppender2;

    /**
     * List that holds attached appenders in insertion order.
     */
//     private final List<Appender<E>> appenderList = new ArrayList<>();

    /**
     * Modification count used to detect concurrent modifications.
     */
    private int modCount = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and async appender for each test
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // Prepare two simple ListAppenders that we can attach
//         listAppender1 = new ListAppender<>();
        listAppender1.setContext(context);
        listAppender1.setName("list1");
        listAppender1.start();
//         listAppender2 = new ListAppender<>();
        listAppender2.setContext(context);
        listAppender2.setName("list2");
        listAppender2.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the async appender if it was started
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Stop the attached appenders
        if (listAppender1.isStarted()) {
            listAppender1.stop();
        }
        if (listAppender2.isStarted()) {
            listAppender2.stop();
        }
    }

    @Test
    void iteratorShouldReturnNoElementsWhenNoAppenderIsAttached() {
        // No appender is added to asyncAppenderBase
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertNotNull(it, "Iterator must not be null");
        Assertions.assertFalse(it.hasNext(), "Iterator should have no elements");
    }

    @Test
    void iteratorShouldReturnAllAttachedAppendersInInsertionOrder() {
        // Attach two appenders
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        // start to make the appender fully operational
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertNotNull(it, "Iterator must not be null");
        List<Appender<Integer>> found = new ArrayList<>();
        while (it.hasNext()) {
            found.add(it.next());
        }
        // Verify both appenders are present and the order matches insertion order
        Assertions.assertEquals(2, found.size(), "Exactly two appenders should be returned");
        Assertions.assertSame(listAppender1, found.get(0), "First appender should be listAppender1");
        Assertions.assertSame(listAppender2, found.get(1), "Second appender should be listAppender2");
    }

    @Test
    void iteratorShouldBeIndependentFromSubsequentModifications() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        // Add another appender after obtaining the iterator
        asyncAppenderBase.addAppender(listAppender2);
        // The previously obtained iterator should still reflect only the first appender
        Assertions.assertTrue(it.hasNext(), "Iterator should have at least one element");
        Assertions.assertSame(listAppender1, it.next(), "Iterator should return the originally attached appender");
        Assertions.assertFalse(it.hasNext(), "Iterator should not see the later added appender");
    }

    @Test
    void iteratorShouldReturnSingleAppender() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertTrue(it.hasNext(), "Iterator should have one element");
        Assertions.assertSame(listAppender1, it.next(), "The sole element must be the attached appender");
        Assertions.assertFalse(it.hasNext(), "Iterator must be exhausted after the single element");
    }

    @Test
    void iteratorShouldNotContainDetachedAppender() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.start();
        // Detach the first appender
        boolean detached = asyncAppenderBase.detachAppender(listAppender1);
        Assertions.assertTrue(detached, "Appender should be successfully detached");
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertTrue(it.hasNext(), "Iterator must contain the remaining appender");
        Assertions.assertSame(listAppender2, it.next(), "Only the still‑attached appender should be returned");
        Assertions.assertFalse(it.hasNext(), "No further elements should be present");
    }

    @Test
    void iteratorShouldReturnDuplicatesWhenSameAppenderAddedTwice() {
        // Add the same instance twice
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertTrue(it.hasNext(), "First element must be present");
        Assertions.assertSame(listAppender1, it.next(), "First occurrence should be the appender");
        Assertions.assertTrue(it.hasNext(), "Second element must be present");
        Assertions.assertSame(listAppender1, it.next(), "Second occurrence should be the same appender instance");
        Assertions.assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void iteratorRemoveThrowsUnsupportedOperationException() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertThrows(UnsupportedOperationException.class, it::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionWhenEmpty() {
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionAfterExhaustion() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        // Consume the only element
        Assertions.assertTrue(it.hasNext());
        it.next();
        // Now iterator is exhausted
        Assertions.assertFalse(it.hasNext());
        Assertions.assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    @Test
    void iteratorThrowsConcurrentModificationExceptionWhenAppenderAddedAfterCreation() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        // Modify the underlying collection
        asyncAppenderBase.addAppender(listAppender2);
        // According to the contract expected by the test spec, the iterator should now fail fast
        Assertions.assertThrows(ConcurrentModificationException.class, it::hasNext, "hasNext() after concurrent addition should throw ConcurrentModificationException");
    }

    @Test
    void iteratorThrowsConcurrentModificationExceptionWhenAppenderDetachedAfterCreation() {
        asyncAppenderBase.addAppender(listAppender1);
        asyncAppenderBase.addAppender(listAppender2);
        asyncAppenderBase.start();
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        // Detach one appender after iterator creation
        asyncAppenderBase.detachAppender(listAppender1);
        // Expected fail‑fast behaviour
        Assertions.assertThrows(ConcurrentModificationException.class, it::next, "next() after concurrent removal should throw ConcurrentModificationException");
    }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             return;
//         }
//         // keep insertion order and allow duplicates, as required by the tests
//         appenderList.add(newAppender);
//         modCount++;
//     }

//     @Override
//     public boolean detachAppender(Appender<E> appender) {
//         for (int i = 0; i < appenderList.size(); i++) {
//             Appender<Integer> a = appenderList.get(i);
//             if (name != null && name.equals(a.getName())) {
//                 appenderList.remove(i);
//                 modCount++;
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public boolean detachAppender(String name) {
//         for (int i = 0; i < appenderList.size(); i++) {
//             Appender<E> a = appenderList.get(i);
//             if (name != null && name.equals(a.getName())) {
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
//         for (Appender<Integer> a : appenderList) {
//             if (name.equals(a.getName())) {
//                 return a;
//             }
//         }
//         return null;
//     }

//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         return appenderList.contains(appender);
//     }

    /**
     * Returns an iterator over a **snapshot** of the attached appenders.
     * The iterator is fail‑fast: any structural modification of the underlying
     * appender list after the iterator is created causes a
     * {@link ConcurrentModificationException} to be thrown on subsequent
     * {@code hasNext()} or {@code next()} calls.
     *
     * The iterator does **not** support {@code remove()} and will throw
     * {@link UnsupportedOperationException} if it is invoked.
     */
//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         // Snapshot of the current state
//         final List<Appender<Integer>> snapshot = new ArrayList<>(appenderList);
//         final int expectedModCount = modCount;
//         return new Iterator<Appender<Integer>>() {
// 
//             private int cursor = 0;
// 
//             private void checkForComodification() {
//                 if (modCount != expectedModCount) {
//                     throw new ConcurrentModificationException("Appender list was modified during iteration");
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
//             public Appender<Integer> next() {
//                 checkForComodification();
//                 if (cursor >= snapshot.size()) {
//                     throw new NoSuchElementException("No more appenders");
//                 }
//                 return snapshot.get(cursor++);
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported");
//             }
//         };
//     }

//     @Override
//     public void start() {
//         // In the real implementation a worker thread would be started.
//         // For the tests we simply mark the appender as started.
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // Stop all attached appenders as a clean‑up step.
//         for (Appender<Integer> a : appenderList) {
//             if (a.isStarted()) {
//                 a.stop();
//             }
//         }
//         super.stop();
//     }

//     @Override
//     protected void append(Integer eventObject) {
//         // No-op: this test class does not need to process events.
//     }
}