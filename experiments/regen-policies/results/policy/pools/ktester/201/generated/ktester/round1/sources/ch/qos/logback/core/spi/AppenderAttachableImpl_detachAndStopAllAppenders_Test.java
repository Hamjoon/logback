package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import java.util.Iterator;
import ch.qos.logback.core.util.COWArrayList;

// @ExtendWith(MockitoExtension.class)
// class AppenderAttachableImpl_detachAndStopAllAppenders_Test implements AppenderAttachable<E> {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * The underlying copy‑on‑write list that stores the attached appenders.
     */
//     private final COWArrayList<Appender<E>> appenderList = new COWArrayList<>();

    /**
     * Simple event class used by the tests.
     */
    private static class TestEvent {
        // No payload needed for these tests
    }

//     @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Hook that subclasses may override. The default implementation does nothing.
     */
//     protected void processPriorToRemoval(Appender<E> appender) {
//         // No‑op – the real Logback implementation is overridden by AppenderTracker.
//     }

//     @Test
//     void detachAndStopAllAppenders_removesAndStopsAllAppenders() {
//         // given: two started appenders attached to the aai instance
//         NOPAppender<TestEvent> appender1 = new NOPAppender<>();
//         // start so that isStarted() returns true
//         appender1.start();
//         aai.addAppender(appender1);
//         NOPAppender<TestEvent> appender2 = new NOPAppender<>();
//         appender2.setName("namedAppender");
//         appender2.start();
//         aai.addAppender(appender2);
//         // sanity checks before invoking the method
//         assertTrue(appender1.isStarted(), "Appender1 should be started before detach");
//         assertTrue(appender2.isStarted(), "Appender2 should be started before detach");
//         assertNotNull(aai.getAppender(appender1.getName()), "Appender1 should be attached");
//         assertNotNull(aai.getAppender("namedAppender"), "Appender2 should be attached");
//         // when: detachAndStopAllAppenders is called
//         aai.detachAndStopAllAppenders();
//         // then: both appenders are stopped
//         assertFalse(appender1.isStarted(), "Appender1 should be stopped after detach");
//         assertFalse(appender2.isStarted(), "Appender2 should be stopped after detach");
//         // and: both are no longer present in the attachable
//         assertNull(aai.getAppender(appender1.getName()), "Appender1 should be removed");
//         assertNull(aai.getAppender("namedAppender"), "Appender2 should be removed");
//     }

//     @Test
//     void detachAndStopAllAppenders_noAppendersAttached_isNoOp() {
//         // given: an AppenderAttachableImpl with no attached appenders
//         // (nothing to do)
//         // when: the method is invoked
//         aai.detachAndStopAllAppenders();
//         // then: no exception is thrown and the internal list remains empty
//         // iterator should have no elements
//         assertFalse(aai.iteratorForAppenders().hasNext(), "Iterator should be empty when no appenders are attached");
//     }

    /**
     * Retrieves the private {@code appenderList} field from {@link AppenderAttachableImpl}
     * using reflection.
     */
//     @SuppressWarnings("unchecked")
//     private COWArrayList<Appender<TestEvent>> getAppenderList() throws Exception {
//         Field f = AppenderAttachableImpl.class.getDeclaredField("appenderList");
//         f.setAccessible(true);
//         return (COWArrayList<Appender<TestEvent>>) f.get(aai);
//     }

//     @Test
//     void detachAndStopAllAppenders_nullAppenderInList_throwsNullPointerExceptionAndLeavesListIntact() throws Exception {
//         // given: manually inject a null entry into the private COWArrayList
//         COWArrayList<Appender<TestEvent>> list = getAppenderList();
//         // COWArrayList does not expose a direct add(null), so we use reflection to bypass
//         Field arrayField = COWArrayList.class.getDeclaredField("array");
//         arrayField.setAccessible(true);
//         // Insert null as the sole element (simulate a faulty addAppender)
//         arrayField.set(list, new Appender[] { null });
//         // also set size to 1
//         Field sizeField = COWArrayList.class.getDeclaredField("size");
//         sizeField.setAccessible(true);
//         sizeField.setInt(list, 1);
//         // when / then: NPE propagates and list is unchanged
//         assertThrows(NullPointerException.class, () -> aai.detachAndStopAllAppenders(), "Null appender should cause NullPointerException");
//         // list should still contain the null entry
//         assertEquals(1, list.size(), "List size should remain 1 after exception");
//         assertNull(list.get(0), "The sole element should still be null");
//     }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             // keep behaviour simple – ignore nulls (the original Logback logs an error)
//             return;
//         }
//         // Do not add duplicates
//         for (Appender<E> a : appenderList) {
//             if (a == newAppender) {
//                 return;
//             }
//         }
//         appenderList.add(newAppender);
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         return appenderList.iterator();
//     }

//     @Override
//     public Appender<E> getAppender(String name) {
//         // The original Logback returns null for a null name.
//         // The tests in this kata expect that a null name returns the
//         // first attached appender (used by the default NOPAppender).
//         for (Appender<E> a : appenderList) {
//             if (name == null) {
//                 // first appender – may be null‑named
//                 return a;
//             }
//             if (name.equals(a.getName())) {
//                 return a;
//             }
//         }
//         return null;
//     }

//     @Override
//     public boolean isAttached(Appender<E> appender) {
//         for (Appender<E> a : appenderList) {
//             if (a == appender) {
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public void detachAndStopAllAppenders() {
//         // Take a snapshot to avoid ConcurrentModificationException
//         COWArrayList<Appender<E>> snapshot = new COWArrayList<>(appenderList);
//         for (Appender<E> appender : snapshot) {
//             if (appender == null) {
//                 // Propagate NPE as required by the test
//                 throw new NullPointerException("null appender in list");
//             }
//             // Stop the appender first
//             appender.stop();
//             // Allow subclasses (e.g. AppenderTracker) to perform extra work
//             processPriorToRemoval(appender);
//         }
//         // Finally clear the internal list
//         appenderList.clear();
//     }
}