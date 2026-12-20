package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Matcher_stop_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – helps the garbage collector and isolates tests
        matcher = null;
        context = null;
    }

    @Test
    void stopShouldResetStartedFlag() {
        // given – a matcher that has been started
        // any non‑null regex so that start() succeeds
        matcher.setRegex(".*");
        matcher.start();
        // precondition – matcher reports it is started
        assertTrue(matcher.isStarted(), "Matcher should be started after start()");
        // when – stop() is invoked
        matcher.stop();
        // then – matcher reports it is no longer started
        assertFalse(matcher.isStarted(), "Matcher should not be started after stop()");
    }

    /* --------------------------------------------------------------
     * stop() called on a matcher that has never been started
     * -------------------------------------------------------------- */
    @Test
    void stopWithoutPriorStartLeavesStartedFlagFalse() {
        // when – stop() is invoked on a fresh matcher
        matcher.stop();
        // then – matcher should still report not started and no exception is thrown
        assertFalse(matcher.isStarted(), "Matcher should remain not started after stop() without prior start()");
    }

    /* --------------------------------------------------------------
     * stop() is idempotent – multiple invocations keep the flag false
     * -------------------------------------------------------------- */
    @Test
    void stopIsIdempotentWhenCalledTwice() {
        // given – matcher is started and then stopped once
        matcher.setRegex(".+");
        matcher.start();
        matcher.stop();
        // when – stop() is called a second time
        matcher.stop();
        // then – matcher stays not started
        assertFalse(matcher.isStarted(), "Matcher should stay not started after consecutive stop() calls");
    }

    /* --------------------------------------------------------------
     * stop() does not modify name or regex
     * -------------------------------------------------------------- */
    @Test
    void stopDoesNotAlterNameOrRegex() {
        // given – set explicit name and regex, then start
        matcher.setName("myMatcher");
        matcher.setRegex("\\d+");
        matcher.start();
        // when – stop() is invoked
        matcher.stop();
        // then – name and regex are unchanged
        assertEquals("myMatcher", matcher.getName(), "Name should be preserved after stop()");
        assertEquals("\\d+", matcher.getRegex(), "Regex should be preserved after stop()");
    }

    /* --------------------------------------------------------------
     * Matcher can be restarted after a stop()
     * -------------------------------------------------------------- */
    @Test
    void matcherCanBeRestartedAfterStop() {
        matcher.setRegex("a*");
        matcher.start();
        matcher.stop();
        // start again
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after start() following a stop()");
    }

    /* --------------------------------------------------------------
     * Properties can be changed after stop()
     * -------------------------------------------------------------- */
    @Test
    void propertiesCanBeModifiedAfterStop() {
        matcher.setRegex("foo");
        matcher.start();
        matcher.stop();
        // modify mutable properties
        matcher.setName("newName");
        matcher.setRegex("bar");
        assertEquals("newName", matcher.getName(), "Name should reflect the new value after stop()");
        assertEquals("bar", matcher.getRegex(), "Regex should reflect the new value after stop()");
        // lifecycle flag must still be false
        assertFalse(matcher.isStarted(), "Matcher should remain not started after property changes");
    }

    /* --------------------------------------------------------------
     * Sequence start‑stop‑start‑stop ends with not started
     * -------------------------------------------------------------- */
    @Test
    void startStopStartStopResultsInNotStarted() {
        matcher.setRegex(".*");
        matcher.start();
        matcher.stop();
        matcher.start();
        matcher.stop();
        assertFalse(matcher.isStarted(), "Final state after start‑stop‑start‑stop should be not started");
    }

    /* --------------------------------------------------------------
     * Case‑sensitivity flag is unaffected by stop()
     * -------------------------------------------------------------- */
    @Test
    void caseSensitiveFlagRetainsValueAfterStop() {
        matcher.setCaseSensitive(false);
        matcher.setRegex("abc");
        matcher.start();
        matcher.stop();
        assertFalse(matcher.isCaseSensitive(), "isCaseSensitive() should retain the value set before start/stop");
    }

    /* --------------------------------------------------------------
     * Unicode‑case flag is unaffected by stop()
     * -------------------------------------------------------------- */
    @Test
    void unicodeCaseFlagRetainsValueAfterStop() {
        matcher.setUnicodeCase(true);
        matcher.setRegex("abc");
        matcher.start();
        matcher.stop();
        assertTrue(matcher.isUnicodeCase(), "isUnicodeCase() should retain the value set before start/stop");
    }
}