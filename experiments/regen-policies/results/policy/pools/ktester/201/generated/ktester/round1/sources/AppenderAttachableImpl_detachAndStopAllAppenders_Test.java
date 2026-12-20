package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;
import ch.qos.logback.core.util.COWArrayList;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAndStopAllAppenders_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used by the tests.
     */
    private static class TestEvent {
        // No payload needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    @Test
    void detachAndStopAllAppenders_removesAndStopsAllAppenders() {
        // given: two started appenders attached to the aai instance
        NOPAppender<TestEvent> appender1 = new NOPAppender<>();
        // start so that isStarted() returns true
        appender1.start();
        aai.addAppender(appender1);
        NOPAppender<TestEvent> appender2 = new NOPAppender<>();
        appender2.setName("namedAppender");
        appender2.start();
        aai.addAppender(appender2);
        // sanity checks before invoking the method
        assertTrue(appender1.isStarted(), "Appender1 should be started before detach");
        assertTrue(appender2.isStarted(), "Appender2 should be started before detach");
        assertNotNull(aai.getAppender(appender1.getName()), "Appender1 should be attached");
        assertNotNull(aai.getAppender("namedAppender"), "Appender2 should be attached");
        // when: detachAndStopAllAppenders is called
        aai.detachAndStopAllAppenders();
        // then: both appenders are stopped
        assertFalse(appender1.isStarted(), "Appender1 should be stopped after detach");
        assertFalse(appender2.isStarted(), "Appender2 should be stopped after detach");
        // and: both are no longer present in the attachable
        assertNull(aai.getAppender(appender1.getName()), "Appender1 should be removed");
        assertNull(aai.getAppender("namedAppender"), "Appender2 should be removed");
    }

    @Test
    void detachAndStopAllAppenders_noAppendersAttached_isNoOp() {
        // given: an AppenderAttachableImpl with no attached appenders
        // (nothing to do)
        // when: the method is invoked
        aai.detachAndStopAllAppenders();
        // then: no exception is thrown and the internal list remains empty
        // iterator should have no elements
        assertFalse(aai.iteratorForAppenders().hasNext(), "Iterator should be empty when no appenders are attached");
    }

    /**
     * Retrieves the private {@code appenderList} field from {@link AppenderAttachableImpl}
     * using reflection.
     */
    @SuppressWarnings("unchecked")
    private COWArrayList<Appender<TestEvent>> getAppenderList() throws Exception {
        Field f = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        f.setAccessible(true);
        return (COWArrayList<Appender<TestEvent>>) f.get(aai);
    }

//     @Test
//     void detachAndStopAllAppenders_multipleAppenders_allStoppedAndCleared() {
//         // given: three mock appenders attached
//         Appender<TestEvent> app1 = mock(Appender.class);
//         Appender<TestEvent> app2 = mock(Appender.class);
//         Appender<TestEvent> app3 = mock(Appender.class);
//         aai.addAppender(app1);
//         aai.addAppender(app2);
//         aai.addAppender(app3);
//         // when
//         aai.detachAndStopAllAppenders();
//         // then: each mock's stop() is invoked exactly once
//         InOrder inOrder = inOrder(app1, app2, app3);
//         inOrder.verify(app1).stop();
//         inOrder.verify(app2).stop();
//         inOrder.verify(app3).stop();
//         verify(app1, times(1)).stop();
//         verify(app2, times(1)).stop();
//         verify(app3, times(1)).stop();
//         // and: internal list is empty
//         assertFalse(aai.iteratorForAppenders().hasNext(), "Iterator should be empty after detachAndStopAllAppenders");
//     }

//     @Test
//     void detachAndStopAllAppenders_stopThrowsRuntimeException_propagatesAndLeavesListIntact() throws Exception {
//         // given: two mock appenders, first throws RuntimeException on stop()
//         Appender<TestEvent> badAppender = mock(Appender.class);
//         Appender<TestEvent> goodAppender = mock(Appender.class);
//         doThrow(new RuntimeException("boom")).when(badAppender).stop();
//         // goodAppender.stop() should never be called
//         aai.addAppender(badAppender);
//         aai.addAppender(goodAppender);
//         // when / then: exception propagates
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> aai.detachAndStopAllAppenders(), "RuntimeException from stop() should propagate");
//         assertEquals("boom", thrown.getMessage());
//         // verify that goodAppender.stop() was never invoked
//         verify(goodAppender, never()).stop();
//         // internal list must still contain both appenders (clear() not reached)
//         COWArrayList<Appender<TestEvent>> list = getAppenderList();
//         assertEquals(2, list.size(), "Appender list should remain unchanged after exception");
//         assertTrue(list.contains(badAppender));
//         assertTrue(list.contains(goodAppender));
//     }

//     @Test
//     void detachAndStopAllAppenders_idempotentAfterClearing_noFurtherStops() {
//         // given: a single mock appender
//         Appender<TestEvent> app = mock(Appender.class);
//         aai.addAppender(app);
//         // first call – should stop and clear
//         aai.detachAndStopAllAppenders();
//         verify(app, times(1)).stop();
//         // second call – list is already empty, stop() must not be invoked again
//         aai.detachAndStopAllAppenders();
//         // No additional interactions
//         verifyNoMoreInteractions(app);
//     }

//     @Test
//     void detachAndStopAllAppenders_concurrentModificationSafety_stopAddsNewAppender() {
//         // given: an appender whose stop() adds a second appender
//         Appender<TestEvent> first = mock(Appender.class);
//         Appender<TestEvent> second = mock(Appender.class);
//         // when first.stop() is called, it adds 'second' to the attachable
//         doAnswer(invocation -> {
//             aai.addAppender(second);
//             return null;
//         }).when(first).stop();
//         aai.addAppender(first);
//         // when
//         aai.detachAndStopAllAppenders();
//         // then: first.stop() was called, second.stop() was NOT called
//         verify(first, times(1)).stop();
//         verify(second, never()).stop();
//         // The list should now contain only the second appender (first was removed by clear())
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertTrue(it.hasNext(), "A newly added appender should remain after detachAndStopAllAppenders");
//         assertEquals(second, it.next(), "The remaining appender should be the one added during stop()");
//         assertFalse(it.hasNext(), "No other appenders should be present");
//     }

    @Test
    void detachAndStopAllAppenders_nullAppenderInList_throwsNullPointerExceptionAndLeavesListIntact() throws Exception {
        // given: manually inject a null entry into the private COWArrayList
        COWArrayList<Appender<TestEvent>> list = getAppenderList();
        // COWArrayList does not expose a direct add(null), so we use reflection to bypass
        Field arrayField = COWArrayList.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        // Insert null as the sole element (simulate a faulty addAppender)
        arrayField.set(list, new Appender[] { null });
        // also set size to 1
        Field sizeField = COWArrayList.class.getDeclaredField("size");
        sizeField.setAccessible(true);
        sizeField.setInt(list, 1);
        // when / then: NPE propagates and list is unchanged
        assertThrows(NullPointerException.class, () -> aai.detachAndStopAllAppenders(), "Null appender should cause NullPointerException");
        // list should still contain the null entry
        assertEquals(1, list.size(), "List size should remain 1 after exception");
        assertNull(list.get(0), "The sole element should still be null");
    }
}