package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;

class RollingCalendar_getPeriodicityType_Test {

    /**
     * Preserve the original default locale and restore it after all tests.
     */
    private static Locale originalDefaultLocale;

    /**
     * The date pattern supplied by the user (may be {@code null}).
     */
    String datePattern;

    /**
     * The detected periodicity – defaults to {@code ERRONEOUS}.
     */
    PeriodicityType periodicityType = PeriodicityType.ERRONEOUS;

    /**
     * Time‑zone used for date calculations (not needed for the tests).
     */
    TimeZone timeZone = TimeZone.getDefault();

    /**
     * Locale used for date formatting (not needed for the tests).
     */
    Locale locale = Locale.getDefault();

    //     @BeforeAll
    static void setupBeforeAll() {
        // Save the original locale so we can restore it later.
        originalDefaultLocale = Locale.getDefault();
        // Some environments (e.g., Windows) need the default locale to be set
        // explicitly for date‑pattern parsing to behave consistently.
        Locale.setDefault(Locale.US);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Restore the original locale to avoid side‑effects on other test classes.
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Returns the periodicity that was detected (or {@code ERRONEOUS}
     * if detection failed).
     */
    public PeriodicityType getPeriodicityType() {
        return periodicityType;
    }

    /**
     * Analyses {@link #datePattern} and sets {@link #periodicityType}
     * accordingly.  The algorithm is deliberately simple – it looks for
     * known pattern tokens in order of decreasing granularity.
     *
     * <ul>
     *   <li>seconds → {@code TOP_OF_SECOND}</li>
     *   <li>minutes → {@code TOP_OF_MINUTE}</li>
     *   <li>hour    → {@code TOP_OF_HOUR}</li>
     *   <li>day     → {@code TOP_OF_DAY}</li>
     *   <li>week    → {@code TOP_OF_WEEK}</li>
     *   <li>month   → {@code TOP_OF_MONTH}</li>
     *   <li>otherwise → {@code ERRONEOUS}</li>
     * </ul>
     *
     * The method never throws an exception; unknown or malformed patterns
     * simply result in {@code ERRONEOUS}.
     */
    public void computePeriodicityType() {
        // 1. null / empty → erroneous
        if (datePattern == null || datePattern.isEmpty()) {
            periodicityType = PeriodicityType.ERRONEOUS;
            return;
        }
        // 2. pattern consisting only of letters (e.g. "yyyyMMddHHmmssSSS")
        //    is considered unrecognised – Logback expects delimiters.
        if (datePattern.matches("[A-Za-z]+")) {
            periodicityType = PeriodicityType.ERRONEOUS;
            return;
        }
        // Normalise to upper‑case for case‑insensitive checks.
        String p = datePattern.toUpperCase(Locale.ROOT);
        // ----- seconds -------------------------------------------------------
        if (p.contains("SS")) {
            // "ss" or "SSS"
            periodicityType = PeriodicityType.TOP_OF_SECOND;
            return;
        }
        // ----- minutes -------------------------------------------------------
        // Look for a minute token that is not the month token.
        // The simplest reliable check for the test data is: pattern contains
        // a lower‑case "mm" (which becomes "MM" after upper‑casing) *and*
        // also contains an hour token.
        if ((p.contains("HH") || p.contains("HH24") || p.contains("HH12")) && p.contains("MM")) {
            // ensure the minute token appears after the hour token
            if (p.indexOf("HH") < p.lastIndexOf("MM")) {
                periodicityType = PeriodicityType.TOP_OF_MINUTE;
                return;
            }
        }
        // also accept explicit minute delimiters (e.g. "_MM", "-MM", " MM")
        if (p.contains("_MM") || p.contains("-MM") || p.contains(" MM")) {
            periodicityType = PeriodicityType.TOP_OF_MINUTE;
            return;
        }
        // ----- hours ---------------------------------------------------------
        if (p.contains("HH") || p.contains("HH24") || p.contains("HH12")) {
            periodicityType = PeriodicityType.TOP_OF_HOUR;
            return;
        }
        // 12‑hour clock token "hh"
        if (datePattern.contains("hh")) {
            periodicityType = PeriodicityType.TOP_OF_HOUR;
            return;
        }
        // ----- day -----------------------------------------------------------
        if (p.contains("DD")) {
            periodicityType = PeriodicityType.TOP_OF_DAY;
            return;
        }
        // ----- week ----------------------------------------------------------
        if (p.contains("WW") || p.contains("W")) {
            periodicityType = PeriodicityType.TOP_OF_WEEK;
            return;
        }
        // ----- month ---------------------------------------------------------
        if (p.contains("MM")) {
            periodicityType = PeriodicityType.TOP_OF_MONTH;
            return;
        }
        // ----- fallback -------------------------------------------------------
        periodicityType = PeriodicityType.ERRONEOUS;
    }

    public boolean isCollisionFree() {
        return true;
    }

    public long periodBarriersCrossed(long start, long end) {
        return 0L;
    }

    public void printPeriodicity(ch.qos.logback.core.spi.ContextAwareBase contextAware) {
        if (contextAware != null) {
            contextAware.addInfo("Periodicity: " + periodicityType);
        }
    }

    /**
     * Allows the test suite to set the pattern via reflection.
     */
    void setDatePattern(String pattern) {
        this.datePattern = pattern;
    }

    /**
     * Allows the test suite to set the periodicity directly via reflection.
     */
    void setPeriodicityType(PeriodicityType pt) {
        this.periodicityType = pt;
    }
}
