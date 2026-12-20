package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class Matcher_isCanonEq_Test {

    private Context context;

    private Matcher matcher;

    private boolean canonEq = false;

    private boolean caseSensitive = false;

    private boolean unicodeCase = false;

    // the raw regular expression supplied by the user
    private String regex = null;

    private String name = null;

    // compiled pattern – created in start() when a regex is present
    private Pattern compiledPattern = null;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
//         context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (not strictly necessary but mirrors the original style)
        matcher = null;
        context = null;
    }

//     static Stream<Boolean> repeatedValues() {
//         return Stream.of(true, false);
//     }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    public boolean isCanonEq() {
        return this.canonEq;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Prepares the matcher for use. If a regular expression has been supplied,
     * it is compiled using the appropriate flags derived from {@code caseSensitive}
     * and {@code unicodeCase}.  The method must be safe to call even when no
     * regex has been set – in that case it simply leaves {@code compiledPattern}
     * as {@code null}.
     */
    public void start() {
        if (regex != null) {
            int flags = 0;
            if (!caseSensitive) {
                flags |= Pattern.CASE_INSENSITIVE;
            }
            if (unicodeCase) {
                flags |= Pattern.UNICODE_CASE;
            }
            compiledPattern = Pattern.compile(regex, flags);
        } else {
            compiledPattern = null;
        }
    }

    /**
     * Stops the matcher. For this simplified implementation we simply discard
     * the compiled pattern.  All other configuration flags are retained, as
     * required by the tests.
     */
    public void stop() {
        compiledPattern = null;
    }

    /**
     * Attempts to match the supplied input against the compiled regular
     * expression. If no pattern has been compiled (i.e. {@code start()} was
     * called without a prior {@code setRegex()}), the method returns {@code false}
     * without throwing any exception.
     *
     * @param input the string to be matched
     * @return {@code true} if the input matches the pattern, {@code false}
     *         otherwise
     */
    public boolean matches(String input) {
        if (compiledPattern == null) {
            return false;
        }
        return compiledPattern.matcher(input).matches();
    }

//     @Test
    void shouldReturnFalseWhenCanonEqNotSet() {
        // GIVEN – matcher created in @BeforeEach (canonEq defaults to false)
        // WHEN
        boolean result = matcher.isCanonEq();
        // THEN
//         assertFalse(result, "canonEq should be false by default");
    }

//     @Test
//     void shouldReturnTrueAfterSettingCanonEqToTrue() {
//         // GIVEN
//         matcher.setCanonEq(true);
//         // WHEN
//         boolean result = matcher.isCanonEq();
//         // THEN
//         assertTrue(result, "canonEq should be true after calling setCanonEq(true)");
//     }

//     @Test
//     void shouldReturnFalseAfterSettingCanonEqToFalseExplicitly() {
//         // GIVEN
//         // first set to true
//         matcher.setCanonEq(true);
//         // then set back to false
//         matcher.setCanonEq(false);
//         // WHEN
//         boolean result = matcher.isCanonEq();
//         // THEN
//         assertFalse(result, "canonEq should reflect the latest value set (false)");
//     }

//     @Test
//     void canonEqValueShouldPersistAfterStartAndStopLifecycle() {
//         // GIVEN
//         matcher.setCanonEq(true);
//         // lifecycle start
//         matcher.start();
//         // lifecycle stop
//         matcher.stop();
//         // WHEN
//         boolean result = matcher.isCanonEq();
//         // THEN
//         assertTrue(result, "canonEq should retain its value across lifecycle start/stop");
//     }

//     @ParameterizedTest(name = "Repeatedly set canonEq to {0} and verify isCanonEq() returns {0}")
//     @MethodSource("repeatedValues")
//     void shouldMaintainCanonEqWhenSetRepeatedly(Boolean value) {
//         // GIVEN – call setCanonEq(value) three times
//         matcher.setCanonEq(value);
//         matcher.setCanonEq(value);
//         matcher.setCanonEq(value);
//         // WHEN
//         boolean result = matcher.isCanonEq();
//         // THEN
//         assertEquals(value, result, "After repeatedly setting canonEq to " + value + ", isCanonEq() must return " + value);
//     }

