package ch.qos.logback.core.rolling.helper;

import java.util.Locale;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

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
        return Stream.of(// second‑level rolling
        arguments("yyyy-MM-dd_HH_mm_ss", PeriodicityType.TOP_OF_SECOND), // minute‑level rolling
        arguments("yyyy-MM-dd_HH_mm", PeriodicityType.TOP_OF_MINUTE), // hour‑level rolling (24‑hour format)
        arguments("yyyy-MM-dd_HH", PeriodicityType.TOP_OF_HOUR), // hour‑level rolling (12‑hour format – lower‑case 'hh' is tolerated)
        arguments("yyyy-MM-dd_hh", PeriodicityType.TOP_OF_HOUR), // day‑level rolling
        arguments("yyyy-MM-dd", PeriodicityType.TOP_OF_DAY), // month‑level rolling
        arguments("yyyy-MM", PeriodicityType.TOP_OF_MONTH), // week‑level rolling (ISO week number)
        arguments("yyyy-ww", PeriodicityType.TOP_OF_WEEK), // week‑level rolling (alternative week token)
        arguments("yyyy-W", PeriodicityType.TOP_OF_WEEK));
    }

    /**
     * Supplies patterns that are not recognised by {@link RollingCalendar}
     * and therefore should result in {@link PeriodicityType#ERRONEOUS}.
     */
    private static Stream<Arguments> provideMalformedPatterns() {
        return Stream.of(// contains unsupported symbols
        arguments("invalid-pattern"), // unsupported separators
        arguments("yyyy/MM/dd HH:mm:ss.SSS"), // empty pattern
        arguments(""), // explicit null pattern
        arguments((String) null));
    }

    /**
     * Verifies that the periodicity type derived from the pattern matches the
     * expected {@link PeriodicityType}.
     */
    @ParameterizedTest(name = "[{index}] pattern=\"{0}\" expected={1}")
    @MethodSource("providePatternsAndExpectedTypes")
    void getPeriodicityType_returnsExpected(String pattern, PeriodicityType expected) {
        // Using the simple constructor
        RollingCalendar rcSimple = new RollingCalendar(pattern);
        assertEquals(expected, rcSimple.getPeriodicityType(), "Simple constructor did not yield expected periodicity for pattern: " + pattern);
        // Using the constructor that receives a TimeZone and Locale
        RollingCalendar rcFull = new RollingCalendar(pattern, TimeZone.getTimeZone("UTC"), Locale.US);
        assertEquals(expected, rcFull.getPeriodicityType(), "Full constructor did not yield expected periodicity for pattern: " + pattern);
    }

    /**
     * Negative test: an unsupported or malformed pattern should leave the
     * {@link RollingCalendar#periodicityType} in its default {@code ERRONEOUS}
     * state.
     *
     * This ensures that the class fails fast and does not silently pick a wrong
     * periodicity.
     */
    @ParameterizedTest(name = "[{index}] malformedPattern=\"{0}\"")
    @MethodSource("provideMalformedPatterns")
    void getPeriodicityType_returnsErroneousForInvalidPattern(String malformedPattern) {
        RollingCalendar rc = new RollingCalendar(malformedPattern);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType(), "Expected ERRONEOUS periodicity for malformed pattern: " + malformedPattern);
    }
}
