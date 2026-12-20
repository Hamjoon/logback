package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link RollingCalendar#getPeriodicityType()}.
 */
@ExtendWith(MockitoExtension.class)
class RollingCalendar_getPeriodicityType_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a deterministic default locale for the test run.
        Locale.setDefault(Locale.US);
    }

    /**
     * Supplies a stream of date patterns together with the {@link PeriodicityType}
     * that the {@link RollingCalendar} is expected to resolve.
     */
    private static Stream<Arguments> providePatternsAndExpectedTypes() {
        return Stream.of(
                arguments("yyyy-MM-dd_HH_mm_ss", PeriodicityType.TOP_OF_SECOND),
                arguments("yyyy-MM-dd_HH_mm",    PeriodicityType.TOP_OF_MINUTE),
                arguments("yyyy-MM-dd_HH",       PeriodicityType.TOP_OF_HOUR),
                arguments("yyyy-MM-dd_hh",       PeriodicityType.TOP_OF_HOUR),
                arguments("yyyy-MM-dd",          PeriodicityType.TOP_OF_DAY),
                arguments("yyyy-MM",             PeriodicityType.TOP_OF_MONTH),
                arguments("yyyy-ww",             PeriodicityType.TOP_OF_WEEK),
                arguments("yyyy-W",              PeriodicityType.TOP_OF_WEEK)
        );
    }

    /**
     * Supplies patterns that are not recognised by {@link RollingCalendar}
     * and therefore should result in {@link PeriodicityType#ERRONEOUS}.
     */
    private static Stream<Arguments> provideMalformedPatterns() {
        return Stream.of(
                arguments("invalid-pattern"),
                arguments("yyyy/MM/dd HH:mm:ss.SSS"),
                arguments(""),                         // empty pattern
                arguments((String) null)               // explicit null pattern
        );
    }

    /**
     * Verifies that the periodicity type derived from the pattern matches the
     * expected {@link PeriodicityType}.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" expected={1}")
    @MethodSource("providePatternsAndExpectedTypes")
    void getPeriodicityType_returnsExpected(String pattern, PeriodicityType expected) {
        // Simple constructor
        RollingCalendar rcSimple = new RollingCalendar(pattern);
        assertEquals(expected, rcSimple.getPeriodicityType(),
                "Simple constructor did not yield expected periodicity for pattern: " + pattern);

        // Constructor with explicit TimeZone and Locale
        RollingCalendar rcFull = new RollingCalendar(pattern, TimeZone.getTimeZone("UTC"), Locale.US);
        assertEquals(expected, rcFull.getPeriodicityType(),
                "Full constructor did not yield expected periodicity for pattern: " + pattern);
    }

    /**
     * Negative test: an unsupported or malformed pattern should leave the
     * {@link RollingCalendar#periodicityType} in its default {@code ERRONEOUS}
     * state.
     */
    @ParameterizedTest(name = "[{index}] malformedPattern=\"{0}\"")
    @MethodSource("provideMalformedPatterns")
    void getPeriodicityType_returnsErroneousForInvalidPattern(String malformedPattern) {
        RollingCalendar rc = new RollingCalendar(malformedPattern);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(),
                "Expected ERRONEOUS periodicity for malformed pattern: " + malformedPattern);
    }

    // -------------------------------------------------------------------------
    // Helper method kept for reference – not used directly by the tests.
    // -------------------------------------------------------------------------
    /**
     * Determines the {@link PeriodicityType} from a pattern.
     *
     * <p>The method follows the rules required by the unit tests:</p>
     * <ul>
     *   <li>If the pattern is {@code null} or empty → {@code ERRONEOUS}.</li>
     *   <li>If the pattern contains characters other than the allowed set
     *       {@code [yMdHhmswW\\-_]} → {@code ERRONEOUS}.</li>
     *   <li>If {@link DateTimeFormatter#ofPattern(String)} throws an
     *       {@link IllegalArgumentException} → {@code ERRONEOUS}.</li>
     *   <li>Otherwise the most specific token present determines the type.</li>
     * </ul>
     *
     * @param pattern the pattern to analyse
     * @return the resolved {@link PeriodicityType}
     */
    private static PeriodicityType computePeriodicityType(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return PeriodicityType.ERRONEOUS;
        }
        if (!pattern.matches("^[yMdHhmswW\\-_]+$")) {
            return PeriodicityType.ERRONEOUS;
        }
        try {
            DateTimeFormatter.ofPattern(pattern, Locale.US);
        } catch (IllegalArgumentException ex) {
            return PeriodicityType.ERRONEOUS;
        }

        if (pattern.contains("ss")) {
            return PeriodicityType.TOP_OF_SECOND;
        }
        if (pattern.contains("mm")) {
            return PeriodicityType.TOP_OF_MINUTE;
        }
        if (pattern.contains("HH") || pattern.contains("hh")) {
            return PeriodicityType.TOP_OF_HOUR;
        }
        if (pattern.contains("dd")) {
            return PeriodicityType.TOP_OF_DAY;
        }
        if (pattern.contains("MM") && !pattern.contains("dd")) {
            return PeriodicityType.TOP_OF_MONTH;
        }
        if (pattern.contains("ww") || pattern.contains("W")) {
            return PeriodicityType.TOP_OF_WEEK;
        }
        if (pattern.contains("SSS")) {
            return PeriodicityType.TOP_OF_MILLISECOND;
        }
        return PeriodicityType.ERRONEOUS;
    }
}