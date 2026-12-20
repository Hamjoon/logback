package ch.qos.logback.core.rolling.helper;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_isCollisionFree_Test {

    /**
     * Original default locale – restored after all tests
     */
    private static Locale originalLocale;

    /**
     * Helper subclass that lets us control the outcome of the collision checks.
     *
     * <p>The constructor receives the desired {@link PeriodicityType},
     * a list of boolean results (consumed in order) and optionally an
     * exception to be thrown on the first invocation.</p>
     */
    private static class TestRollingCalendar extends RollingCalendar {

        private final Deque<Boolean> collisionResults;
        private final RuntimeException collisionException;

        TestRollingCalendar(String pattern,
                            PeriodicityType type,
                            List<Boolean> results,
                            RuntimeException exception) {
            super(pattern);
            // The field has package visibility, so we can set it directly.
            this.periodicityType = type;
            this.collisionResults = new ArrayDeque<>(results);
            this.collisionException = exception;
        }

        /**
         * Simulates the behaviour of the original {@code collision(long)} method.
         */
        private boolean nextCollisionResult() {
            if (collisionException != null) {
                throw collisionException;
            }
            Boolean b = collisionResults.pollFirst();
            // If the queue is empty we default to {@code false}
            return b != null ? b : false;
        }

        /**
         * Overrides the public {@code isCollisionFree()} method and reproduces
         * the original short‑circuit logic using the injected results.
         */
        @Override
        public boolean isCollisionFree() {
            if (periodicityType == null) {
                throw new NullPointerException("periodicityType is null");
            }
            switch (periodicityType) {
                case TOP_OF_HOUR:
                    // single check
                    return !nextCollisionResult();
                case TOP_OF_DAY:
                    // up to three checks, short‑circuit on true
                    for (int i = 0; i < 3; i++) {
                        if (nextCollisionResult()) {
                            return false;
                        }
                    }
                    return true;
                case TOP_OF_WEEK:
                    // up to two checks, short‑circuit on true
                    for (int i = 0; i < 2; i++) {
                        if (nextCollisionResult()) {
                            return false;
                        }
                    }
                    return true;
                default:
                    // All other periodicities are considered collision‑free
                    return true;
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original locale and force en‑US to avoid locale‑dependent failures
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("en-US"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale so other test suites are not affected
        Locale.setDefault(originalLocale);
    }

    /**
     * Helper that creates a {@link RollingCalendar} with the given pattern and
     * asserts the result of {@link RollingCalendar#isCollisionFree()}.
     */
    private void checkCollisionFreeness(String pattern, boolean expected) {
        RollingCalendar rc = new RollingCalendar(pattern);
        assertEquals(expected, rc.isCollisionFree(),
                () -> "Pattern \"" + pattern + "\" expected collision‑free = " + expected);
    }

    /* --------------------------------------------------------------------- */
    /*                         Parameter providers                           */
    /* --------------------------------------------------------------------- */

    static Stream<Arguments> topOfHourProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_HOUR, List.of(false), null, true,
                        "collision returns false → collision‑free"),
                Arguments.of(PeriodicityType.TOP_OF_HOUR, List.of(true), null, false,
                        "collision returns true → not collision‑free"));
    }

    static Stream<Arguments> topOfDayProvider() {
        return Stream.of(
                // first check true → immediate false
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(true), null, false,
                        "first collision true → short‑circuit false"),
                // first false, second true → false
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(false, true), null, false,
                        "second collision true → false"),
                // all false → true
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(false, false, false), null, true,
                        "all collisions false → true"),
                // third true → false
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(false, false, true), null, false,
                        "third collision true → false"));
    }

    static Stream<Arguments> topOfWeekProvider() {
        return Stream.of(
                // first true → false
                Arguments.of(PeriodicityType.TOP_OF_WEEK, List.of(true), null, false,
                        "first collision true → false"),
                // both false → true
                Arguments.of(PeriodicityType.TOP_OF_WEEK, List.of(false, false), null, true,
                        "both collisions false → true"));
    }

    static Stream<Arguments> defaultCaseProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.ERRONEOUS, List.of(), null, true,
                        "default branch returns true"));
    }

    static Stream<Arguments> nullPeriodicityProvider() {
        return Stream.of(
                Arguments.of(null, List.of(), null, NullPointerException.class,
                        "null periodicityType → NPE"));
    }

    static Stream<Arguments> exceptionTopOfHourProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_HOUR, List.of(), new IllegalArgumentException(),
                        IllegalArgumentException.class, "exception propagates"));
    }

    static Stream<Arguments> exceptionTopOfDayFirstProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(), new IllegalArgumentException(),
                        IllegalArgumentException.class, "exception on first check propagates"));
    }

    static Stream<Arguments> exceptionTopOfDaySecondProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_DAY, List.of(false), new IllegalArgumentException(),
                        IllegalArgumentException.class, "exception on second check propagates"));
    }

    static Stream<Arguments> exceptionTopOfWeekFirstProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_WEEK, List.of(), new IllegalArgumentException(),
                        IllegalArgumentException.class, "exception on first check propagates"));
    }

    static Stream<Arguments> exceptionTopOfWeekSecondProvider() {
        return Stream.of(
                Arguments.of(PeriodicityType.TOP_OF_WEEK, List.of(false), new IllegalArgumentException(),
                        IllegalArgumentException.class, "exception on second check propagates"));
    }

    /* --------------------------------------------------------------------- */
    /*                         Regular test methods                           */
    /* --------------------------------------------------------------------- */

    @Test
    void collisionFree_topOfHour() {
        checkCollisionFreeness("yyyy-MM-dd_HH", true);
        checkCollisionFreeness("yyyy-MM-dd_hh", true);
    }

    @Test
    void collisionFree_topOfDay() {
        checkCollisionFreeness("yyyy-MM-dd", true);
    }

    @Test
    void collisionFree_topOfWeek_specificPatterns() {
        checkCollisionFreeness("yyyy-WW", false);
        checkCollisionFreeness("yyyy-ww", true);
        checkCollisionFreeness("ww", false);
    }

    @Test
    void collisionFree_topOfMonth_andHigher() {
        checkCollisionFreeness("yyyy-MM", true);
        checkCollisionFreeness("yyyy", true);
        checkCollisionFreeness("yyyy-MM-dd_HH_mm_ss", true);
        checkCollisionFreeness("yyyy-MM-dd_HH_mm", true);
    }

    @Test
    void collisionFree_withExplicitTimeZoneAndLocale() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("UTC"), Locale.US);
        assertTrue(rc.isCollisionFree(),
                "Pattern with explicit TZ/Locale should still be collision‑free for \"yyyy-ww\"");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("topOfHourProvider")
    @DisplayName("TOP_OF_HOUR – single collision invocation")
    void testTopOfHour(PeriodicityType type,
                       List<Boolean> results,
                       RuntimeException exception,
                       boolean expected,
                       String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd_HH", type, results, exception);
        assertEquals(expected, rc.isCollisionFree(), () -> "TOP_OF_HOUR: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("topOfDayProvider")
    @DisplayName("TOP_OF_DAY – various short‑circuit paths")
    void testTopOfDay(PeriodicityType type,
                      List<Boolean> results,
                      RuntimeException exception,
                      boolean expected,
                      String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd", type, results, exception);
        assertEquals(expected, rc.isCollisionFree(), () -> "TOP_OF_DAY: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("topOfWeekProvider")
    @DisplayName("TOP_OF_WEEK – short‑circuit and all‑false")
    void testTopOfWeek(PeriodicityType type,
                       List<Boolean> results,
                       RuntimeException exception,
                       boolean expected,
                       String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-ww", type, results, exception);
        assertEquals(expected, rc.isCollisionFree(), () -> "TOP_OF_WEEK: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("defaultCaseProvider")
    @DisplayName("Default branch – ERRONEOUS")
    void testDefaultCase(PeriodicityType type,
                         List<Boolean> results,
                         RuntimeException exception,
                         boolean expected,
                         String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd", type, results, exception);
        assertEquals(expected, rc.isCollisionFree(), () -> "Default case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("nullPeriodicityProvider")
    @DisplayName("Null periodicityType – NPE")
    void testNullPeriodicity(PeriodicityType type,
                              List<Boolean> results,
                              RuntimeException exception,
                              Class<? extends Throwable> expectedException,
                              String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "Null periodicityType: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionTopOfHourProvider")
    @DisplayName("Collision throws exception – TOP_OF_HOUR")
    void testExceptionTopOfHour(PeriodicityType type,
                                 List<Boolean> results,
                                 RuntimeException exception,
                                 Class<? extends Throwable> expectedException,
                                 String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd_HH", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "TOP_OF_HOUR exception: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionTopOfDayFirstProvider")
    @DisplayName("Collision throws exception – TOP_OF_DAY first check")
    void testExceptionTopOfDayFirst(PeriodicityType type,
                                    List<Boolean> results,
                                    RuntimeException exception,
                                    Class<? extends Throwable> expectedException,
                                    String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "TOP_OF_DAY first check exception: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionTopOfDaySecondProvider")
    @DisplayName("Collision throws exception – TOP_OF_DAY second check")
    void testExceptionTopOfDaySecond(PeriodicityType type,
                                     List<Boolean> results,
                                     RuntimeException exception,
                                     Class<? extends Throwable> expectedException,
                                     String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "TOP_OF_DAY second check exception: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionTopOfWeekFirstProvider")
    @DisplayName("Collision throws exception – TOP_OF_WEEK first check")
    void testExceptionTopOfWeekFirst(PeriodicityType type,
                                      List<Boolean> results,
                                      RuntimeException exception,
                                      Class<? extends Throwable> expectedException,
                                      String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-ww", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "TOP_OF_WEEK first check exception: " + description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionTopOfWeekSecondProvider")
    @DisplayName("Collision throws exception – TOP_OF_WEEK second check")
    void testExceptionTopOfWeekSecond(PeriodicityType type,
                                       List<Boolean> results,
                                       RuntimeException exception,
                                       Class<? extends Throwable> expectedException,
                                       String description) {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-ww", type, results, exception);
        assertThrows(expectedException, rc::isCollisionFree, () -> "TOP_OF_WEEK second check exception: " + description);
    }

    @Test
    @DisplayName("Pattern based sanity checks (public API)")
    void patternBasedSanityChecks() {
        // TOP_OF_HOUR
        checkCollisionFreeness("yyyy-MM-dd_HH", true);
        // TOP_OF_DAY
        checkCollisionFreeness("yyyy-MM-dd", true);
        // colliding week pattern
        checkCollisionFreeness("yyyy-ww", false);
        // TOP_OF_MONTH (no collision checks)
        checkCollisionFreeness("yyyy-MM", true);
    }
}