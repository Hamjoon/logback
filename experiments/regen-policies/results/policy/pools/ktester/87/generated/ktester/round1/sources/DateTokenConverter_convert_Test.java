package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_Test {

    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        converter = new DateTokenConverter<>();
        // Initialise the internal CachingDateFormatter.
        converter.start();
    }

    private static Stream<Arguments> normalDateProvider() {
        return Stream.of(// Typical non‑epoch date (2023‑01‑15T12:34:56Z)
        Arguments.of(1673781296000L, "Typical non‑epoch date (2023‑01‑15)"), // Epoch start
        Arguments.of(0L, "Epoch start (1970‑01‑01)"), // Date with milliseconds (2021‑06‑01T00:00:00.123Z)
        Arguments.of(1622505600123L, "Date with milliseconds (2021‑06‑01)"), // Date without milliseconds (2021‑06‑01)
        Arguments.of(1622505600000L, "Date without milliseconds (2021‑06‑01)"));
    }

    /**
     * Verify that {@code convert(Date)} returns a string formatted with the
     * default daily pattern and the system default time‑zone.
     */
    @Test
    void convert_givenEpochDate_returnsFormattedString() {
        // GIVEN
        // 1970‑01‑01 00:00:00 GMT
        Date epoch = new Date(0L);
        SimpleDateFormat sdf = new SimpleDateFormat(CoreConstants.DAILY_DATE_PATTERN);
        sdf.setTimeZone(TimeZone.getDefault());
        String expected = sdf.format(epoch);
        // WHEN
        String actual = converter.convert(epoch);
        // THEN
        assertEquals(expected, actual, "The formatted date should match the SimpleDateFormat output using the default pattern.");
    }

    /**
     * Verify that different dates are formatted correctly.
     */
    @Test
    void convert_givenVariousDates_returnsCorrespondingFormattedStrings() {
        // GIVEN
        long[] timestamps = { // epoch
        0L, // 2020‑09‑13
        1_600_000_000_000L, // 2022‑01‑01
        1_640_995_200_000L, // now
        System.currentTimeMillis() };
        SimpleDateFormat sdf = new SimpleDateFormat(CoreConstants.DAILY_DATE_PATTERN);
        sdf.setTimeZone(TimeZone.getDefault());
        // WHEN / THEN
        for (long ts : timestamps) {
            Date date = new Date(ts);
            String expected = sdf.format(date);
            String actual = converter.convert(date);
            assertEquals(expected, actual, "Formatted output for timestamp " + ts + " does not match expected pattern.");
        }
    }

    /**
     * Parameterised test that checks normal date conversion (non‑null dates).
     * The expected value is derived from {@link SimpleDateFormat} using the
     * same pattern and time‑zone as the converter, ensuring the test stays
     * robust across different default zones.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalDateProvider")
    void convert_givenNormalDate_returnsFormattedString(long timestamp, String description) {
        // GIVEN
        Date date = new Date(timestamp);
        SimpleDateFormat sdf = new SimpleDateFormat(CoreConstants.DAILY_DATE_PATTERN);
        sdf.setTimeZone(TimeZone.getDefault());
        String expected = sdf.format(date);
        // WHEN
        String actual = converter.convert(date);
        // THEN
        assertEquals(expected, actual, () -> "Conversion failed for case: " + description);
    }

    /**
     * Verify that passing {@code null} results in a {@link NullPointerException}.
     */
    @Test
    void convert_givenNullDate_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert(nullDate), "convert(Date) should throw NullPointerException when the argument is null.");
    }

    /**
     * Call {@code convert(Date)} twice with the same {@link Date} instance
     * to ensure the cached formatter returns a consistent result.
     */
    @Test
    void convert_givenSameDateInstanceTwice_returnsConsistentResult() {
        // GIVEN
        // 2021‑06‑01
        Date date = new Date(1622505600000L);
        SimpleDateFormat sdf = new SimpleDateFormat(CoreConstants.DAILY_DATE_PATTERN);
        sdf.setTimeZone(TimeZone.getDefault());
        String expected = sdf.format(date);
        // WHEN
        String first = converter.convert(date);
        String second = converter.convert(date);
        // THEN
        assertEquals(expected, first, "First conversion did not match expected format.");
        assertEquals(expected, second, "Second conversion did not match expected format.");
        assertEquals(first, second, "Repeated conversion should yield identical results.");
    }

    /**
     * Verify that invoking {@code convert(Date)} on a freshly constructed
     * {@link DateTokenConverter} (without calling {@link DateTokenConverter#start()})
     * throws a {@link NullPointerException} because the internal
     * {@link CachingDateFormatter} is {@code null}.
     */
    @Test
    void convert_withoutCallingStart_throwsNullPointerException() {
        // GIVEN: a new converter that has not been started
        DateTokenConverter<Object> unstarted = new DateTokenConverter<>();
        // arbitrary non‑null date
        Date date = new Date(1673781296000L);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> unstarted.convert(date), "convert(Date) should throw NullPointerException when the formatter is not initialised.");
    }
}