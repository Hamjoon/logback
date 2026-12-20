package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateTokenConverter#isApplicable(Object)}.
 */
class DateTokenConverter_isApplicable_Test{

    private DateTokenConverter<Object> converter;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void shouldReturnTrueWhenObjectIsDate() {
        // given
        Date date = new Date();

        // when
        boolean result = converter.isApplicable(date);

        // then
        assertTrue(result, "isApplicable should return true for java.util.Date instances");
    }

    @Test
    void shouldReturnTrueWhenObjectIsInstant() {
        // given
        Instant instant = Instant.now();

        // when
        boolean result = converter.isApplicable(instant);

        // then
        assertTrue(result, "isApplicable should return true for java.time.Instant instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNeitherDateNorInstant() {
        // given
        String notADate = "2023-01-01";

        // when
        boolean result = converter.isApplicable(notADate);

        // then
        assertFalse(result, "isApplicable should return false for non‑date objects");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNull() {
        // given
        Object nullObj = null;

        // when
        boolean result = converter.isApplicable(nullObj);

        // then
        assertFalse(result, "isApplicable should return false when the argument is null");
    }
}