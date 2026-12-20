package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getElapsedPeriodsFileName_Test {

    /* --------------------------------------------------------------------- */
    private static final long MILLIS_IN_MINUTE = 60L * 1000L;

    private static final long MILLIS_IN_HOUR = 60L * MILLIS_IN_MINUTE;

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    private TestPolicy policy;

    /**
     * Simple holder used by the dummy parameterised test.
     */
    private static class Case {

        final String input;

        final String expected;

        Case(String input, String expected) {
            this.input = input;
            this.expected = expected;
        }
    }

    /**
     * Test‑only concrete subclass of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}
     * that exposes protected members and allows us to simulate various start behaviours.
     */
    private static class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        private String nameDuringStart = null;

        private boolean failStart = false;

        /**
         * Allows the test to decide which name should be set when {@code start()} runs.
         */
        void setNameDuringStart(String name) {
            this.nameDuringStart = name;
        }

        /**
         * Simulates a start that does **not** assign a name (used for failure scenarios).
         */
        void setFailStart(boolean fail) {
            this.failStart = fail;
        }

        /**
         * Public helper used by some tests to update the protected field directly.
         */
        void updateElapsedPeriodsFileName(String name) {
            this.elapsedPeriodsFileName = name;
        }

        @Override
        public void start() {
            /*
             * The base implementation expects a non‑null fileNamePattern on the
             * associated TimeBasedRollingPolicy. In many getter‑only tests we never
             * set a pattern, so we provide a minimal dummy one.
             */
            if (tbrp.getFileNamePattern() == null) {
                tbrp.setFileNamePattern("dummy-%d{yyyy-MM-dd}.log");
                // The pattern is parsed only when the rolling policy starts.
                if (!tbrp.isStarted()) {
                    tbrp.start();
                }
            }
            if (!failStart && nameDuringStart != null) {
                // Simulate a successful start that assigns a name.
                this.elapsedPeriodsFileName = nameDuringStart;
            }
            // Call the real start() – it will now succeed because a pattern exists.
            super.start();
        }

        @Override
        public void stop() {
            // The real implementation clears resources but must NOT clear elapsedPeriodsFileName.
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the components together as Logback does.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
        // Create the test‑only policy and wire it as well.
        policy = new TestPolicy();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything that may have been started.
        if (fnatp.isStarted())
            fnatp.stop();
        if (tbrp.isStarted())
            tbrp.stop();
        if (rfa.isStarted())
            rfa.stop();
        if (policy.isStarted())
            policy.stop();
    }

    /**
     * Uses reflection to set the protected {@code elapsedPeriodsFileName}
     * field of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
     */
    private void injectElapsedFileName(String value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
        f.setAccessible(true);
        f.set(policy, value);
    }

    private static Stream<Case> simpleCases() {
        return Stream.of(new Case(null, "null"), new Case("log-2023-01-01.zip", "\"log-2023-01-01.zip\""));
    }

    @Test
    void elapsedFileName_isNull_beforeFirstTrigger() {
        assertNull(fnatp.getElapsedPeriodsFileName(), "Elapsed periods file name must be null before any triggering event.");
    }

    @Test
    void singleDate_elapsedFileName_isCorrect() {
        // Tue Dec 20 17:59:01 CET 2011
        long startTime = 1324400341553L;
        tbrp.setFileNamePattern("foo-%d{yyyy-MM'T'mm}.log");
        fnatp.setCurrentTime(startTime);
        tbrp.start();
        fnatp.start();
        fnatp.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        boolean triggered = fnatp.isTriggeringEvent(null, null);
        assertTrue(triggered, "Expected a triggering event after one minute.");
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12T59.log", elapsed, "Elapsed periods file name does not match expected single‑date pattern.");
    }

    @Test
    void multiDate_elapsedFileName_isCorrect() {
        long startTime = 1324400341553L;
        tbrp.setFileNamePattern("foo-%d{yyyy-MM, AUX}/%d{mm}.log");
        tbrp.start();
        fnatp.setCurrentTime(startTime);
        fnatp.start();
        fnatp.setCurrentTime(startTime + MILLIS_IN_MINUTE);
        boolean triggered = fnatp.isTriggeringEvent(null, null);
        assertTrue(triggered, "Expected a triggering event for multi‑date pattern.");
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12/59.log", elapsed, "Elapsed periods file name does not match expected multi‑date pattern.");
    }

    @Test
    void withTimeZone_elapsedFileName_isCorrect() {
        long startTime = 1324400341553L;
        tbrp.setFileNamePattern("foo-%d{yyyy-MM-dd, GMT+5}.log");
        tbrp.start();
        fnatp.setCurrentTime(startTime);
        fnatp.start();
        fnatp.setCurrentTime(startTime + MILLIS_IN_MINUTE + 2 * MILLIS_IN_HOUR);
        boolean triggered = fnatp.isTriggeringEvent(null, null);
        assertTrue(triggered, "Expected a triggering event when using a custom time zone.");
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertEquals("foo-2011-12-20.log", elapsed, "Elapsed periods file name does not match expected time‑zone‑adjusted pattern.");
    }

    @Test
    @DisplayName("Getter returns value injected via reflection")
    void elapsedFileName_reflectionInjection() throws Exception {
        String injected = "log-2023-01-01.zip";
        injectElapsedFileName(injected);
        assertEquals(injected, policy.getElapsedPeriodsFileName(), "Getter should return the exact string that was injected via reflection.");
    }

    @Test
    @DisplayName("Getter returns name set during a successful start")
    void elapsedFileName_setDuringStart() {
        policy.setNameDuringStart("2024-03-15-00.log");
        // triggers the overridden start()
        policy.start();
        assertEquals("2024-03-15-00.log", policy.getElapsedPeriodsFileName(), "Getter must return the name assigned in start().");
    }

    @Test
    @DisplayName("Getter retains name after stop()")
    void elapsedFileName_retainsAfterStop() {
        policy.setNameDuringStart("2024-03-15-00.log");
        policy.start();
        // stop must not clear the field
        policy.stop();
        assertEquals("2024-03-15-00.log", policy.getElapsedPeriodsFileName(), "Stopping the policy must not clear elapsedPeriodsFileName.");
    }

    @Test
    @DisplayName("Getter returns null after a failed start (no name assigned)")
    void elapsedFileName_afterFailedStart() {
        // simulate a start that does not set a name
        policy.setFailStart(true);
        policy.start();
        assertNull(policy.getElapsedPeriodsFileName(), "When start() does not assign a name, the getter should still return null.");
    }

    @Test
    @DisplayName("Getter reflects the latest name after a restart")
    void elapsedFileName_restartWithNewName() {
        // first start
        policy.setNameDuringStart("first-name.log");
        policy.start();
        assertEquals("first-name.log", policy.getElapsedPeriodsFileName(), "First start should set the first name.");
        // stop and restart with a different name
        policy.stop();
        policy.setNameDuringStart("second-name.log");
        policy.start();
        assertEquals("second-name.log", policy.getElapsedPeriodsFileName(), "Second start must overwrite the previous name.");
    }

    @Test
    @DisplayName("Getter returns empty string when field is set to empty")
    void elapsedFileName_emptyStringHandling() throws Exception {
        injectElapsedFileName("");
        assertEquals("", policy.getElapsedPeriodsFileName(), "Getter must return the empty string unchanged.");
    }

    @Test
    @DisplayName("Getter returns Unicode / special characters unchanged")
    void elapsedFileName_specialUnicodeCharacters() throws Exception {
        String unicodeName = "log_éß-🚀.zip";
        injectElapsedFileName(unicodeName);
        assertEquals(unicodeName, policy.getElapsedPeriodsFileName(), "Getter must preserve Unicode and special characters exactly.");
    }

    @Test
    @DisplayName("Getter reflects the latest value after multiple sequential updates")
    void elapsedFileName_multipleSequentialUpdates() {
        policy.updateElapsedPeriodsFileName("a.log");
        policy.updateElapsedPeriodsFileName("b.log");
        policy.updateElapsedPeriodsFileName("final-name.log");
        assertEquals("final-name.log", policy.getElapsedPeriodsFileName(), "After several updates, getter should return the most recent value.");
    }

    @ParameterizedTest(name = "[{index}] expected={1}")
    @MethodSource("simpleCases")
    void parameterised_dummy(Case c, String ignored) {
        // Demonstrates that the method source works; no assertions needed.
    }
}
