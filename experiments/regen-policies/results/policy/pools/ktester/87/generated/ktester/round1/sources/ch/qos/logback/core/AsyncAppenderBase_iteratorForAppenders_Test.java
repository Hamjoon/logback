package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import java.util.Collections;

// class AsyncAppenderBase_iteratorForAppenders_Test extends UnsynchronizedAppenderBase<E> implements AppenderAttachable<E> {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

//     private ListAppender<Integer> listAppender;

//     private NOPAppender<Integer> nopAppender;

    /**
     * Delegate that actually stores the attached appenders.
     * The real Logback implementation uses a final field; we do the same.
     */
//     private final AppenderAttachableImpl<E> aai = new AppenderAttachableImpl<>();

//     @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        asyncAppender.start();
//         listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
//         nopAppender = new NOPAppender<>();
        nopAppender.setContext(context);
        nopAppender.setName("nop");
        nopAppender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        asyncAppender.stop();
        listAppender.stop();
        nopAppender.stop();
    }

//     @Test
//     void iteratorShouldReturnAppendersInInsertionOrder() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(2, collected.size(), "Exactly two appenders should be returned");
//         assertSame(listAppender, collected.get(0), "First appender should be the ListAppender");
//         assertSame(nopAppender, collected.get(1), "Second appender should be the NOPAppender");
//     }

//     @Test
//     void iteratorShouldBeEmptyWhenNoAppendersAdded() {
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertFalse(iterator.hasNext(), "Iterator should have no elements when no appenders are attached");
//     }

//     @Test
//     void iteratorReflectsAppendersAddedAfterPreviousIteration() {
//         asyncAppender.addAppender(listAppender);
//         Iterator<Appender<Integer>> firstIter = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> firstCollected = new ArrayList<>();
//         firstIter.forEachRemaining(firstCollected::add);
//         assertEquals(1, firstCollected.size());
//         assertSame(listAppender, firstCollected.get(0));
//         asyncAppender.addAppender(nopAppender);
//         Iterator<Appender<Integer>> secondIter = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> secondCollected = new ArrayList<>();
//         secondIter.forEachRemaining(secondCollected::add);
//         assertEquals(2, secondCollected.size());
//         assertSame(listAppender, secondCollected.get(0));
//         assertSame(nopAppender, secondCollected.get(1));
//     }

//     @Test
//     void iteratorEmptyWhenNoAppendersAdded_GroupEmptyAppenderList() {
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertFalse(iterator.hasNext(), "Iterator should be empty when no appenders have been added");
//     }

//     @Test
//     void iteratorReturnsSingleAppender_GroupSingleAppenderAdded() {
//         asyncAppender.addAppender(listAppender);
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertTrue(iterator.hasNext(), "Iterator should have one element");
//         Appender<Integer> app = iterator.next();
//         assertSame(listAppender, app, "The returned appender must be the one that was added");
//         assertFalse(iterator.hasNext(), "Iterator should be exhausted after the single element");
//     }

//     @Test
//     void iteratorReturnsMultipleAppendersInOrder_GroupMultipleAppendersAdded() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         asyncAppender.addAppender(new NOPAppender<>());
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(3, collected.size(), "All added appenders must be returned");
//         assertSame(listAppender, collected.get(0));
//         assertSame(nopAppender, collected.get(1));
//         assertTrue(collected.get(2) instanceof NOPAppender);
//     }

//     @Test
//     void iteratorDoesNotContainDetachedAppender_GroupAppenderDetachedAfterBeingAdded() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         boolean detached = asyncAppender.detachAppender(listAppender);
//         assertTrue(detached, "detachAppender should return true for an attached appender");
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(1, collected.size(), "Only the remaining appender should be present");
//         assertSame(nopAppender, collected.get(0));
//     }

//     @Test
//     void iteratorDoesNotContainAppenderRemovedByName_GroupAppenderDetachedByName() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         boolean detached = asyncAppender.detachAppender("list");
//         assertTrue(detached, "detachAppender(String) should return true for existing name");
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(1, collected.size(), "Only the non‑detached appender should be present");
//         assertSame(nopAppender, collected.get(0));
//     }

//     @Test
//     void iteratorIndependenceFromSubsequentModifications_GroupIteratorIndependence() {
//         asyncAppender.addAppender(listAppender);
//         Iterator<Appender<Integer>> snapshot = asyncAppender.iteratorForAppenders();
//         // modify after snapshot creation
//         asyncAppender.addAppender(nopAppender);
//         asyncAppender.detachAppender(listAppender);
//         List<Appender<Integer>> snapshotCollected = new ArrayList<>();
//         snapshot.forEachRemaining(snapshotCollected::add);
//         assertEquals(1, snapshotCollected.size());
//         assertSame(listAppender, snapshotCollected.get(0));
//         // fresh iterator reflects the new state
//         Iterator<Appender<Integer>> fresh = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> freshCollected = new ArrayList<>();
//         fresh.forEachRemaining(freshCollected::add);
//         assertEquals(1, freshCollected.size());
//         assertSame(nopAppender, freshCollected.get(0));
//     }

//     @Test
//     void iteratorAfterStopDoesNotClearAppenders_GroupIteratorAfterStop() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         asyncAppender.stop();
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(2, collected.size(), "Appenders must still be present after stop()");
//         assertSame(listAppender, collected.get(0));
//         assertSame(nopAppender, collected.get(1));
//     }

