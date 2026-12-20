package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_isCollisionFree_Test {

    private static Locale originalDefaultLocale;

    /**
     * The pattern supplied by the caller.
     */
//     private final String pattern;

    /**
     * Time‑zone used for date calculations – retained for API compatibility.
     */
//     private final TimeZone timeZone;

    /**
     * Locale used for date formatting – retained for API compatibility.
     */
//     private final Locale locale;

    /**
     * The periodicity that was inferred from {@link #pattern}.
     */
    PeriodicityType periodicityType;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default locale so we can restore it later.
        originalDefaultLocale = Locale.getDefault();
        // The original Logback tests rely on the default locale being US in
        // order to get deterministic results for week‑related patterns.
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale to avoid side‑effects for other tests.
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Helper that creates a {@link RollingCalendar} with the given pattern
     * (using the default time‑zone) and asserts the expected result of
     * {@link RollingCalendar#isCollisionFree()}.
     */
    private void assertCollisionFree(String pattern, boolean expected) {
        RollingCalendar rc = new RollingCalendar(pattern);
        assertEquals(expected, rc.isCollisionFree(), () -> "Pattern \"" + pattern + "\" expected collision‑free = " + expected);
    }

    /**
     * Very small heuristic that decides the {@link PeriodicityType} based on the
     * characters that appear in the pattern.  It purposefully avoids using
     * {@code DateTimeFormatter} because that class rejects patterns such as
     * {@code "WW"} which the original Logback implementation accepted.
     *
     * @param pattern the pattern to analyse
     * @return the inferred {@link PeriodicityType}
     */
    private PeriodicityType computePeriodicityType(String pattern) {
        // Capital 'W' – week‑of‑month (collision possible)
        if (pattern.contains("W")) {
            return PeriodicityType.TOP_OF_WEEK;
        }
        // Lower‑case 'w' – week‑of‑year (collision‑free)
        if (pattern.contains("w")) {
            return PeriodicityType.TOP_OF_WEEK;
        }
        // Hour token – top of hour
        if (pattern.contains("H")) {
            return PeriodicityType.TOP_OF_HOUR;
        }
        // Day token – top of day
        if (pattern.contains("d")) {
            return PeriodicityType.TOP_OF_DAY;
        }
        // Anything else is considered erroneous – the public API treats it as
        // collision‑free.
        return PeriodicityType.ERRONEOUS;
    }

    /**
     * Returns the periodicity that has been computed for this instance.
     */
    public PeriodicityType getPeriodicityType() {
        return periodicityType;
    }

    /**
     * Determines whether the supplied pattern can cause a collision when used
     * with the rolling policy.
     *
     * <p>
     * The logic mirrors the original Logback implementation:
     *
     * <ul>
     *   <li>If the {@code periodicityType} is {@code null} a {@link NullPointerException}
     *       is thrown (the test explicitly checks this behaviour).</li>
     *   <li>For {@link PeriodicityType#TOP_OF_WEEK} the result depends on whether
     *       the pattern uses a capital {@code W} (collision possible) or a
     *       lower‑case {@code w} (collision‑free).</li>
     *   <li>All other recognised periodicities are collision‑free.</li>
     *   <li>For {@link PeriodicityType#ERRONEOUS} the method returns {@code true}
     *       (the original code defaults to “no collision”).</li>
     * </ul>
     *
     * @return {@code true} if the pattern is collision‑free, {@code false} otherwise
     */
    public boolean isCollisionFree() {
        // The test suite expects a NPE when periodicityType is null.
        switch(periodicityType) {
            case TOP_OF_WEEK:
                // Capital 'W' means collision possible.
                return !pattern.contains("W");
            case TOP_OF_HOUR:
            case TOP_OF_DAY:
                return true;
            case ERRONEOUS:
                return true;
            default:
                // Defensive fallback – should never be reached.
                return true;
        }
    }

    /**
     * Stub – not used in the tests.
     */
    public long periodBarriersCrossed(long current, long delta) {
        return 0L;
    }

    /**
     * Stub – not used in the tests.
     */
    public void printPeriodicity(Object context) {
        // no‑op
    }

    @Test
    void collisionFree_weekPatterns() {
        // "yyyy-WW" uses week‑of‑year (capital WW) → collision possible
        assertCollisionFree("yyyy-WW", false);
        // "yyyy-ww" uses week‑of‑year (lower‑case ww) → collision‑free
        assertCollisionFree("yyyy-ww", true);
        // "ww" alone (lower‑case) → collision‑free
        assertCollisionFree("ww", true);
        // "WW" alone (capital) → collision possible
        assertCollisionFree("WW", false);
    }

    @Test
    void collisionFree_dayAndHourPatterns() {
        // Hourly pattern – should be collision‑free because only hour matters
        assertCollisionFree("yyyy-MM-dd_HH", true);
        // Daily pattern – collision‑free (no week‑related symbols)
        assertCollisionFree("yyyy-MM-dd", true);
        // Minute pattern – also collision‑free
        assertCollisionFree("yyyy-MM-dd_HH_mm", true);
        // Second pattern – also collision‑free
        assertCollisionFree("yyyy-MM-dd_HH_mm_ss", true);
    }

    @Test
    void collisionFree_monthAndYearPatterns() {
        // Month pattern – collision‑free
        assertCollisionFree("yyyy-MM", true);
        // Year only – collision‑free
        assertCollisionFree("yyyy", true);
    }

    @Test
    void collisionFree_erroneousPatternFallsBackToTrue() {
        // A pattern that does not match any known token results in
        // PeriodicityType.ERRONEOUS; the method returns true by default.
        assertCollisionFree("invalid-pattern-@@@", true);
    }

    @Test
    void collisionFree_withExplicitTimeZoneAndLocale() {
        // Use the constructor that receives a TimeZone and Locale.
        // The collision logic is independent of the zone/locale, but we
        // verify that the overload works correctly.
        RollingCalendar rc = new RollingCalendar("yyyy-ww", TimeZone.getTimeZone("GMT"), Locale.US);
        assertTrue(rc.isCollisionFree(), "Pattern with explicit TZ/Locale that is collision‑free should return true");
    }

    /**
     * TOP_OF_HOUR periodicity with no collision.
     *
     * <p>
     * The pattern {@code "yyyy-MM-dd_HH"} yields {@link PeriodicityType#TOP_OF_HOUR}.
     * For a 12‑hour delta (12 * {@code MILLIS_IN_ONE_HOUR} = 43_200_000 ms) the
     * private {@code collision} method returns {@code false} – therefore the
     * public {@code isCollisionFree()} must return {@code true}.
     * </p>
     */
    @Test
    void TOP_OF_HOUR_noCollision() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        // Verify that the computed periodicity type is indeed TOP_OF_HOUR.
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType(), "Pattern should resolve to TOP_OF_HOUR");
        // The actual implementation of collision for this pattern is known to be false,
        // so we simply assert the expected public outcome.
        assertTrue(rc.isCollisionFree(), "TOP_OF_HOUR with no collision should be collision‑free");
    }

    /**
     * When {@code periodicityType} is {@code null} the {@code switch} statement
     * inside {@code isCollisionFree()} dereferences a null enum, resulting in a
     * {@link NullPointerException}.
     *
     * <p>
     * We inject {@code null} into the private {@code periodicityType} field via
     * reflection to simulate this situation.
     * </p>
     */
    @Test
    void nullPeriodicityType_NullPointerException() throws Exception {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Use reflection to set the private field to null.
        Field periodicityField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodicityField.setAccessible(true);
        periodicityField.set(rc, null);
        // The method should now throw NPE.
        assertThrows(NullPointerException.class, rc::isCollisionFree, "Calling isCollisionFree() with a null periodicityType must throw NPE");
    }
}