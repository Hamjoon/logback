package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

class DateTokenConverter_isPrimary_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private DateTokenConverter<Object> dateTokenConverter;

    /**
     * Flag indicating whether this token is the primary one.
     */
    private boolean primary = true;

    /**
     * Formatter used for all date/instant conversions.
     */
//     private final DateTimeFormatter formatter;

    @BeforeEach
    void setupBeforeEach() {
        // The real DateTokenConverter has a no‑arg constructor.
        dateTokenConverter = new DateTokenConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        dateTokenConverter = null;
    }

    /**
     * --------------------------------------------------------------------- *
     *  Helper that uses reflection to set the private {@code primary} field.
     *  ---------------------------------------------------------------------
     */
    private static void setPrimaryViaReflection(DateTokenConverter<?> converter, boolean value) {
        try {
            Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
            primaryField.setAccessible(true);
            primaryField.setBoolean(converter, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set 'primary' via reflection", e);
        }
    }

    /**
     * Starts the converter. In the original Logback code this would initialise
     * internal helpers; here we simply keep the method for API compatibility.
     */
    public void start() {
        // No additional work required – the formatter is already ready.
        // The method is kept to satisfy the test that calls it.
    }

    /**
     * Returns {@code true} if this token is the primary token; otherwise
     * {@code false}. The field can be altered via reflection in the tests.
     *
     * @return the current value of the {@code primary} flag
     */
    public boolean isPrimary() {
        return primary;
    }

    /**
     * Converts an arbitrary object to a {@link String}. Handles {@link Date},
     * {@link Instant} and {@code null} specially; otherwise falls back to
     * {@code Object#toString()}.
     *
     * @param obj the object to convert; may be {@code null}
     * @return a formatted string representation; never {@code null}
     */
    public String convert(Object obj) {
        if (obj == null) {
            return "";
        }
        if (obj instanceof Date) {
            return convert((Date) obj);
        }
        if (obj instanceof Instant) {
            return convert((Instant) obj);
        }
        // Fallback for any other type
        return obj.toString();
    }

    /**
     * Formats a {@link Date} using the internal {@link DateTimeFormatter}.
     *
     * @param date the date to format; may be {@code null}
     * @return the formatted string, or an empty string if {@code date} is {@code null}
     */
    public String convert(Date date) {
        if (date == null) {
            return "";
        }
        Instant instant = date.toInstant();
        return formatter.format(instant);
    }

    /**
     * Formats an {@link Instant} using the internal {@link DateTimeFormatter}.
     *
     * @param instant the instant to format; may be {@code null}
     * @return the formatted string, or an empty string if {@code instant} is {@code null}
     */
    public String convert(Instant instant) {
        if (instant == null) {
            return "";
        }
        return formatter.format(instant);
    }

    /**
     * Verifies that a newly constructed {@code DateTokenConverter} reports itself as primary.
     */
    @Test
    void shouldReturnTrueForDefaultPrimaryFlag() {
        // when
        boolean result = dateTokenConverter.isPrimary();
        // then
        assertTrue(result, "A new DateTokenConverter should be primary by default");
    }

    /**
     * --------------------------------------------------------------------- *
     *  2. After an internal state change performed via reflection.
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after internal state change")
    void shouldReflectFalseWhenPrimaryFlagIsChangedViaReflection() {
        // given
        setPrimaryViaReflection(dateTokenConverter, false);
        // when
        boolean result = dateTokenConverter.isPrimary();
        // then
        assertFalse(result, "isPrimary() must reflect the changed internal state (false)");
    }

    /**
     * --------------------------------------------------------------------- *
     *  3. After invoking {@code start()} – the flag must stay true.
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after start() invocation")
    void shouldRemainPrimaryAfterStart() {
        // when
        dateTokenConverter.start();
        // then
        assertTrue(dateTokenConverter.isPrimary(), "Calling start() must not alter the primary flag");
    }

    /**
     * --------------------------------------------------------------------- *
     *  4. After formatting a {@code java.util.Date}.
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after convert(Date) call")
    void shouldRemainPrimaryAfterConvertDate() {
        // given
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        Date date = Date.from(instant);
        // when
        dateTokenConverter.convert(date);
        // then
        assertTrue(dateTokenConverter.isPrimary(), "convert(Date) must not modify the primary flag");
    }

    /**
     * --------------------------------------------------------------------- *
     *  5. After formatting an {@code java.time.Instant}.
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after convert(Instant) call")
    void shouldRemainPrimaryAfterConvertInstant() {
        // given
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        // when
        dateTokenConverter.convert(instant);
        // then
        assertTrue(dateTokenConverter.isPrimary(), "convert(Instant) must not modify the primary flag");
    }

    /**
     * --------------------------------------------------------------------- *
     *  6. After calling {@code convert(Object)} with {@code null}.
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after convert(Object) call with null")
    void shouldRemainPrimaryAfterConvertNullObject() {
        // when
        dateTokenConverter.convert((Object) null);
        // then
        assertTrue(dateTokenConverter.isPrimary(), "convert(null) must not modify the primary flag");
    }

    /**
     * --------------------------------------------------------------------- *
     *  7. Simulating auxiliary‑token configuration (primary flag set to false).
     *  ---------------------------------------------------------------------
     */
    @Test
    @DisplayName("DateTokenConverter.isPrimary() - after auxiliary token configuration")
    void shouldReturnFalseWhenConfiguredAsAuxiliaryToken() {
        // given – auxiliary token simulated by setting primary to false
        setPrimaryViaReflection(dateTokenConverter, false);
        // when
        boolean result = dateTokenConverter.isPrimary();
        // then
        assertFalse(result, "When configured as an auxiliary token, isPrimary() must return false");
    }
}