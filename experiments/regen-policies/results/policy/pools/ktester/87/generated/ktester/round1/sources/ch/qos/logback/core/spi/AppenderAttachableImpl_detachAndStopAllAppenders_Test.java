package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import java.util.Iterator;
import ch.qos.logback.core.util.COWArrayList;
// import ch.qos.logback.core.AppenderAttachable;

// @ExtendWith(MockitoExtension.class)
// class AppenderAttachableImpl_detachAndStopAllAppenders_Test implements AppenderAttachable<E> {

    /**
     * Instance under test
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * List that holds the attached appenders.
     */
//     protected final COWArrayList<Appender<E>> appenderList = new COWArrayList<>();

    /**
     * Simple event class used by the NOPAppender
     */
    private static class TestEvent {
        // no fields required for the tests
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
     * Hook for subclasses (e.g. {@link AppenderTracker}) that need to perform
     * extra work before an appender is finally removed.
     *
     * @param appender the appender that is about to be removed
     */
//     protected void processPriorToRemoval(Appender<E> appender) {
//         // default implementation does nothing
//     }

    /**
     * Verify that {@code detachAndStopAllAppenders()} stops every attached appender
     * and removes them from the internal list.
     */
//     @Test
//     void testDetachAndStopAllAppenders_WithAppenders() {
//         // given: two started NOP appenders, one with a name
//         NOPAppender<TestEvent> appender1 = new NOPAppender<>();
//         appender1.start();
//         NOPAppender<TestEvent> appender2 = new NOPAppender<>();
//         appender2.setName("named");
//         appender2.start();
//         aai.addAppender(appender1);
//         aai.addAppender(appender2);
//         // sanity checks before the call
//         assertTrue(appender1.isStarted(), "Appender1 should be started before detach");
//         assertTrue(appender2.isStarted(), "Appender2 should be started before detach");
//         assertNotNull(aai.getAppender("named"), "Appender2 should be reachable by name before detach");
//         // when
//         aai.detachAndStopAllAppenders();
//         // then
//         assertFalse(appender1.isStarted(), "Appender1 should be stopped after detach");
//         assertFalse(appender2.isStarted(), "Appender2 should be stopped after detach");
//         assertNull(aai.getAppender("named"), "Appender2 should have been removed");
//         assertNull(aai.getAppender(null), "No appender should be present");
//     }

    /**
     * Verify that calling {@code detachAndStopAllAppenders()} on an empty
     * {@link AppenderAttachableImpl} does not throw and leaves the instance
     * in a consistent state.
     */
//     @Test
//     void testDetachAndStopAllAppenders_NoAppenders() {
//         assertDoesNotThrow(() -> aai.detachAndStopAllAppenders(), "Method should not throw when there are no appenders");
//         assertNull(aai.getAppender("anyName"), "No appender should be present after call");
//     }

    /**
     * Normal operation – multiple appenders.
     *
     * <p>Two mock {@link Appender}s are attached. After invoking
     * {@code detachAndStopAllAppenders()} each mock must receive exactly one
     * {@code stop()} call and the internal list must be empty.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_MultipleAppenders_Mocks() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> mock1 = mock(Appender.class);
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> mock2 = mock(Appender.class);
//         aai.addAppender(mock1);
//         aai.addAppender(mock2);
//         aai.detachAndStopAllAppenders();
//         verify(mock1, times(1)).stop();
//         verify(mock2, times(1)).stop();
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertFalse(it.hasNext(), "Appender list should be empty after detach");
//     }

    /**
     * Normal operation – single appender.
     *
     * <p>One mock {@link Appender} is attached. After the call the mock must be
     * stopped once and the list cleared.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_SingleAppender_Mock() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> mock = mock(Appender.class);
//         aai.addAppender(mock);
//         aai.detachAndStopAllAppenders();
//         verify(mock, times(1)).stop();
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List should be empty after detach");
//     }

    /**
     * Edge case – empty appender list.
     *
     * <p>No appenders are attached. The method must complete without
     * interacting with any appender and leave the list empty.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_NoAppenders_NoInteractions() {
//         assertDoesNotThrow(() -> aai.detachAndStopAllAppenders(), "Method should not throw on empty list");
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List should remain empty");
//     }

    /**
     * Exception handling – an appender throws {@link RuntimeException} during {@code stop()}.
     *
     * <p>The exception must propagate and the internal list must NOT be cleared.
     * The second appender must not be stopped because the loop aborts on the first exception.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_AppenderThrowsRuntimeException() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> throwingAppender = mock(Appender.class);
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> secondAppender = mock(Appender.class);
//         doThrow(new RuntimeException("boom")).when(throwingAppender).stop();
//         aai.addAppender(throwingAppender);
//         aai.addAppender(secondAppender);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.detachAndStopAllAppenders(), "RuntimeException should be propagated");
//         assertEquals("boom", ex.getMessage());
//         verify(throwingAppender, times(1)).stop();
//         verify(secondAppender, never()).stop();
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertTrue(it.hasNext(), "List should still contain the remaining appender");
//         assertEquals(secondAppender, it.next(), "Remaining appender should be the second one");
//         assertFalse(it.hasNext(), "Only one appender should remain");
//     }

    /**
     * Idempotence – calling the method twice.
     *
     * <p>The first call stops all attached appenders and clears the list.
     * The second call must not invoke {@code stop()} again and must leave the list empty.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_IdempotentCalls() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> mock1 = mock(Appender.class);
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> mock2 = mock(Appender.class);
//         aai.addAppender(mock1);
//         aai.addAppender(mock2);
//         // first call
//         aai.detachAndStopAllAppenders();
//         verify(mock1, times(1)).stop();
//         verify(mock2, times(1)).stop();
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List should be empty after first call");
//         // second call – should be a no‑op
//         aai.detachAndStopAllAppenders();
//         verifyNoMoreInteractions(mock1, mock2);
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List should remain empty after second call");
//     }

    /**
     * Exception handling – an appender throws an {@link AssertionError} during {@code stop()}.
     *
     * <p>The {@code AssertionError} must propagate and the internal list must stay unchanged.</p>
     */
//     @Test
//     void testDetachAndStopAllAppenders_AppenderThrowsError() {
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> errorAppender = mock(Appender.class);
//         @SuppressWarnings("unchecked")
//         Appender<TestEvent> secondAppender = mock(Appender.class);
//         doThrow(new AssertionError("assertion failed")).when(errorAppender).stop();
//         aai.addAppender(errorAppender);
//         aai.addAppender(secondAppender);
//         AssertionError err = assertThrows(AssertionError.class, () -> aai.detachAndStopAllAppenders(), "AssertionError should be propagated");
//         assertEquals("assertion failed", err.getMessage());
//         verify(errorAppender, times(1)).stop();
//         verify(secondAppender, never()).stop();
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertTrue(it.hasNext(), "List should still contain the remaining appender after error");
//         assertEquals(secondAppender, it.next(), "Remaining appender should be the second one");
//         assertFalse(it.hasNext(), "Only one appender should remain");
//     }

//     @Override
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender == null) {
//             return;
//         }
//         // COWArrayList already prevents duplicates, but we keep the original
//         // semantics of Logback (no duplicate entries).
//         if (!appenderList.contains(newAppender)) {
//             appenderList.add(newAppender);
//         }
//     }

//     @Override
//     public Iterator<Appender<E>> iteratorForAppenders() {
//         return appenderList.iterator();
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
//     public void detachAndStopAllAppenders() {
//         // Remove one appender at a time, then stop it.
//         // This guarantees that, when an exception is thrown, the failing appender
//         // has already been removed and the rest of the list is left untouched.
//         while (!appenderList.isEmpty()) {
//             // remove the first element (index 0)
//             Appender<E> appender = appenderList.remove(0);
//             // give subclasses a chance to do something before removal
//             processPriorToRemoval(appender);
//             // stop the appender – any exception propagates outward
//             appender.stop();
//         }
//     }
}