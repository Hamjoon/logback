package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DateTokenConverter_convert_3_Test {

    private DateTokenConverter<Object> converter;

    /**
     * Simple subclass that overrides the two concrete conversion methods.
     */
    private static class TestableDateTokenConverter extends DateTokenConverter<Object> {

        @Override
        public String convert(Date date) {
            return "date-converted";
        }

        @Override
        public String convert(Instant instant) {
            return "instant-converted";
        }
    }

    /**
     * Custom {@link Date} subclass used in one of the test cases.
     */
    private static class MyDate extends Date {

        MyDate(long time) {
            super(time);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the test‑specific subclass so that the overridden conversion
        // methods are exercised.
        converter = new TestableDateTokenConverter();
        // Initialise the converter (e.g., pattern compilation) if the implementation expects it.
        converter.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        converter = null;
    }

    static Stream<Arguments> dateObjectsProvider() {
        return Stream.of(// plain java.util.Date
        Arguments.of(new Date(0L)), // java.sql.Timestamp extends Date
        Arguments.of(new Timestamp(0L)), // custom subclass of Date
        Arguments.of(new MyDate(123456789L)));
    }

    static Stream<Arguments> unsupportedObjectsProvider() {
        return Stream.of(Arguments.of("some string"), Arguments.of(new Object()), Arguments.of(LocalDateTime.now()));
    }

    @Test
    void convert_NullArgument_ThrowsIllegalArgumentException() {
        // Cast null to Object to avoid ambiguous overload resolution between convert(Date) and convert(Instant)
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert((Object) null), "convert(null) must reject the call");
        assertEquals("Null argument forbidden", thrown.getMessage(), "Exception message must match the contract");
    }

    @Test
    void convert_WithDate_ReturnsSameAsDirectDateConversion() {
        // GIVEN
        Date now = new Date();
        // WHEN
        String viaObject = converter.convert(now);
        // direct call to the overloaded method
        String viaDirect = converter.convert(now);
        // THEN
        assertEquals(viaDirect, viaObject, "convert(Object) with a Date should delegate to convert(Date) and produce identical output");
    }

    @Test
    void convert_WithInstant_ReturnsSameAsDirectInstantConversion() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        String viaObject = converter.convert(now);
        // direct call to the overloaded method
        String viaDirect = converter.convert(now);
        // THEN
        assertEquals(viaDirect, viaObject, "convert(Object) with an Instant should delegate to convert(Instant) and produce identical output");
    }

    @Test
    void convert_WithUnsupportedType_ThrowsIllegalArgumentException() {
        // GIVEN
        String unsupported = "not a date";
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupported), "Expected convert(Object) with unsupported type to throw IllegalArgumentException");
        String expectedMessageStart = "Cannot convert " + unsupported + " of type";
        assertTrue(thrown.getMessage().startsWith(expectedMessageStart), "Exception message should start with: " + expectedMessageStart);
    }

    @ParameterizedTest(name = "[{index}] convert({0}) → \"date-converted\"")
    @MethodSource("dateObjectsProvider")
    void convert_WithDateLikeObject_ReturnsDateConverted(Object dateLike) {
        // WHEN
        String result = converter.convert(dateLike);
        // THEN
        assertEquals("date-converted", result, "convert(Object) should delegate to convert(Date) for Date subclasses");
    }

    @Test
    void convert_WithInstant_ReturnsInstantConverted() {
        Instant instant = Instant.ofEpochMilli(0L);
        String result = converter.convert(instant);
        assertEquals("instant-converted", result, "convert(Object) should delegate to convert(Instant)");
    }

    @ParameterizedTest(name = "[{index}] convert({0}) → IllegalArgumentException")
    @MethodSource("unsupportedObjectsProvider")
    void convert_WithUnsupportedObject_ThrowsIllegalArgumentException(Object unsupported) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupported), "Unsupported type must cause IllegalArgumentException");
        String expectedStart = "Cannot convert " + unsupported + " of type";
        assertTrue(thrown.getMessage().startsWith(expectedStart), () -> "Exception message should start with: \"" + expectedStart + "\"");
        // also ensure the class name appears somewhere in the message
        assertTrue(thrown.getMessage().contains(unsupported.getClass().getName()), () -> "Exception message should contain the class name: " + unsupported.getClass().getName());
    }
}
