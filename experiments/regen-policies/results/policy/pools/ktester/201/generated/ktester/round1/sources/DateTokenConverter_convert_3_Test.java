package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_3_Test {

    private DateTokenConverter<Object> converter;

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
        return Stream.of(// String
        "test", // Integer
        Integer.valueOf(123), // Boolean
        Boolean.TRUE);
    }

    @Test
    void convert_NullArgument_ThrowsIllegalArgumentException() {
        // Cast null to Object to avoid ambiguity between convert(Date) and convert(Instant)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert((Object) null));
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
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupported));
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
        assertEquals("1970-01-01", result, "The epoch date should be formatted as 1970-01-01 using the default pattern");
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
        assertEquals("1970-01-01", result, "A Timestamp at the epoch should be formatted identically to a Date");
    }

    /**
     * Parameterized test that checks the IllegalArgumentException message for
     * various unsupported input types.
     */
    @ParameterizedTest(name = "[{index}] Unsupported type: {0}")
    @MethodSource("unsupportedValuesProvider")
    void convert_UnsupportedTypes_ThrowIllegalArgumentException(Object unsupported) {
        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupported));
        // Build the expected message fragment exactly as the implementation does.
        String expectedFragment = "Cannot convert " + unsupported + " of type" + unsupported.getClass().getName();
        // Assert
        assertTrue(ex.getMessage().contains(expectedFragment), () -> "Exception message should contain: " + expectedFragment);
    }
}
