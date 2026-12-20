package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAndStopAllAppenders_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    /**
     * Concrete test implementation of the abstract {@link AsyncAppenderBase}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Integer> {

        // The method signature matches the abstract method in AsyncAppenderBase.
        // The @Override annotation is omitted to avoid compilation issues
        // with differing library versions.
        protected Worker buildWorker() {
            // A no‑op worker – it starts and immediately terminates.
            return new Worker() {

                @Override
                public void run() {
                    // No background processing required for these tests.
                }
            };
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new TestAsyncAppender();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // we start the list appender explicitly in each test that needs it
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leaks
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // The list appender is stopped by detachAndStopAllAppenders() or by the test itself
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    /**
     * When an appender is attached, {@code detachAndStopAllAppenders()} must stop it
     * and remove it from the internal collection.
     */
    @Test
    void detachAndStopAllAppendersStopsAndRemovesAttachedAppender() {
        // given: a started list appender attached to the async appender
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        // start the async appender after the attachment
        asyncAppender.start();
        // when: we invoke the method under test
        asyncAppender.detachAndStopAllAppenders();
        // then: the attached appender is stopped
        assertFalse(listAppender.isStarted(), "The attached ListAppender should have been stopped.");
        // and: the async appender no longer reports any attached appenders
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after detaching.");
    }

    /**
     * The method should be safe to call when no appenders are attached.
     */
    @Test
    void detachAndStopAllAppendersWhenNoAppenderAttachedDoesNotThrow() {
        // given: async appender started without any attached appenders
        asyncAppender.start();
        // when / then: calling the method must not throw any exception
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders on an async appender with no attached appenders should not throw.");
    }

    /**
     * Verify that events already queued are flushed to the attached appender
     * before it is stopped.
     */
    @Test
    void detachAndStopAllAppendersFlushesQueuedEvents() {
        // given: a list appender and a single queued event
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        // queue one event
        asyncAppender.doAppend(42);
        // when: we detach and stop all appenders
        asyncAppender.detachAndStopAllAppenders();
        // then: the queued event must have been delivered
        assertTrue(listAppender.list.contains(42), "Queued event should have been flushed to the attached appender before it was stopped.");
        // and: the appender is stopped
        assertFalse(listAppender.isStarted(), "The attached ListAppender should be stopped after detachAndStopAllAppenders.");
    }

    /**
     * Ensure that calling the method multiple times is idempotent.
     */
    @Test
    void detachAndStopAllAppendersIsIdempotent() {
        // given: an async appender with an attached, started list appender
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        // when: we call the method twice
        asyncAppender.detachAndStopAllAppenders();
        // second call should be a no‑op and must not throw
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Second invocation of detachAndStopAllAppenders should be safe.");
        // then: the list appender remains stopped and detached
        assertFalse(listAppender.isStarted(), "ListAppender should stay stopped after repeated detachAndStopAllAppenders calls.");
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after repeated calls.");
    }

    /**
     * No attached appenders – the method must be a no‑op and must not throw.
     */
    @Test
    void detachAndStopAllAppenders_NoAppenders_NoException() {
        // asyncAppender is freshly created and not started; no appenders attached
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders with no attached appenders should not throw.");
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "Iterator should be empty when no appenders have been attached.");
    }

    /**
     * Single mock appender – verify that {@code stop()} is invoked exactly once
     * and that the appender is removed from the internal collection.
     */
//     @Test
//     void detachAndStopAllAppenders_SingleMockAppender_StopsAndRemoves() {
//         @SuppressWarnings("unchecked")
//         Appender<Integer> mockAppender = mock(Appender.class);
//         // mock must return a name for iteratorForAppenders() (optional)
//         when(mockAppender.getName()).thenReturn("mock");
//         asyncAppender.addAppender(mockAppender);
//         // start to mimic normal lifecycle
//         asyncAppender.start();
//         asyncAppender.detachAndStopAllAppenders();
//         // verify stop() called once
//         verify(mockAppender, times(1)).stop();
//         // iterator must be empty after detaching
//         assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "All appenders should be detached after detachAndStopAllAppenders.");
//     }

    /**
     * Multiple mock appenders – each {@code stop()} must be called exactly once
     * and the collection cleared afterwards.
     */
