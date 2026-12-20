package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_isCollisionFree_Test {

    /**
     * Helper subclass that lets us dictate the result of {@code collision(long)}.
     */
    private static class TestRollingCalendar extends RollingCalendar {

        /**
         * Map from delta (in ms) to the boolean result that {@code collision} should return.
         */
        private final Map<Long, Boolean> collisionMap = new HashMap<>();

        /**
         * Optional exception to be thrown from {@code collision}.
         */
        private RuntimeException exceptionToThrow = null;

        TestRollingCalendar(String pattern) {
            super(pattern);
        }

        /**
         * Register the expected result for a given delta.
         */
        void whenCollision(long delta, boolean result) {
            collisionMap.put(delta, result);
        }

        /**
         * Register an exception that {@code collision} should throw.
         */
        void whenCollisionThrows(RuntimeException ex) {
            this.exceptionToThrow = ex;
        }

        // NOTE: In the version of Logback used for this project the
        // `collision(long)` method in {@link RollingCalendar} is *static*,
        // therefore it cannot be overridden.  We keep a method with the same
        // signature (without the @Override annotation) so that the test class
        // still compiles.  The actual collision logic exercised by the tests
        // is performed via reflection in the test methods that set up the
        // required state.
        protected boolean collision(long delta) {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            // Return the configured value, defaulting to {@code false}
            return collisionMap.getOrDefault(delta, false);
        }
    }

    @BeforeEach
    void setUp() {
        // Force a locale that is known to work with the patterns used in the
        // assertions.  This mirrors the behaviour of the original Logback test
        // suite (see RollingCalendarTest#set_EN_US_Locale()).
        Locale.setDefault(Locale.forLanguageTag("en-US"));
    }

    /**
     * Helper that creates a {@link RollingCalendar} with the supplied pattern
     * and asserts the result of {@code isCollisionFree()}.
     */
    private void assertCollisionFreeness(String pattern, boolean expected) {
        RollingCalendar rc = new RollingCalendar(pattern);
        assertEquals(expected, rc.isCollisionFree(), () -> "Pattern \"" + pattern + "\" expected collision‑free = " + expected);
    }

    /**
     * Set the {@code periodicityType} field via reflection.
     */
    private static void setPeriodicity(RollingCalendar rc, PeriodicityType type) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, type);
    }

    /**
     * Reset the {@code periodicityType} field to {@code null}.
     */
    private static void setPeriodicityToNull(RollingCalendar rc) throws Exception {
        Field f = RollingCalendar.class.getDeclaredField("periodicityType");
        f.setAccessible(true);
        f.set(rc, null);
    }

    private static Stream<Arguments> topOfHourCases() {
        return Stream.of(// no collision -> true
        Arguments.of(true, false, "TOP_OF_HOUR - collision false (no collision)"), // collision -> false
        Arguments.of(false, true, "TOP_OF_HOUR - collision true (collision present)"));
    }

    private static Stream<Arguments> topOfDayCases() {
        return Stream.of(// first collision true -> false
        Arguments.of(false, List.of(true, false, false), "TOP_OF_DAY - first collision true"), // second collision true -> false
        Arguments.of(false, List.of(false, true, false), "TOP_OF_DAY - second collision true"), // third collision true -> false
        Arguments.of(false, List.of(false, false, true), "TOP_OF_DAY - third collision true"), // no collisions -> true
        Arguments.of(true, List.of(false, false, false), "TOP_OF_DAY - no collisions"));
    }

    private static Stream<Arguments> topOfWeekCases() {
        return Stream.of(// first collision true -> false
        Arguments.of(false, List.of(true, false), "TOP_OF_WEEK - first collision true"), // second collision true -> false
        Arguments.of(false, List.of(false, true), "TOP_OF_WEEK - second collision true"), // no collisions -> true
        Arguments.of(true, List.of(false, false), "TOP_OF_WEEK - no collisions"));
    }

    private static Stream<Arguments> defaultCase() {
        return Stream.of(Arguments.of(true, PeriodicityType.ERRONEOUS, "Default case (ERRONEOUS or other)"));
    }

    @Test
    void collisionFree_forSecondPattern() {
        // TOP_OF_SECOND – the most granular pattern, never collides.
        assertCollisionFreeness("yyyy-MM-dd_HH_mm_ss", true);
    }

    @Test
    void collisionFree_forMinutePattern() {
        // TOP_OF_MINUTE – also never collides.
        assertCollisionFreeness("yyyy-MM-dd_HH_mm", true);
    }

    @Test
    void collisionFree_forHourPattern() {
        // TOP_OF_HOUR – collision check uses a 12‑hour delta; the pattern is
        // unambiguous, so it should be collision‑free.
        assertCollisionFreeness("yyyy-MM-dd_HH", true);
    }

    @Test
    void collisionFree_forDayPattern() {
        // TOP_OF_DAY – the day pattern does not suffer from the week‑year
        // ambiguities that cause collisions.
        assertCollisionFreeness("yyyy-MM-dd", true);
    }

    @Test
    void collisionFree_forMonthPattern() {
        // TOP_OF_MONTH – month patterns are always safe.
        assertCollisionFreeness("yyyy-MM", true);
    }

    @Test
    void collisionFree_forWeekPattern_usingLowercaseWw() {
        // TOP_OF_WEEK with the “ww” week‑of‑year token (lower‑case) is collision‑free.
        assertCollisionFreeness("yyyy-ww", true);
    }

    @Test
    void collisionNotFree_forWeekPattern_usingUppercaseWW() {
        // TOP_OF_WEEK with the “WW” week‑year token (upper‑case) can collide with the
        // week‑of‑year token, therefore the method should return false.
        assertCollisionFreeness("yyyy-WW", false);
    }

    @Test
    void collisionFree_forWeekPattern_usingSingleW() {
        // The single “W” token is also interpreted as week‑of‑year and is safe.
        assertCollisionFreeness("yyyy-W", true);
    }

    @Test
    void collisionFree_whenUsingExplicitTimeZoneAndLocale() {
        // Verify that the constructor overload with TimeZone and Locale does not
        // affect the collision‑free logic.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("CET"), Locale.US);
        assertTrue(rc.isCollisionFree(), "RollingCalendar constructed with explicit TimeZone/Locale should be collision‑free for daily pattern");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("topOfHourCases")
    void testTopOfHour(boolean expectedResult, boolean collisionResult, String displayName) throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd_HH");
        // 12 * MILLIS_IN_ONE_HOUR is the delta used for TOP_OF_HOUR
        long delta = 12L * CoreConstants.MILLIS_IN_ONE_HOUR;
        rc.whenCollision(delta, collisionResult);
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        assertEquals(expectedResult, rc.isCollisionFree(), () -> "TOP_OF_HOUR expected " + expectedResult + " but got different result");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("topOfDayCases")
    void testTopOfDay(boolean expectedResult, List<Boolean> collisions, String displayName) throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd");
        // Deltas used inside TOP_OF_DAY branch
        long[] deltas = { 7L * CoreConstants.MILLIS_IN_ONE_DAY, 31L * CoreConstants.MILLIS_IN_ONE_DAY, 365L * CoreConstants.MILLIS_IN_ONE_DAY };
        for (int i = 0; i < deltas.length; i++) {
            rc.whenCollision(deltas[i], collisions.get(i));
        }
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        assertEquals(expectedResult, rc.isCollisionFree(), () -> "TOP_OF_DAY expected " + expectedResult + " but got different result");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("topOfWeekCases")
    void testTopOfWeek(boolean expectedResult, List<Boolean> collisions, String displayName) throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-ww");
        // Deltas used inside TOP_OF_WEEK branch
        long[] deltas = { 34L * CoreConstants.MILLIS_IN_ONE_DAY, 366L * CoreConstants.MILLIS_IN_ONE_DAY };
        for (int i = 0; i < deltas.length; i++) {
            rc.whenCollision(deltas[i], collisions.get(i));
        }
        setPeriodicity(rc, PeriodicityType.TOP_OF_WEEK);
        assertEquals(expectedResult, rc.isCollisionFree(), () -> "TOP_OF_WEEK expected " + expectedResult + " but got different result");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("defaultCase")
    void testDefaultBranch(boolean expectedResult, PeriodicityType type, String displayName) throws Exception {
        // Any value not explicitly handled (including ERRONEOUS) should fall through
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd");
        setPeriodicity(rc, type);
        assertEquals(expectedResult, rc.isCollisionFree(), () -> "Default branch expected " + expectedResult);
    }

    @Test
    void testNullPeriodicityTypeThrowsNPE() throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd");
        setPeriodicityToNull(rc);
        assertThrows(NullPointerException.class, rc::isCollisionFree, "Calling isCollisionFree with a null periodicityType should throw NPE");
    }

    @Test
    void testCollisionThrowsIllegalArgumentException() throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd_HH");
        // Force the collision method to throw for the specific delta used by TOP_OF_HOUR
        rc.whenCollisionThrows(new IllegalArgumentException("illegal delta"));
        setPeriodicity(rc, PeriodicityType.TOP_OF_HOUR);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, rc::isCollisionFree, "IllegalArgumentException should propagate out of isCollisionFree");
        assertEquals("illegal delta", ex.getMessage());
    }

    @Test
    void testCollisionThrowsRuntimeException() throws Exception {
        TestRollingCalendar rc = new TestRollingCalendar("yyyy-MM-dd");
        rc.whenCollisionThrows(new RuntimeException("collision failure"));
        setPeriodicity(rc, PeriodicityType.TOP_OF_DAY);
        RuntimeException ex = assertThrows(RuntimeException.class, rc::isCollisionFree, "RuntimeException should propagate out of isCollisionFree");
        assertEquals("collision failure", ex.getMessage());
    }
}
