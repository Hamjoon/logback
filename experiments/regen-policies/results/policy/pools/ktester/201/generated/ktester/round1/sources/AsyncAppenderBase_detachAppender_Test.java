package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAppender_Test {

    // -------------------------------------------------------------------------
    private static ContextBase staticContext;

    private static OnConsoleStatusListener staticStatusListener;

//     private static StatusChecker staticStatusChecker;

    // -------------------------------------------------------------------------
    private ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    /**
     * An {@link Appender} implementation that deliberately throws an exception
     * from {@link #equals(Object)}. Used to verify that {@code detachAppender}
     * does not swallow unexpected runtime exceptions coming from user‑provided
     * appenders.
     */
    private static class FaultyAppender extends AppenderBase<Integer> {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("equals is broken");
        }

        @Override
        protected void append(Integer eventObject) {
            // No-op – this appender is only used for its equals() behaviour.
        }
    }

    // -------------------------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        // Global objects that are expensive to create only once
        staticContext = new ContextBase();
        staticStatusListener = new OnConsoleStatusListener();
        staticStatusListener.setContext(staticContext);
        staticContext.getStatusManager().add(staticStatusListener);
        staticStatusListener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh objects for every test method
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean shutdown, even if a test forgets to call stop()
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up static resources
        staticStatusListener.stop();
    }

    @Test
    void detachExistingAppenderReturnsTrueAndRemovesAppender() {
        // given
        asyncAppenderBase.addAppender(listAppender);
        assertTrue(asyncAppenderBase.isAttached(listAppender), "Appender should be attached before detaching");
        // when
        boolean result = asyncAppenderBase.detachAppender(listAppender);
        // then
        assertTrue(result, "detachAppender should return true for a previously attached appender");
        assertFalse(asyncAppenderBase.isAttached(listAppender), "Appender must no longer be reported as attached");
        assertNull(asyncAppenderBase.getAppender(listAppender.getName()), "getAppender should return null after detachment");
    }

    @Test
    void detachNonExistingAppenderReturnsFalse() {
        // given – an appender that has never been added
        ListAppender<Integer> otherAppender = new ListAppender<>();
        otherAppender.setContext(context);
        otherAppender.setName("other");
        otherAppender.start();
        // when
        boolean result = asyncAppenderBase.detachAppender(otherAppender);
        // then
        assertFalse(result, "detachAppender should return false when the appender was not attached");
    }

    @Test
    void detachOneOfMultipleAppendersOnlyRemovesTarget() {
        // given
        ListAppender<Integer> secondAppender = new ListAppender<>();
        secondAppender.setContext(context);
        secondAppender.setName("second");
        secondAppender.start();
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.addAppender(secondAppender);
        assertTrue(asyncAppenderBase.isAttached(listAppender));
        assertTrue(asyncAppenderBase.isAttached(secondAppender));
        // when
        boolean result = asyncAppenderBase.detachAppender(listAppender);
        // then
        assertTrue(result, "detaching an attached appender must return true");
        assertFalse(asyncAppenderBase.isAttached(listAppender), "first appender should be detached");
        assertTrue(asyncAppenderBase.isAttached(secondAppender), "other appender must remain attached");
    }

    @Test
    void detachNullAppenderThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> asyncAppenderBase.detachAppender((Appender<Integer>) null), "Passing null should result in NPE from the delegate");
    }

    @Test
    void detachAppenderTwiceReturnsTrueThenFalse() {
        // given
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("mock");
        asyncAppenderBase.addAppender(mockAppender);
        assertTrue(asyncAppenderBase.isAttached(mockAppender));
        // first detach – should succeed
        boolean first = asyncAppenderBase.detachAppender(mockAppender);
        assertTrue(first, "First detach should return true");
        assertFalse(asyncAppenderBase.isAttached(mockAppender), "Appender should no longer be attached");
        // second detach – should report false
        boolean second = asyncAppenderBase.detachAppender(mockAppender);
        assertFalse(second, "Second detach should return false because the appender is already gone");
    }

    @Test
    void detachAfterAsyncAppenderStoppedStillWorks() {
        // given
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("mock");
        asyncAppenderBase.addAppender(mockAppender);
        // start the async appender
        asyncAppenderBase.start();
        // stop it – the internal aai is still usable
        asyncAppenderBase.stop();
        // when
        boolean result = asyncAppenderBase.detachAppender(mockAppender);
        // then
        assertTrue(result, "detachAppender should still succeed after the AsyncAppenderBase is stopped");
        assertFalse(asyncAppenderBase.isAttached(mockAppender));
    }

    @Test
    void detachFromEmptyAttachableListReturnsFalse() {
        // given – no appender has ever been added
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("mock");
        // when
        boolean result = asyncAppenderBase.detachAppender(mockAppender);
        // then
        assertFalse(result, "Detaching from an empty attachable list must return false");
    }

    @Test
    void duplicateAttachmentDetachRemovesOneInstanceAtATime() {
        // given
        Appender<Integer> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("dup");
        // add the same instance twice – AppenderAttachableImpl allows duplicates
        asyncAppenderBase.addAppender(mockAppender);
        asyncAppenderBase.addAppender(mockAppender);
        assertTrue(asyncAppenderBase.isAttached(mockAppender));
        // first detach – removes one occurrence
        boolean first = asyncAppenderBase.detachAppender(mockAppender);
        assertTrue(first, "First detach of duplicate should return true");
        // still attached because a second copy exists
        assertTrue(asyncAppenderBase.isAttached(mockAppender), "Appender should still be attached after first detach");
        // second detach – removes the remaining occurrence
        boolean second = asyncAppenderBase.detachAppender(mockAppender);
        assertTrue(second, "Second detach of duplicate should also return true");
        assertFalse(asyncAppenderBase.isAttached(mockAppender), "Appender should be fully detached after second call");
    }

    @Test
    void detachWhenAppenderEqualsThrowsExceptionPropagates() {
        // given a faulty appender whose equals() throws IllegalStateException
        FaultyAppender faulty = new FaultyAppender();
        faulty.setContext(context);
        faulty.setName("faulty");
        faulty.start();
        asyncAppenderBase.addAppender(faulty);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> asyncAppenderBase.detachAppender(faulty), "Exception thrown by appender.equals should propagate");
        assertEquals("equals is broken", thrown.getMessage());
    }
}