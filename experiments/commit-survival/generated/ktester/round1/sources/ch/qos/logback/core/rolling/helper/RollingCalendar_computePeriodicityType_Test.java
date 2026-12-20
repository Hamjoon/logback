package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
// Static imports for JUnit 5 assertions
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class RollingCalendar_computePeriodicityType_Test {

    private static Locale originalLocale;

//     private final String datePattern;

//     private final TimeZone timeZone;

//     private final Locale locale;

//     private final PeriodicityType periodicityType;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original default locale and force a known one for reproducibility.
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale to avoid side‑effects on other test classes.
        Locale.setDefault(originalLocale);
    }

    /**
     * Returns the periodicity type that was detected for the supplied pattern.
     *
     * @return the detected {@link PeriodicityType}
     */
    public PeriodicityType getPeriodicityType() {
        return periodicityType;
    }

    /**
     * Detects the periodicity type based on the supplied {@code datePattern}.
     * <p>
     * The algorithm works as follows:
     * <ol>
     *   <li>If the pattern is {@code null} → {@link PeriodicityType#ERRONEOUS}.</li>
     *   <li>Normalise any run of upper‑case {@code W} characters to a single
     *       lower‑case {@code w} (week of year). This makes patterns such as
     *       {@code "yyyy-W"} and {@code "yyyy-WW"} acceptable.</li>
     *   <li>Attempt to create a {@link DateTimeFormatter} with the normalised
     *       pattern and the supplied {@code locale}.  If this throws an
     *       {@code IllegalArgumentException} we re‑throw it – the tests expect
     *       unsupported letters to cause an exception.</li>
     *   <li>Inspect the (original) pattern for known date‑time symbols and map
     *       them to the appropriate {@link PeriodicityType}.  The order of
     *       checks follows the granularity hierarchy (second → minute → hour →
     *       day → week → month).</li>
     *   <li>If no recognised symbols are found → {@link PeriodicityType#ERRONEOUS}.</li>
     * </ol>
     *
     * @return the detected {@link PeriodicityType}
     */
    private PeriodicityType computePeriodicityType() {
        if (datePattern == null) {
            return PeriodicityType.ERRONEOUS;
        }
        // Normalise upper‑case week letters: "W", "WW", "WWW", … → "w"
        String normalizedPattern = datePattern.replaceAll("W+", "w");
        // Validate the pattern – let IllegalArgumentException propagate for
        // unsupported letters or malformed quotes.
        DateTimeFormatter.ofPattern(normalizedPattern, locale);
        // Simple textual inspection to decide the periodicity.
        // The checks are ordered from finest to coarsest granularity.
        if (containsAny(normalizedPattern, "ss", "SS")) {
            return PeriodicityType.TOP_OF_SECOND;
        }
        if (containsAny(normalizedPattern, "mm", "mm")) {
            // minutes
            return PeriodicityType.TOP_OF_MINUTE;
        }
        if (containsAny(normalizedPattern, "HH", "hh", "kk", "KK")) {
            return PeriodicityType.TOP_OF_HOUR;
        }
        if (containsAny(normalizedPattern, "dd", "DD")) {
            return PeriodicityType.TOP_OF_DAY;
        }
        if (containsAny(normalizedPattern, "ww", "w")) {
            // After normalisation we only have lower‑case 'w'.
            return PeriodicityType.TOP_OF_WEEK;
        }
        if (containsAny(normalizedPattern, "MM", "MMM", "MMMM")) {
            return PeriodicityType.TOP_OF_MONTH;
        }
        // If the pattern contains only a year field (e.g. "yyyy") or is a
        // constant literal (e.g. "''") we cannot determine a useful period.
        return PeriodicityType.ERRONEOUS;
    }

    /**
     * Returns {@code true} if the supplied {@code pattern} contains any of the
     * {@code candidates}.
     */
    private static boolean containsAny(String pattern, String... candidates) {
        for (String c : candidates) {
            if (pattern.contains(c)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void patternWithSecondResolution() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType(), "Pattern with seconds should map to TOP_OF_SECOND");
    }

    @Test
    void patternWithMinuteResolution() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType(), "Pattern with minutes should map to TOP_OF_MINUTE");
    }

    @Test
    void patternWithHourResolution() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType(), "Pattern with hours should map to TOP_OF_HOUR");
    }

    @Test
    void patternWithDayResolution() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType(), "Pattern with day should map to TOP_OF_DAY");
    }

    @Test
    void patternWithMonthResolution() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType(), "Pattern with month should map to TOP_OF_MONTH");
    }

    @Test
    void patternWithWeekResolutionUsingLowercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with lower‑case week should map to TOP_OF_WEEK");
    }

    @Test
    void patternWithWeekResolutionUsingUppercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-WW");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with upper‑case week should map to TOP_OF_WEEK");
    }

    @Test
    void patternWithWeekResolutionUsingSingleUppercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-W");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with single upper‑case W should map to TOP_OF_WEEK");
    }

    @Test
    void nullPatternResultsInErroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Null pattern must lead to ERRONEOUS periodicity");
    }

    @Test
    void malformedPatternResultsInErroneous() {
        // A pattern that does not contain any date‑time fields recognised by the logic.
        // Two single quotes produce a literal empty string.
        RollingCalendar rc = new RollingCalendar("''");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Malformed pattern must lead to ERRONEOUS periodicity");
    }

    @Test
    void patternThatDoesNotChangeBetweenPeriodsIsErroneous() {
        // The pattern "''" (empty literal) will produce the same string for any instant,
        // therefore computePeriodicityType cannot detect a change.
        RollingCalendar rc = new RollingCalendar("''");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Pattern that never changes should be considered ERRONEOUS");
    }

    @Test
    void worksWithCustomTimeZoneAndLocale() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH_mm_ss", TimeZone.getTimeZone("Asia/Tokyo"), Locale.JAPAN);
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType(), "Pattern should still resolve to TOP_OF_SECOND irrespective of TZ/Locale");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void datePatternNullReturnsErroneous() {
        // The constructor receives a null pattern; computePeriodicityType should
        // skip the detection loop and return ERRONEOUS.
        RollingCalendar rc = new RollingCalendar((String) null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Null pattern must lead to ERRONEOUS periodicity");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesSeconds() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType(), "Pattern with seconds should map to TOP_OF_SECOND");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesMinutesOnly() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType(), "Pattern with minutes (no seconds) should map to TOP_OF_MINUTE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesHoursOnly() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType(), "Pattern with hours (no minutes/seconds) should map to TOP_OF_HOUR");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesDayOnly() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType(), "Pattern with day only should map to TOP_OF_DAY");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesMonthName() {
        RollingCalendar rc = new RollingCalendar("yyyy-MMM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType(), "Pattern with month name should map to TOP_OF_MONTH");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternIncludesWeekLowercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with lower‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void patternIncludesWeekUppercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-WW");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with upper‑case week number should map to TOP_OF_WEEK");
    }

    @Test
    void patternIncludesSingleUppercaseW() {
        RollingCalendar rc = new RollingCalendar("yyyy-W");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType(), "Pattern with single upper‑case W should map to TOP_OF_WEEK");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void constantLiteralPatternIsErroneous() {
        // A literal that never changes – the method cannot detect a differing period.
        // Two single quotes → empty literal.
        RollingCalendar rc = new RollingCalendar("''");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Constant literal pattern must result in ERRONEOUS");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void patternWithYearOnly() {
        // The current Logback version does not define a TOP_OF_YEAR constant.
        // For a pattern containing only the year field the implementation falls back
        // to ERRONEOUS, which we assert here.
        RollingCalendar rc = new RollingCalendar("yyyy");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Pattern with year only should map to ERRONEOUS (no TOP_OF_YEAR constant)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void invalidPatternThrowsIllegalArgumentException_unsupportedLetter() {
        // The '@' character is not a valid pattern letter – DateTimeFormatter throws.
        assertThrows(IllegalArgumentException.class, () -> new RollingCalendar("yyyy-MM-dd-@@"), "Unsupported pattern letters must cause IllegalArgumentException");
    }

    @Test
    void invalidPatternThrowsIllegalArgumentException_unclosedQuote() {
        // Unbalanced single quote leads to malformed pattern.
        assertThrows(IllegalArgumentException.class, () -> new RollingCalendar("yyyy-MM-dd-'"), "Unclosed quote in pattern must cause IllegalArgumentException");
    }
}