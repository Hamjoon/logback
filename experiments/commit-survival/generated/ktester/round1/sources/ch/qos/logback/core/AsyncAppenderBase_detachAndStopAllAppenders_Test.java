package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Iterator;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAndStopAllAppenders_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    private OnConsoleStatusListener statusListener;

    @BeforeEach
    void setupBeforeEach() {
        // ----- Context & status manager -------------------------------------------------
        context = new ContextBase();
        statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
        // ----- AsyncAppenderBase --------------------------------------------------------
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // ----- A simple, deterministic appender -------------------------------------------
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // must be started before it can be stopped later
        listAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped to avoid stray worker threads.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Stop the status listener.
        statusListener.stop();
    }

    @Test
    @DisplayName("detachAndStopAllAppenders stops and detaches attached appenders")
    void detachAndStopAllAppendersStopsAndDetachesAppenders() {
        // given: an async appender with a single attached, started ListAppender
        asyncAppenderBase.addAppender(listAppender);
        // (no need to start asyncAppenderBase – detachAndStopAllAppenders works on the
        //  underlying AppenderAttachableImpl)
        // when: we detach and stop all attached appenders
        asyncAppenderBase.detachAndStopAllAppenders();
        // then: the attached appender is stopped
        Assertions.assertFalse(listAppender.isStarted(), "The attached ListAppender should be stopped after detachAndStopAllAppenders");
        // and: the async appender no longer reports any attached appenders
        Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
        Assertions.assertFalse(it.hasNext(), "AsyncAppenderBase should have no attached appenders after detachAndStopAllAppenders");
    }

    @Test
    @DisplayName("detachAndStopAllAppenders is safe when no appenders are attached")
    void detachAndStopAllAppendersWhenNoAppenders() {
        // given: async appender with no attached appenders
        // (nothing to do)
        // when: we invoke the method
        Assertions.assertDoesNotThrow(() -> asyncAppenderBase.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders with no attached appenders must not throw");
        // then: iterator remains empty
        Assertions.assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Iterator should still be empty");
    }

    @Test
    @DisplayName("No attached appenders – fresh instance")
    void noAppendersFreshInstance() {
        // The async appender is freshly created in @BeforeEach, no appenders added.
        assertDoesNotThrow(() -> asyncAppenderBase.detachAndStopAllAppenders(), "Method should complete normally when no appenders are attached");
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Internal attachable should still be empty");
    }

//     @Test
//     @DisplayName("Multiple attached mock appenders – normal stop")
//     void multipleAppendersNormalStop(@Mock Appender<Integer> appender1, @Mock Appender<Integer> appender2) {
//         // given: two mock appenders attached
//         asyncAppenderBase.addAppender(appender1);
//         asyncAppenderBase.addAppender(appender2);
//         // when
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // then: each stop() is invoked exactly once
//         verify(appender1, times(1)).stop();
//         verify(appender2, times(1)).stop();
//         // and: the internal collection is cleared
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "All appenders should be detached after detachAndStopAllAppenders");
//     }

//     @Test
//     @DisplayName("Multiple attached mock appenders – one already stopped")
//     void multipleAppendersOneAlreadyStopped(@Mock Appender<Integer> appender1, @Mock Appender<Integer> appender2) {
//         // appender1 reports already stopped
//         when(appender1.isStarted()).thenReturn(false);
//         // appender2 reports started (default true)
//         when(appender2.isStarted()).thenReturn(true);
//         asyncAppenderBase.addAppender(appender1);
//         asyncAppenderBase.addAppender(appender2);
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // Both stop() should still be called irrespective of isStarted()
//         verify(appender1, times(1)).stop();
//         verify(appender2, times(1)).stop();
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Internal list must be empty after successful detach");
//     }

//     @Test
//     @DisplayName("Exception thrown by the first appender propagates; second not processed")
//     void exceptionFromFirstAppenderStopsProcessing(@Mock Appender<Integer> appender1, @Mock Appender<Integer> appender2) {
//         // first appender throws on stop()
//         doThrow(new RuntimeException("first")).when(appender1).stop();
//         // second appender should never be touched
//         asyncAppenderBase.addAppender(appender1);
//         asyncAppenderBase.addAppender(appender2);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "Exception from first appender must propagate");
//         assertEquals("first", thrown.getMessage());
//         // verify first stop was attempted, second never
//         verify(appender1, times(1)).stop();
//         verify(appender2, never()).stop();
//         // internal list should still contain the second appender (first was removed before exception)
//         Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
//         assertTrue(it.hasNext(), "Second appender should remain attached after exception");
//         assertSame(appender2, it.next(), "Remaining appender must be the second one");
//     }

//     @Test
//     @DisplayName("Exception thrown by the second appender – first stopped, second propagates")
//     void exceptionFromSecondAppender(@Mock Appender<Integer> appender1, @Mock Appender<Integer> appender2) {
//         // first appender stops normally
//         // second appender throws
//         doThrow(new RuntimeException("second")).when(appender2).stop();
//         asyncAppenderBase.addAppender(appender1);
//         asyncAppenderBase.addAppender(appender2);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "Exception from second appender must propagate");
//         assertEquals("second", thrown.getMessage());
//         // first stop should have been called
//         verify(appender1, times(1)).stop();
//         // second stop called and threw
//         verify(appender2, times(1)).stop();
//         // After exception, the failing appender should still be present
//         Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
//         assertTrue(it.hasNext(), "Failed appender must remain attached");
//         assertSame(appender2, it.next(), "Remaining appender must be the second one");
//     }

//     @Test
//     @DisplayName("Appender throws an Error (AssertionError) – propagates unchanged")
//     void appenderThrowsError(@Mock Appender<Integer> appender) {
//         doThrow(new AssertionError("boom")).when(appender).stop();
//         asyncAppenderBase.addAppender(appender);
//         AssertionError thrown = assertThrows(AssertionError.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "Error thrown by appender must propagate");
//         assertEquals("boom", thrown.getMessage());
//         verify(appender, times(1)).stop();
//         // The failing appender should still be attached
//         Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
//         assertTrue(it.hasNext(), "Appender should remain attached after Error");
//         assertSame(appender, it.next(), "Remaining appender must be the one that threw");
//     }

//     @Test
//     @DisplayName("Re‑invocation after successful detach – second call is a no‑op")
//     void reInvocationAfterSuccessfulDetach(@Mock Appender<Integer> appender) {
//         asyncAppenderBase.addAppender(appender);
//         // first invocation – should stop the appender
//         asyncAppenderBase.detachAndStopAllAppenders();
//         verify(appender, times(1)).stop();
//         // second invocation – nothing should happen
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // verify no additional stop() calls
//         verify(appender, times(1)).stop();
//         // internal collection must stay empty
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "After second call the attachable must still be empty");
//     }

    @Test
    @DisplayName("Repeated calls on an empty attachable – both are no‑ops")
    void repeatedCallsWhenNoAppenders() {
        // first call on fresh instance
        assertDoesNotThrow(() -> asyncAppenderBase.detachAndStopAllAppenders(), "First call on empty attachable must not throw");
        // second call
        assertDoesNotThrow(() -> asyncAppenderBase.detachAndStopAllAppenders(), "Second call on empty attachable must also not throw");
        // confirm still empty
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Attachable should remain empty after repeated calls");
    }
}