package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_stop_Test {

    // shared if needed
    private static Context staticContext;

    private Context context;

    private Matcher matcher;

    @BeforeAll
    static void setupBeforeAll() {
        // No heavy static resources required for this simple test.
        // If a shared Context were needed across tests it could be created here.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh Context for each test to avoid cross‑test contamination.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("matcherUnderTest");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make the test state explicit.
        matcher = null;
        context = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up any static resources.
        staticContext = null;
    }

    static Stream<Integer> stopCountProvider() {
        // test 1, 2 and 3 successive stop() calls
        return Stream.of(1, 2, 3);
    }

    @Test
    void stopShouldResetStartedFlag() {
        // given: matcher is configured and started
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after start()");
        // when: stop is invoked
        matcher.stop();
        // then: matcher reports not started
        assertFalse(matcher.isStarted(), "Matcher should not be started after stop()");
    }

    @Test
    void stopWithoutPriorStartShouldLeaveStartedFlagFalse() {
        // given: matcher has never been started
        assertFalse(matcher.isStarted(), "Matcher should initially be not started");
        // when: stop is invoked directly
        matcher.stop();
        // then: matcher remains not started
        assertFalse(matcher.isStarted(), "Matcher should still be not started after stop() without prior start()");
    }

    /**
     * Verify that calling {@code stop()} repeatedly after a successful start
     * is idempotent – the {@code start} flag stays false and no exception is thrown.
     */
    @Test
    void stopCalledMultipleTimesAfterStart_isIdempotent() {
        matcher.setRegex("\\d+");
        matcher.start();
        assertTrue(matcher.isStarted(), "Pre‑condition: matcher must be started");
        // first stop – should clear flag
        matcher.stop();
        assertFalse(matcher.isStarted(), "After first stop the matcher must not be started");
        // second stop – should be a no‑op
        matcher.stop();
        assertFalse(matcher.isStarted(), "After second stop the matcher must still not be started");
    }

    /**
     * Stop on a matcher that is already stopped (never started or already stopped)
     * must be a harmless no‑op.
     */
    @Test
    void stopWhenAlreadyStopped_isNoOp() {
        // never started case
        assertFalse(matcher.isStarted(), "Matcher should start in stopped state");
        // should not throw
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must remain stopped after stop()");
        // start → stop → stop again
        matcher.setRegex("a*");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher must be started after start()");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must be stopped after first stop()");
        // second stop
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must stay stopped after second stop()");
    }

    /**
     * Setting various properties before a start should not be affected by {@code stop()}.
     */
    @Test
    void stopAfterSettingPropertiesWithoutStart_leavesPropertiesIntact() {
        matcher.setName("myMatcher");
        matcher.setRegex("[a-z]+");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        // No start() call
        assertFalse(matcher.isStarted(), "Matcher must be in stopped state before start");
        // should be a no‑op
        matcher.stop();
        // Verify that all configured properties remain unchanged
        assertEquals("myMatcher", matcher.getName(), "Name must stay untouched");
        assertEquals("[a-z]+", matcher.getRegex(), "Regex must stay untouched");
        assertFalse(matcher.isCaseSensitive(), "Case‑sensitivity flag must stay untouched");
        assertTrue(matcher.isCanonEq(), "CanonEq flag must stay untouched");
        assertTrue(matcher.isUnicodeCase(), "UnicodeCase flag must stay untouched");
        assertFalse(matcher.isStarted(), "Matcher must still be stopped after stop()");
    }

    /**
     * Changing the regex after a successful start must not prevent {@code stop()}
     * from clearing the start flag.
     */
    @Test
    void stopAfterStartAndChangingRegex_clearsStartFlag() {
        matcher.setRegex("\\w+");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher must be started before changing regex");
        // Change regex while still started
        matcher.setRegex("\\d+");
        // The internal compiled pattern may be refreshed on next match, but start flag stays true
        assertTrue(matcher.isStarted(), "Start flag must remain true after regex change");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must be stopped after stop()");
    }

    /**
     * Lifecycle sequence: start → stop → start → stop.
     * Ensures that the matcher can be started again after a stop.
     */
    @Test
    void startStopStartStopSequence_behavesCorrectly() {
        matcher.setRegex(".*");
        // first start
        matcher.start();
        assertTrue(matcher.isStarted(), "First start should set flag");
        matcher.stop();
        assertFalse(matcher.isStarted(), "First stop should clear flag");
        // second start
        matcher.start();
        assertTrue(matcher.isStarted(), "Second start should set flag again");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Second stop should clear flag again");
    }

    /**
     * Verify that {@code stop()} does not modify the matcher name.
     */
    @Test
    void stopDoesNotAlterMatcherName() {
        matcher.setName("uniqueName");
        matcher.setRegex("abc");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher must be started before stop");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must be stopped after stop");
        assertEquals("uniqueName", matcher.getName(), "Matcher name must remain unchanged after stop");
    }

    /**
     * Verify that {@code stop()} does not alter the case‑sensitivity flag.
     */
    @Test
    void stopDoesNotAlterCaseSensitivityFlag() {
        matcher.setCaseSensitive(false);
        matcher.setRegex("XYZ");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher must be started before stop");
        assertFalse(matcher.isCaseSensitive(), "Case‑sensitivity flag must be false before stop");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must be stopped after stop");
        assertFalse(matcher.isCaseSensitive(), "Case‑sensitivity flag must stay false after stop");
    }

    /**
     * When an invalid regex is supplied, {@code start()} should fail to set the
     * started flag.  A subsequent {@code stop()} must be a harmless no‑op.
     */
    @Test
    void stopAfterStartWhenRegexCompilationFails_isHarmless() {
        // Intentionally malformed regex
        matcher.setRegex("[unclosed");
        // start should catch PatternSyntaxException internally
        matcher.start();
        assertFalse(matcher.isStarted(), "Matcher must remain stopped after start with bad regex");
        // stop must not throw and must leave the flag false
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher must still be stopped after stop()");
    }

    /**
     * Repeated calls to {@code stop()} should always leave the matcher in the stopped state.
     *
     * @param stopCount number of successive stop() invocations
     */
    @ParameterizedTest(name = "stop called {0} times after a start")
    @MethodSource("stopCountProvider")
    void repeatedStopCallsRemainStopped(int stopCount) {
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted(), "Pre‑condition: matcher must be started");
        for (int i = 0; i < stopCount; i++) {
            matcher.stop();
            assertFalse(matcher.isStarted(), "After stop #" + (i + 1) + " matcher must be stopped");
        }
    }
}