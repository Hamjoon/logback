package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_isAttached_Test {

    // Shared immutable context for all tests
    private static Context context;

    // Instance under test
    private AsyncAppenderBase<Integer> asyncAppender;

    // A concrete appender used for attachment verification
    private ListAppender<Integer> listAppender;

    // -------------------------------------------------------------------------
    @Mock
    private Appender<Integer> mockAppender1;

    @Mock
    private Appender<Integer> mockAppender2;

    @Mock
    private Appender<Integer> mockAppender3;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a single ContextBase that can be reused.
        context = new ContextBase();
        // Optional: attach a status listener so that any internal errors are visible during test runs.
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh AsyncAppenderBase for each test
        asyncAppender = new AsyncAppenderBase<>();
        // Configure the async appender with the shared context
        asyncAppender.setContext(context);
        // Prepare a ListAppender – a simple, in‑memory appender
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // start so that it can be attached without errors
        listAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the async appender if it was started during the test
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // Stop the list appender – safe to call even if already stopped
        listAppender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Print any status messages that may have been collected.
        // This is helpful when a test fails and we need to see internal logs.
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
    }

    @Test
    void isAttachedReturnsTrueWhenAppenderHasBeenAdded() {
        // given
        asyncAppender.addAppender(listAppender);
        // when
        boolean attached = asyncAppender.isAttached(listAppender);
        // then
        assertTrue(attached, "Appender should be reported as attached after addAppender()");
    }

    @Test
    void isAttachedReturnsFalseWhenAppenderHasNotBeenAdded() {
        // given – no appender has been attached yet
        // when
        boolean attached = asyncAppender.isAttached(listAppender);
        // then
        assertFalse(attached, "Appender should not be reported as attached before addAppender()");
    }

    @Test
    void isAttachedReturnsFalseForDifferentAppender() {
        // given
        ListAppender<Integer> anotherAppender = new ListAppender<>();
        anotherAppender.setContext(context);
        anotherAppender.setName("another");
        anotherAppender.start();
        // attach only listAppender
        asyncAppender.addAppender(listAppender);
        // when
        boolean attached = asyncAppender.isAttached(anotherAppender);
        // then
        assertFalse(attached, "Appender that was not added should not be reported as attached");
        anotherAppender.stop();
    }

    @Test
    void isAttachedHandlesNullGracefully() {
        // given – null argument
        // when / then
        assertFalse(asyncAppender.isAttached(null), "Calling isAttached(null) should safely return false rather than throwing");
    }

    @Test
    void isAttachedReturnsFalseWhenArgumentIsNull() {
        // given – no setup required
        // when
        boolean result = asyncAppender.isAttached(null);
        // then
        assertFalse(result, "Calling isAttached(null) should safely return false");
    }

    @Test
    void isAttachedReturnsFalseWhenNoAppenderHasBeenAdded() {
        // given – asyncAppender has no attached appenders
        // when
        boolean result = asyncAppender.isAttached(mockAppender1);
        // then
        assertFalse(result, "With no appenders added, any non‑null appender must be reported as not attached");
    }

    @Test
    void isAttachedReturnsTrueAfterAddingAppender() {
        // given
        asyncAppender.addAppender(mockAppender1);
        // when
        boolean result = asyncAppender.isAttached(mockAppender1);
        // then
        assertTrue(result, "Appender that has been added should be reported as attached");
    }

    @Test
    void isAttachedReturnsFalseForDifferentAppenderThatWasNeverAdded() {
        // given – only mockAppender1 is attached
        asyncAppender.addAppender(mockAppender1);
        // when
        boolean result = asyncAppender.isAttached(mockAppender2);
        // then
        assertFalse(result, "Appender that was never added must be reported as not attached");
    }

    @Test
    void isAttachedReturnsFalseAfterAppenderHasBeenDetached() {
        // given – attach then detach mockAppender1
        asyncAppender.addAppender(mockAppender1);
        boolean detached = asyncAppender.detachAppender(mockAppender1);
        assertTrue(detached, "detachAppender should return true for an attached appender");
        // when
        boolean result = asyncAppender.isAttached(mockAppender1);
        // then
        assertFalse(result, "After detaching, the appender must no longer be reported as attached");
    }

    @Test
    void isAttachedHandlesMultipleAppendersCorrectly() {
        // given – attach two distinct appenders
        asyncAppender.addAppender(mockAppender1);
        asyncAppender.addAppender(mockAppender2);
        // when / then – each attached appender must be reported as attached
        assertTrue(asyncAppender.isAttached(mockAppender1), "First attached appender should be reported as attached");
        assertTrue(asyncAppender.isAttached(mockAppender2), "Second attached appender should be reported as attached");
        // and – a third, never‑added appender must still be reported as not attached
        assertFalse(asyncAppender.isAttached(mockAppender3), "Appender that was never added must be reported as not attached even when others are present");
    }

    @Test
    void isAttachedReturnsTrueForRealAppenderAfterAdd() {
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender), "Real ListAppender should be reported as attached after addAppender()");
    }

    @Test
    void isAttachedReturnsFalseForRealAppenderBeforeAdd() {
        assertFalse(asyncAppender.isAttached(listAppender), "Real ListAppender should not be reported as attached before addAppender()");
    }

    @Test
    void isAttachedReturnsFalseForRealAppenderAfterDetach() {
        asyncAppender.addAppender(listAppender);
        boolean detached = asyncAppender.detachAppender(listAppender);
        assertTrue(detached, "detachAppender should succeed for the real ListAppender");
        assertFalse(asyncAppender.isAttached(listAppender), "After detaching, the real ListAppender must be reported as not attached");
    }
}
