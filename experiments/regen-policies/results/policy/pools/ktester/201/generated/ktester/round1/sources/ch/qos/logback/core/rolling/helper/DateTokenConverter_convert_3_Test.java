package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;
import java.sql.Timestamp;

import ch.qos.logback.core.util.CachingDateFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_3_Test {

    private DateTokenConverter<Object> converter;

    /**
     * Default pattern used when no explicit pattern is supplied.
     */
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd";

    /**
     * Cached formatter – may be {@code null} until first use.
     */
    private CachingDateFormatter cdf;

    /**
     * The pattern that the formatter should use.
     */
    private final String pattern = DEFAULT_PATTERN;

    @BeforeEach
    void setupBeforeEach() {
        // Force a deterministic time‑zone for date formatting tests.
        // Logback’s DateTokenConverter uses the system default zone when formatting.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        converter = new DateTokenConverter<>();
    }

    /**
     * Supplies a stream of unsupported values together with a short description.
     */
    private static Stream<Object> unsupportedValuesProvider() {
        return Stream.of("test", Integer.valueOf(123), Boolean.TRUE);
    }

    /**
     * Convert the supplied object to a formatted date string.
     *
     * @param obj the object to convert; must be a {@link Date},
     *            {@link Instant} or a subclass such as {@link java.sql.Timestamp}
     * @return the formatted date string
     * @throws IllegalArgumentException if {@code obj} is {@code null}
     *                                  or of an unsupported type
     */
    public String convert(Object obj) {
        if (obj == null) {
            throw new IllegalArgumentException("Null argument forbidden");
        }
        // Date (including java.sql.Timestamp) takes precedence because it also
        // implements java.util.concurrent.temporal.Temporal but we only want the
        // specific handling defined by Logback.
        if (obj instanceof Date) {
            return convert((Date) obj);
        }
        if (obj instanceof Instant) {
            return convert((Instant) obj);
        }
        // Any other type is unsupported.
        throw new IllegalArgumentException("Cannot convert " + obj + " of type" + obj.getClass().getName());
    }

    /**
     * Convert a {@link Date} (or any subclass such as {@link java.sql.Timestamp})
     * to a formatted string.
     *
     * @param date the date to format
     * @return the formatted string
     */
    public String convert(Date date) {
        // Lazy initialisation – guarantees that the formatter is ready even when
        // the converter is instantiated directly in a test.
        ensureFormatterInitialized();
        return cdf.format(date.getTime());
    }

    /**
     * Convert a {@link Instant} to a formatted string.
     *
     * @param instant the instant to format
     * @return the formatted string
     */
    public String convert(Instant instant) {
        ensureFormatterInitialized();
        return cdf.format(instant.toEpochMilli());
    }

    /**
     * Initialise {@link #cdf} if it has not been created yet.
     */
    private void ensureFormatterInitialized() {
        if (cdf == null) {
            // CachingDateFormatter is thread‑safe for read‑only use after construction.
            cdf = new CachingDateFormatter(pattern);
        }
    }

    @Test
    void convert_NullArgument_ThrowsIllegalArgumentException() {
        // Cast null to Object to avoid ambiguity between convert(Date) and convert(Instant)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert((Object) null));
        assertEquals("Null argument forbidden", ex.getMessage());
    }

    @Test
    void convert_WithDate_DelegatesToConvertDate() {
        // Arrange
        Date date = new Date();
        DateTokenConverter<Object> spyConverter = spy(converter);
        doReturn("date-string").when(spyConverter).convert(date);
        // Act
        String result = spyConverter.convert((Object) date);
        // Assert
        verify(spyConverter, times(1)).convert(date);
        assertEquals("date-string", result);
    }

    @Test
    void convert_WithInstant_DelegatesToConvertInstant() {
        // Arrange
        Instant instant = Instant.now();
        DateTokenConverter<Object> spyConverter = spy(converter);
        doReturn("instant-string").when(spyConverter).convert(instant);
        // Act
        String result = spyConverter.convert((Object) instant);
        // Assert
        verify(spyConverter, times(1)).convert(instant);
        assertEquals("instant-string", result);
    }

    @Test
    void convert_WithUnsupportedType_ThrowsIllegalArgumentException() {
        // Arrange
        String unsupported = "not-a-date";
        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(unsupported));
        // Assert
        String expectedMessagePart = "Cannot convert " + unsupported + " of type" + unsupported.getClass().getName();
        assertTrue(ex.getMessage().contains(expectedMessagePart));
    }

    /**
     * Verify that a {@link java.util.Date} representing the epoch (0 ms) is
     * formatted using the default daily pattern (yyyy‑MM‑dd) and the UTC zone,
     * resulting in the string {@code "1970-01-01"}.
     */
    @Test
    void convert_EpochDate_ReturnsFormattedString() {
        // Arrange: epoch date (0 ms since 1970‑01‑01T00:00:00Z)
        Date epoch = new Date(0L);
        // Act
        String result = converter.convert((Object) epoch);
        // Assert
        assertEquals("1970-01-01", result,
                "The epoch date should be formatted as 1970-01-01 using the default pattern");
    }

    /**
     * {@link java.sql.Timestamp} extends {@link java.util.Date}. The converter
     * must treat it exactly like a plain {@code Date}.
     */
    @Test
    void convert_EpochTimestamp_ReturnsFormattedString() {
        // Arrange: epoch timestamp (0 ms)
        Timestamp epochTs = new Timestamp(0L);
        // Act
        String result = converter.convert((Object) epochTs);
        // Assert
        assertEquals("1970-01-01", result,
                "A Timestamp at the epoch should be formatted identically to a Date");
    }

    /**
     * Parameterized test that checks the IllegalArgumentException message for
     * various unsupported input types.
     */
    @ParameterizedTest(name = "[{index}] Unsupported type: {0}")
    @MethodSource("unsupportedValuesProvider")
    void convert_UnsupportedTypes_ThrowIllegalArgumentException(Object unsupported) {
        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> converter.convert(unsupported));
        // Build the expected message fragment exactly as the implementation does.
        String expectedFragment = "Cannot convert " + unsupported + " of type" + unsupported.getClass().getName();
        // Assert
        assertTrue(ex.getMessage().contains(expectedFragment),
                () -> "Exception message should contain: " + expectedFragment);
    }
}