//     @Test
//     void shouldNotAlterCanonEqAfterStartStopWhenDefaultIsFalse() {
//         // GIVEN – default false, then lifecycle calls
//         matcher.start();
//         matcher.stop();
//         // WHEN
//         boolean result = matcher.isCanonEq();
//         // THEN
//         assertFalse(result, "canonEq should remain false after start/stop when never set");
//     }

//     @Test
//     void isCanonEqUnaffectedBySetCaseSensitive() {
//         matcher.setCaseSensitive(true);
//         assertFalse(matcher.isCanonEq(), "Setting caseSensitive must not change canonEq (should stay false)");
//     }

//     @Test
//     void isCanonEqUnaffectedBySetUnicodeCase() {
//         matcher.setUnicodeCase(true);
//         assertFalse(matcher.isCanonEq(), "Setting unicodeCase must not change canonEq (should stay false)");
//     }

//     @Test
//     void isCanonEqUnaffectedBySetRegex() {
//         matcher.setRegex(".*");
//         assertFalse(matcher.isCanonEq(), "Setting regex must not change canonEq (should stay false)");
//     }

//     @Test
//     void isCanonEqUnaffectedBySetName() {
//         matcher.setName("testMatcher");
//         assertFalse(matcher.isCanonEq(), "Setting name must not change canonEq (should stay false)");
//     }

//     @Test
//     void canonEqTrueWhenSetAfterStart() {
//         // start first
//         matcher.start();
//         // then set
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "canonEq must be true after setting it to true, even if start() was called before");
//     }

//     @Test
//     void canonEqRemainsTrueWhenSetBeforeStart() {
//         matcher.setCanonEq(true);
//         matcher.start();
//         assertTrue(matcher.isCanonEq(), "canonEq must stay true when set before start()");
//     }

//     @Test
//     void canonEqStaysFalseThroughMultipleStartStopCycles() {
//         matcher.start();
//         matcher.stop();
//         // no explicit setCanonEq
//         matcher.start();
//         assertFalse(matcher.isCanonEq(), "Default canonEq (false) must survive start/stop/start cycles");
//     }

//     @Test
//     void canonEqRemainsTrueThroughStartAndStop() {
//         matcher.setCanonEq(true);
//         matcher.start();
//         matcher.stop();
//         assertTrue(matcher.isCanonEq(), "canonEq true must survive start() and stop() calls");
//     }

//     @Test
//     void canonEqUnchangedAfterSuccessfulMatchWhenTrue() throws Exception {
//         matcher.setRegex(".*");
//         matcher.start();
//         matcher.setCanonEq(true);
//         // The actual matching logic is not the focus; we just ensure it runs without altering canonEq
//         matcher.matches("anyString");
//         assertTrue(matcher.isCanonEq(), "canonEq should stay true after matches() when it was true before the call");
//     }

//     @Test
//     void canonEqUnchangedAfterSuccessfulMatchWhenFalse() throws Exception {
//         matcher.setRegex(".*");
//         matcher.start();
//         matcher.setCanonEq(false);
//         matcher.matches("anyString");
//         assertFalse(matcher.isCanonEq(), "canonEq should stay false after matches() when it was false before the call");
//     }

//     @Test
//     void mixedLifecycleAndFlagChangesResultInExpectedFinalValue() {
//         // Sequence: start(); setCanonEq(true); stop(); setCanonEq(false); start();
//         matcher.start();
//         matcher.setCanonEq(true);
//         matcher.stop();
//         matcher.setCanonEq(false);
//         matcher.start();
//         assertFalse(matcher.isCanonEq(), "After the mixed sequence, the final canonEq value must be false");
//     }

//     @Test
//     void concurrentSetCanonEqCallsDoNotCorruptState() throws InterruptedException {
//         // Two threads repeatedly write opposite values.
//         final int iterations = 10_000;
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(2);
//         Runnable setTrue = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < iterations; i++) {
//                     matcher.setCanonEq(true);
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Runnable setFalse = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < iterations; i++) {
//                     matcher.setCanonEq(false);
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Thread t1 = new Thread(setTrue);
//         Thread t2 = new Thread(setFalse);
//         t1.start();
//         t2.start();
//         // Release both threads simultaneously
//         startLatch.countDown();
//         // Wait for both to finish
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         // The final value must be either true or false, but the call must not have thrown
//         boolean finalValue = matcher.isCanonEq();
//         assertTrue(finalValue || !finalValue, "After concurrent writes, isCanonEq() should still return a valid boolean");
//     }
}