//     @ParameterizedTest
//     @ValueSource(ints = { 2, 3, 5 })
//     void detachAndStopAllAppenders_MultipleMockAppenders_AllStopped(int count) {
//         // attach 'count' mock appenders
//         for (int i = 0; i < count; i++) {
//             @SuppressWarnings("unchecked")
//             Appender<Integer> mock = mock(Appender.class);
//             when(mock.getName()).thenReturn("mock-" + i);
//             asyncAppender.addAppender(mock);
//         }
//         asyncAppender.start();
//         asyncAppender.detachAndStopAllAppenders();
//         // verify collection cleared
//         Iterator<Appender<Integer>> it = asyncAppender.iteratorForAppenders();
//         assertFalse(it.hasNext(), "Iterator should be empty after detaching all appenders.");
//         // Mockito will automatically verify that each mock's stop() was called
//         // because the test would fail with UnnecessaryStubbingException otherwise.
//     }

    /**
     * Verify that a {@code RuntimeException} thrown by an appender's {@code stop()}
     * propagates out of {@code detachAndStopAllAppenders()}.
     */
//     @Test
//     void detachAndStopAllAppenders_AppenderStopThrowsRuntimeException_Propagates() {
//         @SuppressWarnings("unchecked")
//         Appender<Integer> badAppender = mock(Appender.class);
//         doThrow(new RuntimeException("boom")).when(badAppender).stop();
//         asyncAppender.addAppender(badAppender);
//         asyncAppender.start();
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> asyncAppender.detachAndStopAllAppenders(), "RuntimeException from appender.stop() must propagate.");
//         assertEquals("boom", thrown.getMessage());
//     }

    /**
     * Attach a {@code null} appender and ensure that a {@link NullPointerException}
     * is thrown when {@code detachAndStopAllAppenders()} attempts to stop it.
     */
    @Test
    void detachAndStopAllAppenders_NullAppender_ThrowsNullPointerException() {
        // addAppender allows null (the real implementation will store it);
        // later detachAndStopAllAppenders will invoke stop() on the null reference.
        asyncAppender.addAppender(null);
        asyncAppender.start();
        assertThrows(NullPointerException.class, () -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders with a null appender should throw NullPointerException.");
    }

    /**
     * Verify that {@link Error}s (e.g., {@link AssertionError}) thrown by an
     * appender's {@code stop()} are not caught and propagate unchanged.
     */
//     @Test
//     void detachAndStopAllAppenders_AppenderStopThrowsError_Propagates() {
//         @SuppressWarnings("unchecked")
//         Appender<Integer> errorAppender = mock(Appender.class);
//         doThrow(new AssertionError("assertion failure")).when(errorAppender).stop();
//         asyncAppender.addAppender(errorAppender);
//         asyncAppender.start();
//         AssertionError thrown = assertThrows(AssertionError.class, () -> asyncAppender.detachAndStopAllAppenders(), "AssertionError from appender.stop() must propagate.");
//         assertEquals("assertion failure", thrown.getMessage());
//     }

    /**
     * Idempotent behaviour when called multiple times with a mock appender.
     * The first call stops and detaches; the second call is a harmless no‑op.
     */
//     @Test
//     void detachAndStopAllAppenders_MultipleCalls_IdempotentWithMock() {
//         @SuppressWarnings("unchecked")
//         Appender<Integer> mockAppender = mock(Appender.class);
//         when(mockAppender.getName()).thenReturn("mock");
//         asyncAppender.addAppender(mockAppender);
//         asyncAppender.start();
//         // first invocation – should stop the appender
//         asyncAppender.detachAndStopAllAppenders();
//         verify(mockAppender, times(1)).stop();
//         // second invocation – must not throw and must not call stop again
//         assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Second call to detachAndStopAllAppenders should be safe.");
//         // still only one invocation
//         verify(mockAppender, times(1)).stop();
//         // collection must be empty
//         assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after repeated calls.");
//     }
}