package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Date;

class DateTokenConverter_isPrimary_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private DateTokenConverter<Object> dateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The class DateTokenConverter_isPrimary_Testpublic no‑arg constructor (implicit), so we can instantiate it directly.
        dateTokenConverter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly necessary but keeps the pattern consistent.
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
     * Verifies that a newly constructed {@code DateTokenConverter} reports itself as primary.
     */
    @Test
    void shouldReturnTrueForDefaultPrimaryFlag() {
        // given – the instance is created in {@code @BeforeEach}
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
