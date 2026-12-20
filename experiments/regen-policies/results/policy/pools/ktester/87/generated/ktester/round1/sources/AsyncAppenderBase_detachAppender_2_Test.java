package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AsyncAppenderBase_detachAppender_2_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender1;

    private ListAppender<Integer> listAppender2;

    private OnConsoleStatusListener statusListener;

    @BeforeAll
    static void setupBeforeAll() {
        // Global context shared by all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the async appender and its collaborators
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // start is not required for detach, but ensures a clean state
        asyncAppender.start();
        listAppender1 = new ListAppender<>();
        listAppender1.setContext(context);
        listAppender1.setName("first-appender");
        listAppender1.start();
        listAppender2 = new ListAppender<>();
        listAppender2.setContext(context);
        listAppender2.setName("second-appender");
        listAppender2.start();
        // Optional status listener to surface any internal errors during the test run
        statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything that might have been started
        if (asyncAppender != null && asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        if (listAppender1 != null && listAppender1.isStarted()) {
            listAppender1.stop();
        }
        if (listAppender2 != null && listAppender2.isStarted()) {
            listAppender2.stop();
        }
        if (statusListener != null && statusListener.isStarted()) {
            statusListener.stop();
        }
        // Clear status manager to avoid cross‑test contamination
        context.getStatusManager().clear();
    }

    private static Stream<Arguments> nameVariationsProvider() {
        return Stream.of(Arguments.of(null, false, "null name"), Arguments.of("", false, "empty string name"), Arguments.of("unknown-appender", false, "non‑existent name"));
    }

    @Test
    void detachExistingAppenderReturnsTrueAndRemovesAppender() {
        // given
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1), "Appender should be attached before detach");
        // when
        boolean result = asyncAppender.detachAppender("first-appender");
        // then
        assertTrue(result, "detachAppender should return true for an existing appender");
        assertFalse(asyncAppender.isAttached(listAppender1), "Appender should no longer be attached");
        assertNull(asyncAppender.getAppender("first-appender"), "getAppender should return null after detach");
    }

    @Test
    void detachNonExistingAppenderReturnsFalseAndLeavesStateUnchanged() {
        // given
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1), "Appender should be attached before detach");
        // when
        boolean result = asyncAppender.detachAppender("nonexistent");
        // then
        assertFalse(result, "detachAppender should return false when the name is not found");
        assertTrue(asyncAppender.isAttached(listAppender1), "Existing appender should remain attached");
        assertEquals(listAppender1, asyncAppender.getAppender("first-appender"));
    }

    @Test
    void detachOneOfMultipleAppendersOnlyRemovesTarget() {
        // given
        asyncAppender.addAppender(listAppender1);
        asyncAppender.addAppender(listAppender2);
        assertTrue(asyncAppender.isAttached(listAppender1));
        assertTrue(asyncAppender.isAttached(listAppender2));
        // when
        boolean result = asyncAppender.detachAppender("second-appender");
        // then
        assertTrue(result, "detachAppender should return true for the existing second appender");
        assertTrue(asyncAppender.isAttached(listAppender1), "First appender should still be attached");
        assertFalse(asyncAppender.isAttached(listAppender2), "Second appender should be detached");
        assertNull(asyncAppender.getAppender("second-appender"));
        assertNotNull(asyncAppender.getAppender("first-appender"));
    }

    @Test
    void detachAppenderDoesNotThrowWhenNoAppendersPresent() {
        // given: asyncAppender has no appenders attached
        // when / then
        assertDoesNotThrow(() -> {
            boolean result = asyncAppender.detachAppender("anyName");
            assertFalse(result, "Result should be false when no appenders are present");
        });
    }

    @Test
    void detachWithNullNameReturnsFalseAndDoesNotThrow() {
        // given
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1));
        // when / then
        assertDoesNotThrow(() -> {
            // Cast null to String to resolve the overload ambiguity
            boolean result = asyncAppender.detachAppender((String) null);
            assertFalse(result, "Detaching with null name should return false");
        });
        // state must stay unchanged
        assertTrue(asyncAppender.isAttached(listAppender1));
    }

    @Test
    void detachWithEmptyStringNameReturnsFalse() {
        // given
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1));
        // when
        boolean result = asyncAppender.detachAppender("");
        // then
        assertFalse(result, "Empty string name should be treated as not‑found");
        assertTrue(asyncAppender.isAttached(listAppender1));
    }

    @Test
    void detachWithCaseMismatchReturnsFalse() {
        // given an appender whose name differs only by case
        ListAppender<Integer> caseAppender = new ListAppender<>();
        caseAppender.setContext(context);
        caseAppender.setName("appender-case");
        caseAppender.start();
        asyncAppender.addAppender(caseAppender);
        assertTrue(asyncAppender.isAttached(caseAppender));
        // when
        boolean result = asyncAppender.detachAppender("APPENDER-CASE");
        // then
        assertFalse(result, "Names are case‑sensitive, detach should return false");
        assertTrue(asyncAppender.isAttached(caseAppender));
    }

    @Test
    void detachAfterAsyncAppenderStoppedStillWorks() {
        // given
        ListAppender<Integer> stoppable = new ListAppender<>();
        stoppable.setContext(context);
        stoppable.setName("stoppable-appender");
        stoppable.start();
        asyncAppender.addAppender(stoppable);
        assertTrue(asyncAppender.isAttached(stoppable));
        // stop the AsyncAppenderBase
        asyncAppender.stop();
        assertFalse(asyncAppender.isStarted());
        // when
        boolean result = asyncAppender.detachAppender("stoppable-appender");
        // then
        assertTrue(result, "Detach should succeed even after AsyncAppenderBase is stopped");
        assertFalse(asyncAppender.isAttached(stoppable));
    }

    @Test
    void detachAfterDetachAndStopAllAppendersReturnsFalse() {
        // given two appenders (only the last one will actually be attached)
        asyncAppender.addAppender(listAppender1);
        asyncAppender.addAppender(listAppender2);
        // when all are detached and stopped
        asyncAppender.detachAndStopAllAppenders();
        // then the internal collection is empty
        assertFalse(asyncAppender.isAttached(listAppender1));
        assertFalse(asyncAppender.isAttached(listAppender2));
        // subsequent detach attempt should return false (nothing to detach)
        boolean result = asyncAppender.detachAppender("first-appender");
        assertFalse(result, "After detachAndStopAllAppenders, further detach should return false");
    }

    @Test
    void detachBeforeAsyncAppenderStartedWorks() {
        // Create a fresh AsyncAppenderBase that is not started
        AsyncAppenderBase<Integer> notStarted = new AsyncAppenderBase<>();
        notStarted.setContext(context);
        // attach an appender before start()
        ListAppender<Integer> preStart = new ListAppender<>();
        preStart.setContext(context);
        preStart.setName("pre-start-appender");
        preStart.start();
        notStarted.addAppender(preStart);
        assertTrue(notStarted.isAttached(preStart));
        // detach before calling start()
        boolean result = notStarted.detachAppender("pre-start-appender");
        assertTrue(result, "Detach should succeed even if AsyncAppenderBase has not been started");
        assertFalse(notStarted.isAttached(preStart));
    }

    @Test
    void detachIdempotenceSecondCallReturnsFalse() {
        // given a single attached appender
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1));
        // first detach succeeds
        boolean firstResult = asyncAppender.detachAppender("first-appender");
        assertTrue(firstResult, "First detach should return true");
        assertFalse(asyncAppender.isAttached(listAppender1));
        // second detach (idempotent) returns false
        boolean secondResult = asyncAppender.detachAppender("first-appender");
        assertFalse(secondResult, "Second detach of the same name should return false");
    }

    @ParameterizedTest(name = "detachAppender(\"{0}\") → expected {1} ({2})")
    @MethodSource("nameVariationsProvider")
    void detachWithVariousInvalidNames(String name, boolean expectedResult, String description) {
        // given an attached appender to ensure the internal map is not empty
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1));
        // when
        boolean result = asyncAppender.detachAppender(name);
        // then
        assertEquals(expectedResult, result, description);
        // state must remain unchanged for the valid attached appender
        assertTrue(asyncAppender.isAttached(listAppender1), "Existing appender should stay attached");
    }

    /**
     * {@link AsyncAppenderBase} is designed to work with a *single* attached appender.
     * Adding a second appender replaces the previously attached one.
     * This test reflects that contract.
     */
    @Test
    void detachOneAppenderWhenSecondReplacesFirst() {
        // given – attach first appender
        asyncAppender.addAppender(listAppender1);
        assertTrue(asyncAppender.isAttached(listAppender1));
        // when – attach a second appender (it replaces the first)
        asyncAppender.addAppender(listAppender2);
        // the first appender is no longer attached
        assertFalse(asyncAppender.isAttached(listAppender1));
        // the second appender is now attached
        assertTrue(asyncAppender.isAttached(listAppender2));
        // then – detach the currently attached (second) appender
        boolean result = asyncAppender.detachAppender("second-appender");
        assertTrue(result, "detachAppender should return true for the existing second appender");
        assertFalse(asyncAppender.isAttached(listAppender2), "Second appender should be detached");
        assertNull(asyncAppender.getAppender("second-appender"));
        assertNull(asyncAppender.getAppender("first-appender"));
    }
}