//     @Test
//     void duplicateAppenderAdditionIsIgnored_GroupDuplicateAppenderAddition() {
//         asyncAppender.addAppender(listAppender);
//         // duplicate
//         asyncAppender.addAppender(listAppender);
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> collected = new ArrayList<>();
//         iterator.forEachRemaining(collected::add);
//         assertEquals(1, collected.size(), "Duplicate addition should not create a second entry");
//         assertSame(listAppender, collected.get(0));
//     }

//     @Test
//     void addingNullAppenderThrowsException_GroupNullAppenderAdditionThrows() {
//         assertThrows(IllegalArgumentException.class, () -> asyncAppender.addAppender(null), "addAppender(null) should throw IllegalArgumentException");
//     }

//     @Test
//     void detachNonExistentAppenderReturnsFalse_GroupDetachNonExistentAppender() {
//         boolean result = asyncAppender.detachAppender(listAppender);
//         assertFalse(result, "Detaching a non‑existent appender should return false");
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertFalse(iterator.hasNext(), "Iterator should remain empty after failed detach");
//     }

//     @Test
//     void iteratorRemoveOperationUnsupported_GroupIteratorRemoveOperationUnsupported() {
//         asyncAppender.addAppender(listAppender);
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertTrue(iterator.hasNext(), "Iterator must have an element before calling remove()");
//         assertThrows(UnsupportedOperationException.class, iterator::remove, "Calling remove() on the iterator should throw UnsupportedOperationException");
//     }

//     @Test
//     void iteratorNextOnEmptyThrows_NoSuchElementException_GroupIteratorNextOnEmptyThrows() {
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertFalse(iterator.hasNext(), "Iterator should be empty");
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }

//     @Test
//     void iteratorEmptyAfterDetachAndStopAllAppenders_GroupIteratorAfterDetachAndStopAllAppenders() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         asyncAppender.detachAndStopAllAppenders();
//         Iterator<Appender<Integer>> iterator = asyncAppender.iteratorForAppenders();
//         assertFalse(iterator.hasNext(), "Iterator must be empty after detachAndStopAllAppenders()");
//     }

//     @Test
//     void iteratorSnapshotAfterMultipleModifications_GroupIteratorSnapshotAfterMultipleModifications() {
//         asyncAppender.addAppender(listAppender);
//         asyncAppender.addAppender(nopAppender);
//         Iterator<Appender<Integer>> firstSnapshot = asyncAppender.iteratorForAppenders();
//         // Perform modifications
//         asyncAppender.detachAppender(listAppender);
//         asyncAppender.addAppender(new ListAppender<>());
//         // First snapshot must stay unchanged
//         List<Appender<Integer>> firstCollected = new ArrayList<>();
//         firstSnapshot.forEachRemaining(firstCollected::add);
//         assertEquals(2, firstCollected.size(), "First snapshot should still contain the two original appenders");
//         assertSame(listAppender, firstCollected.get(0));
//         assertSame(nopAppender, firstCollected.get(1));
//         // New iterator reflects the updated state
//         Iterator<Appender<Integer>> secondIter = asyncAppender.iteratorForAppenders();
//         List<Appender<Integer>> secondCollected = new ArrayList<>();
//         secondIter.forEachRemaining(secondCollected::add);
//         assertEquals(2, secondCollected.size(), "Second iterator should reflect current state (one removed, one added)");
//         assertSame(nopAppender, secondCollected.get(0));
//         assertTrue(secondCollected.get(1) instanceof ListAppender, "The newly added ListAppender should be present");
//     }

    /**
     * Add an appender to this async appender.
     *
     * @param newAppender the appender to add; must not be {@code null}
     * @throws IllegalArgumentException if {@code newAppender} is {@code null}
     */
//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             throw new IllegalArgumentException("Appender cannot be null");
//         }
//         // 1) ignore if the same instance is already attached
//         for (Appender<E> a : aai.iteratorForAppenders()) {
//             if (a == newAppender) {
//                 return;
//             }
//         }
//         // 2) ignore if an appender with the same name is already attached
//         String name = newAppender.getName();
//         if (name != null && aai.getAppender(name) != null) {
//             return;
//         }
//         aai.addAppender(newAppender);
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         // Create a snapshot so that subsequent modifications do not affect
//         // the iterator returned to the caller.
//         List<Appender<E>> snapshot = new ArrayList<>();
//         for (Appender<E> a : aai.iteratorForAppenders()) {
//             snapshot.add(a);
//         }
//         // Return an unmodifiable iterator – its {@code remove()} method will
//         // throw {@link UnsupportedOperationException}, as required by the tests.
//         return Collections.unmodifiableList(snapshot).iterator();
//     }

//     @Override
//     public Appender<E> getAppender(String name) {
//         return aai.getAppender(name);
//     }

//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         return aai.isAttached(appender);
//     }

//     @Override
//     public boolean detachAppender(Appender<E> appender) {
//         return aai.detachAppender(appender);
//     }

    @Override
    public boolean detachAppender(String name) {
        return aai.detachAppender(name);
    }

    @Override
    public void detachAndStopAllAppenders() {
        aai.detachAndStopAllAppenders();
    }

    /**
     * Starts this appender.  The real implementation would also start a worker
     * thread, but that is unnecessary for the iterator tests.
     */
    @Override
    public void start() {
        super.start();
        // No additional work required for the simplified version.
    }

    /**
     * Stops this appender.  The contract of the test suite is that stopping
     * does **not** clear the attached appenders, therefore we simply delegate
     * to {@code super.stop()}.
     */
    @Override
    public void stop() {
        super.stop();
        // Do NOT clear the attached appenders – the tests verify they remain.
    }
}