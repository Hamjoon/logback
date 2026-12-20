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
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAndStopAllAppenders_Test {

    /**
     * The class under test – a concrete {@code AppenderAttachableImpl}.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event type used by the {@code NOPAppender}.
     */
    private static class TestEvent {
        // No payload needed for these tests.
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
        // GIVEN: two started NOP appenders attached to the AAI instance.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // sanity checks before the operation
        assertTrue(first.isStarted(), "First appender should be started");
        assertTrue(second.isStarted(), "Second appender should be started");
        assertNotNull(aai.getAppender("first"), "First appender should be attached");
        assertNotNull(aai.getAppender("second"), "Second appender should be attached");
        // WHEN: detachAndStopAllAppenders is invoked.
        aai.detachAndStopAllAppenders();
        // THEN: both appenders are stopped.
        assertFalse(first.isStarted(), "First appender should have been stopped");
        assertFalse(second.isStarted(), "Second appender should have been stopped");
        // AND: the internal collection is cleared – getAppender returns null for both names.
        assertNull(aai.getAppender("first"), "First appender should have been removed");
        assertNull(aai.getAppender("second"), "Second appender should have been removed");
        // AND: iterator should be empty (optional sanity check).
        assertFalse(aai.iteratorForAppenders().hasNext(), "No appenders should remain after detachAndStopAllAppenders");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDetachAndStopAllAppenders_WithNoAppenders() {
        // GIVEN: a fresh AppenderAttachableImpl with no appenders.
        assertFalse(aai.iteratorForAppenders().hasNext(), "Pre‑condition: no appenders attached");
        // WHEN: detachAndStopAllAppenders is called.
        assertDoesNotThrow(() -> aai.detachAndStopAllAppenders(), "Method should complete without throwing when no appenders are present");
        // THEN: internal list is still empty.
        assertFalse(aai.iteratorForAppenders().hasNext(), "Appender list must remain empty");
        assertNull(aai.getAppender("any"), "Getting a non‑existent appender should return null");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testDetachAndStopAllAppenders_WithSingleAppender(@Mock Appender<TestEvent> mockAppender) {
//         // GIVEN: a single mocked appender with a name.
//         when(mockAppender.getName()).thenReturn("single");
//         aai.addAppender(mockAppender);
//         // sanity check
//         assertNotNull(aai.getAppender("single"), "Appender should be attached before detach");
//         // WHEN
//         aai.detachAndStopAllAppenders();
//         // THEN: stop() invoked exactly once.
//         verify(mockAppender, times(1)).stop();
//         // AND: the internal list is cleared.
//         assertNull(aai.getAppender("single"), "Appender should have been removed");
//         assertFalse(aai.iteratorForAppenders().hasNext(), "No appenders should remain");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testDetachAndStopAllAppenders_WithMultipleAppenders(@Mock Appender<TestEvent> a1, @Mock Appender<TestEvent> a2, @Mock Appender<TestEvent> a3) {
//         // GIVEN: three mocked appenders added in a known order.
//         when(a1.getName()).thenReturn("A");
//         when(a2.getName()).thenReturn("B");
//         when(a3.getName()).thenReturn("C");
//         aai.addAppender(a1);
//         aai.addAppender(a2);
//         aai.addAppender(a3);
//         // sanity: count attached appenders
//         int count = 0;
//         Iterator<Appender<TestEvent>> itCount = aai.iteratorForAppenders();
//         while (itCount.hasNext()) {
//             itCount.next();
//             count++;
//         }
//         assertEquals(3, count, "Three appenders should be attached before detach");
//         // WHEN
//         aai.detachAndStopAllAppenders();
//         // THEN: stop() called once per appender, respecting insertion order.
//         InOrder inOrder = inOrder(a1, a2, a3);
//         inOrder.verify(a1).stop();
//         inOrder.verify(a2).stop();
//         inOrder.verify(a3).stop();
//         // AND: list cleared.
//         assertNull(aai.getAppender("A"));
//         assertNull(aai.getAppender("B"));
//         assertNull(aai.getAppender("C"));
//         assertFalse(aai.iteratorForAppenders().hasNext(), "Appender list must be empty after detach");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testDetachAndStopAllAppenders_WhenAppenderStopThrowsException(@Mock Appender<TestEvent> badAppender, @Mock Appender<TestEvent> goodAppender) {
//         // GIVEN: two appenders, the first throws on stop().
//         when(badAppender.getName()).thenReturn("bad");
//         when(goodAppender.getName()).thenReturn("good");
//         doThrow(new RuntimeException("stop failed")).when(badAppender).stop();
//         // goodAppender.stop() does nothing (default mock behaviour).
//         aai.addAppender(badAppender);
//         aai.addAppender(goodAppender);
//         // WHEN / THEN: exception propagates and list is NOT cleared.
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> aai.detachAndStopAllAppenders(), "RuntimeException from appender.stop() must propagate");
//         assertEquals("stop failed", thrown.getMessage());
//         // Verify that stop() was invoked on the bad appender (exception point)
//         verify(badAppender, times(1)).stop();
//         // The good appender's stop() should never be reached because the loop aborts on exception.
//         verify(goodAppender, never()).stop();
//         // INTERNAL STATE: both appenders must still be present.
//         assertNotNull(aai.getAppender("bad"), "Bad appender should still be attached after exception");
//         assertNotNull(aai.getAppender("good"), "Good appender should still be attached after exception");
//         // iterator should contain both.
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertTrue(it.hasNext());
//         it.next();
//         assertTrue(it.hasNext());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testDetachAndStopAllAppenders_SubsequentAddAfterClear(@Mock Appender<TestEvent> first, @Mock Appender<TestEvent> second) {
//         // GIVEN: two initial appenders.
//         when(first.getName()).thenReturn("first");
//         when(second.getName()).thenReturn("second");
//         aai.addAppender(first);
//         aai.addAppender(second);
//         // First detach – should stop both and clear the list.
//         aai.detachAndStopAllAppenders();
//         verify(first, times(1)).stop();
//         verify(second, times(1)).stop();
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List must be empty after first detach");
//         // WHEN: a new appender is added after the clear.
//         Appender<TestEvent> newAppender = mock(Appender.class);
//         when(newAppender.getName()).thenReturn("new");
//         aai.addAppender(newAppender);
//         // sanity check: iterator size = 1
//         Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
//         assertTrue(it.hasNext(), "New appender should be present");
//         assertEquals(newAppender, it.next());
//         assertFalse(it.hasNext(), "Only one appender should be present");
//         // WHEN: detachAndStopAllAppenders invoked again.
//         aai.detachAndStopAllAppenders();
//         // THEN: new appender's stop() is called and list cleared.
//         verify(newAppender, times(1)).stop();
//         assertFalse(aai.iteratorForAppenders().hasNext(), "List must be empty after second detach");
//     }
}