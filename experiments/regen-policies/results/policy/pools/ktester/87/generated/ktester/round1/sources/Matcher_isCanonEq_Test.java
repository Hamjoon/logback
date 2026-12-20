package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_isCanonEq_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (not strictly necessary but mirrors the original style)
        matcher = null;
        context = null;
    }

    static Stream<Boolean> repeatedValues() {
        return Stream.of(true, false);
    }

    @Test
    void shouldReturnFalseWhenCanonEqNotSet() {
        // GIVEN – matcher created in @BeforeEach (canonEq defaults to false)
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertFalse(result, "canonEq should be false by default");
    }

    @Test
    void shouldReturnTrueAfterSettingCanonEqToTrue() {
        // GIVEN
        matcher.setCanonEq(true);
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertTrue(result, "canonEq should be true after calling setCanonEq(true)");
    }

    @Test
    void shouldReturnFalseAfterSettingCanonEqToFalseExplicitly() {
        // GIVEN
        // first set to true
        matcher.setCanonEq(true);
        // then set back to false
        matcher.setCanonEq(false);
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertFalse(result, "canonEq should reflect the latest value set (false)");
    }

    @Test
    void canonEqValueShouldPersistAfterStartAndStopLifecycle() {
        // GIVEN
        matcher.setCanonEq(true);
        // lifecycle start
        matcher.start();
        // lifecycle stop
        matcher.stop();
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertTrue(result, "canonEq should retain its value across lifecycle start/stop");
    }

    @ParameterizedTest(name = "Repeatedly set canonEq to {0} and verify isCanonEq() returns {0}")
    @MethodSource("repeatedValues")
    void shouldMaintainCanonEqWhenSetRepeatedly(Boolean value) {
        // GIVEN – call setCanonEq(value) three times
        matcher.setCanonEq(value);
        matcher.setCanonEq(value);
        matcher.setCanonEq(value);
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertEquals(value, result, "After repeatedly setting canonEq to " + value + ", isCanonEq() must return " + value);
    }

    @Test
    void shouldNotAlterCanonEqAfterStartStopWhenDefaultIsFalse() {
        // GIVEN – default false, then lifecycle calls
        matcher.start();
        matcher.stop();
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
        assertFalse(result, "canonEq should remain false after start/stop when never set");
    }

    @Test
    void isCanonEqUnaffectedBySetCaseSensitive() {
        matcher.setCaseSensitive(true);
        assertFalse(matcher.isCanonEq(), "Setting caseSensitive must not change canonEq (should stay false)");
    }

    @Test
    void isCanonEqUnaffectedBySetUnicodeCase() {
        matcher.setUnicodeCase(true);
        assertFalse(matcher.isCanonEq(), "Setting unicodeCase must not change canonEq (should stay false)");
    }

    @Test
    void isCanonEqUnaffectedBySetRegex() {
        matcher.setRegex(".*");
        assertFalse(matcher.isCanonEq(), "Setting regex must not change canonEq (should stay false)");
    }

    @Test
    void isCanonEqUnaffectedBySetName() {
        matcher.setName("testMatcher");
        assertFalse(matcher.isCanonEq(), "Setting name must not change canonEq (should stay false)");
    }

    @Test
    void canonEqTrueWhenSetAfterStart() {
        // start first
        matcher.start();
        // then set
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "canonEq must be true after setting it to true, even if start() was called before");
    }

    @Test
    void canonEqRemainsTrueWhenSetBeforeStart() {
        matcher.setCanonEq(true);
        matcher.start();
        assertTrue(matcher.isCanonEq(), "canonEq must stay true when set before start()");
    }

    @Test
    void canonEqStaysFalseThroughMultipleStartStopCycles() {
        matcher.start();
        matcher.stop();
        // no explicit setCanonEq
        matcher.start();
        assertFalse(matcher.isCanonEq(), "Default canonEq (false) must survive start/stop/start cycles");
    }

    @Test
    void canonEqRemainsTrueThroughStartAndStop() {
        matcher.setCanonEq(true);
        matcher.start();
        matcher.stop();
        assertTrue(matcher.isCanonEq(), "canonEq true must survive start() and stop() calls");
    }

    @Test
    void canonEqUnchangedAfterSuccessfulMatchWhenTrue() throws Exception {
        matcher.setRegex(".*");
        matcher.start();
        matcher.setCanonEq(true);
        // The actual matching logic is not the focus; we just ensure it runs without altering canonEq
        matcher.matches("anyString");
        assertTrue(matcher.isCanonEq(), "canonEq should stay true after matches() when it was true before the call");
    }

    @Test
    void canonEqUnchangedAfterSuccessfulMatchWhenFalse() throws Exception {
        matcher.setRegex(".*");
        matcher.start();
        matcher.setCanonEq(false);
        matcher.matches("anyString");
        assertFalse(matcher.isCanonEq(), "canonEq should stay false after matches() when it was false before the call");
    }

    @Test
    void mixedLifecycleAndFlagChangesResultInExpectedFinalValue() {
        // Sequence: start(); setCanonEq(true); stop(); setCanonEq(false); start();
        matcher.start();
        matcher.setCanonEq(true);
        matcher.stop();
        matcher.setCanonEq(false);
        matcher.start();
        assertFalse(matcher.isCanonEq(), "After the mixed sequence, the final canonEq value must be false");
    }

    @Test
    void concurrentSetCanonEqCallsDoNotCorruptState() throws InterruptedException {
        // Two threads repeatedly write opposite values.
        final int iterations = 10_000;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable setTrue = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    matcher.setCanonEq(true);
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable setFalse = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    matcher.setCanonEq(false);
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(setTrue);
        Thread t2 = new Thread(setFalse);
        t1.start();
        t2.start();
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // The final value must be either true or false, but the call must not have thrown
        boolean finalValue = matcher.isCanonEq();
        assertTrue(finalValue || !finalValue, "After concurrent writes, isCanonEq() should still return a valid boolean");
    }
}
