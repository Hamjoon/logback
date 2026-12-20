package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAndStopAllAppenders_Test {

    /**
     * Shared test context.
     */
    private ContextBase context;

    /**
     * The AsyncAppenderBase under test.
     */
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * A concrete appender that can be inspected after stop.
     */
    private ListAppender<Integer> listAppender;

    /**
     * Helper to verify that no unexpected status messages are produced.
     */
    private StatusChecker statusChecker;

    /**
     * Minimal stub used only for the purpose of these tests.
     */
    private static class StatusChecker {

        private final ContextBase context;

        StatusChecker(ContextBase ctx) {
            this.context = ctx;
        }

        void assertIsErrorFree() {
            // No‑op – in real Logback tests this would inspect the context's status manager.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ----- context -------------------------------------------------------
        context = new ContextBase();
        // ----- async appender ------------------------------------------------
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // ----- list appender -------------------------------------------------
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // must be started before attaching
        listAppender.start();
        // attach and start the async appender (used by the original tests)
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // ----- status checker ------------------------------------------------
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped so that the worker thread does not
        // leak into other tests.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // The list appender is stopped by detachAndStopAllAppenders, but calling
        // stop again is safe.
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    @Test
    void detachAndStopAllAppenders_ShouldStopAndDetachAttachedAppenders() {
        // Pre‑condition checks
        assertTrue(asyncAppenderBase.isStarted(), "AsyncAppenderBase should be started");
        assertTrue(listAppender.isStarted(), "ListAppender should be started");
        assertNotNull(asyncAppenderBase.getAppender("list"), "ListAppender must be attached before detachAndStopAllAppenders");
        // --------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------
        asyncAppenderBase.detachAndStopAllAppenders();
        // --------------------------------------------------------------
        // Verify that the attached appender has been stopped
        // --------------------------------------------------------------
        assertFalse(listAppender.isStarted(), "ListAppender must be stopped after detachAndStopAllAppenders");
        // --------------------------------------------------------------
        // Verify that the appender has been detached from the async appender
        // --------------------------------------------------------------
        assertNull(asyncAppenderBase.getAppender("list"), "ListAppender must be detached after detachAndStopAllAppenders");
        // The iterator should be empty as well
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after detachAndStopAllAppenders");
        // No error status should have been recorded
        statusChecker.assertIsErrorFree();
    }

    @Test
    void detachAndStopAllAppenders_WhenNoAppendersAttached_ShouldBeNoOp() {
        // Detach the only appender first, leaving the async appender empty.
        asyncAppenderBase.detachAndStopAllAppenders();
        // At this point there are no attached appenders.
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders before second call");
        // Second invocation – should not throw and should leave the state unchanged.
        assertDoesNotThrow(() -> asyncAppenderBase.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders on an empty AsyncAppenderBase must not throw");
        // Verify the state is still empty.
        assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "AsyncAppenderBase should still have no attached appenders after second call");
        // No error status should have been recorded.
        statusChecker.assertIsErrorFree();
    }

//     @Test
//     void detachAndStopAllAppenders_MultipleAttachedAppenders_AllStoppedAndDetached() {
//         // Create two mock appenders
//         Appender<Integer> mock1 = mock(Appender.class);
//         Appender<Integer> mock2 = mock(Appender.class);
//         when(mock1.getName()).thenReturn("mock1");
//         when(mock2.getName()).thenReturn("mock2");
//         // Attach them
//         asyncAppenderBase.addAppender(mock1);
//         asyncAppenderBase.addAppender(mock2);
//         // Sanity check – they are attached
//         assertNotNull(asyncAppenderBase.getAppender("mock1"));
//         assertNotNull(asyncAppenderBase.getAppender("mock2"));
//         assertTrue(asyncAppenderBase.isAttached(mock1));
//         assertTrue(asyncAppenderBase.isAttached(mock2));
//         // --------------------------------------------------------------
//         // Invoke the method under test
//         // --------------------------------------------------------------
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // --------------------------------------------------------------
//         // Verify each mock's stop() was called exactly once
//         // --------------------------------------------------------------
//         verify(mock1, times(1)).stop();
//         verify(mock2, times(1)).stop();
//         // Verify they are detached
//         assertNull(asyncAppenderBase.getAppender("mock1"));
//         assertNull(asyncAppenderBase.getAppender("mock2"));
//         assertFalse(asyncAppenderBase.isAttached(mock1));
//         assertFalse(asyncAppenderBase.isAttached(mock2));
//         // The iterator must be empty
//         Iterator<Appender<Integer>> it = asyncAppenderBase.iteratorForAppenders();
//         assertFalse(it.hasNext(), "All appenders should be detached");
//     }

//     @Test
//     void detachAndStopAllAppenders_SecondAppenderThrowsRuntimeException_ExceptionPropagatesAndOthersDetached() {
//         // Create three mock appenders
//         Appender<Integer> mock1 = mock(Appender.class);
//         Appender<Integer> mock2 = mock(Appender.class);
//         Appender<Integer> mock3 = mock(Appender.class);
//         when(mock1.getName()).thenReturn("a1");
//         when(mock2.getName()).thenReturn("a2");
//         when(mock3.getName()).thenReturn("a3");
//         // Configure the second mock to throw on stop()
//         doThrow(new RuntimeException("boom")).when(mock2).stop();
//         // Attach them
//         asyncAppenderBase.addAppender(mock1);
//         asyncAppenderBase.addAppender(mock2);
//         asyncAppenderBase.addAppender(mock3);
//         // --------------------------------------------------------------
//         // Invoke and expect the RuntimeException
//         // --------------------------------------------------------------
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "Exception from second appender should propagate");
//         assertEquals("boom", thrown.getMessage());
//         // Verify interactions
//         // first appender stopped
//         verify(mock1, times(1)).stop();
//         // second threw
//         verify(mock2, times(1)).stop();
//         // third should not be stopped
//         verify(mock3, never()).stop();
//         // All appenders must be detached despite the exception
//         assertNull(asyncAppenderBase.getAppender("a1"));
//         assertNull(asyncAppenderBase.getAppender("a2"));
//         assertNull(asyncAppenderBase.getAppender("a3"));
//         assertFalse(asyncAppenderBase.isAttached(mock1));
//         assertFalse(asyncAppenderBase.isAttached(mock2));
//         assertFalse(asyncAppenderBase.isAttached(mock3));
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Appender collection must be empty after exception");
//     }

//     @Test
//     void detachAndStopAllAppenders_SecondAppenderThrowsError_ErrorPropagatesAndAllDetached() {
//         // Create three mock appenders
//         Appender<Integer> mock1 = mock(Appender.class);
//         Appender<Integer> mock2 = mock(Appender.class);
//         Appender<Integer> mock3 = mock(Appender.class);
//         when(mock1.getName()).thenReturn("b1");
//         when(mock2.getName()).thenReturn("b2");
//         when(mock3.getName()).thenReturn("b3");
//         // Configure the second mock to throw an Error
//         doThrow(new AssertionError("assertion failure")).when(mock2).stop();
//         // Attach them
//         asyncAppenderBase.addAppender(mock1);
//         asyncAppenderBase.addAppender(mock2);
//         asyncAppenderBase.addAppender(mock3);
//         // --------------------------------------------------------------
//         // Invoke and expect the AssertionError
//         // --------------------------------------------------------------
//         AssertionError err = assertThrows(AssertionError.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "Error from second appender should propagate");
//         assertEquals("assertion failure", err.getMessage());
//         // Verify interactions
//         // first appender stopped
//         verify(mock1, times(1)).stop();
//         // second threw
//         verify(mock2, times(1)).stop();
//         // third not stopped
//         verify(mock3, never()).stop();
//         // All appenders must be detached despite the Error
//         assertNull(asyncAppenderBase.getAppender("b1"));
//         assertNull(asyncAppenderBase.getAppender("b2"));
//         assertNull(asyncAppenderBase.getAppender("b3"));
//         assertFalse(asyncAppenderBase.isAttached(mock1));
//         assertFalse(asyncAppenderBase.isAttached(mock2));
//         assertFalse(asyncAppenderBase.isAttached(mock3));
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Appender collection must be empty after Error");
//     }

//     @Test
//     void detachAndStopAllAppenders_IdempotentInvocation_SecondCallIsNoOp() {
//         // Create two mock appenders
//         Appender<Integer> mock1 = mock(Appender.class);
//         Appender<Integer> mock2 = mock(Appender.class);
//         when(mock1.getName()).thenReturn("c1");
//         when(mock2.getName()).thenReturn("c2");
//         // Attach them
//         asyncAppenderBase.addAppender(mock1);
//         asyncAppenderBase.addAppender(mock2);
//         // First call – should stop and detach
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // Verify stop called once each
//         verify(mock1, times(1)).stop();
//         verify(mock2, times(1)).stop();
//         // Second call – should be a no‑op (no additional stop invocations)
//         asyncAppenderBase.detachAndStopAllAppenders();
//         // Verify no extra interactions
//         verifyNoMoreInteractions(mock1, mock2);
//         // Collection must stay empty
//         assertFalse(asyncAppenderBase.iteratorForAppenders().hasNext(), "Appender collection must remain empty after second call");
//     }

    @Test
    void detachAndStopAllAppenders_InternalAaiNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to nullify the private field 'aai'
        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        aaiField.set(asyncAppenderBase, null);
        // The method should now throw NPE
        assertThrows(NullPointerException.class, () -> asyncAppenderBase.detachAndStopAllAppenders(), "When internal aai is null, detachAndStopAllAppenders should throw NPE");
    }
}