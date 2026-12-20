package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_isApplicable_Test {

    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies all test cases for {@link #shouldReturnExpectedResult(Object, boolean, String)}.
     *
     * @return a stream of arguments: input object, expected result, description
     */
    private static Stream<Arguments> provideIsApplicableCases() {
        // java.util.Date instance
        Date utilDate = new Date();
        // java.sql.Date (subclass of java.util.Date)
        java.sql.Date sqlDate = new java.sql.Date(System.currentTimeMillis());
        // java.sql.Timestamp (also a subclass of java.util.Date)
        Timestamp sqlTimestamp = new Timestamp(System.currentTimeMillis());
        // Anonymous subclass of java.util.Date
        Date anonymousDate = new Date() {
        };
        // java.time.Instant instance
        Instant instant = Instant.now();
        // java.time.LocalDateTime (not an Instant)
        LocalDateTime localDateTime = LocalDateTime.now();
        // java.util.Calendar instance
        Calendar calendar = Calendar.getInstance();
        // Simple non‑date objects
        String stringObj = "some string";
        Integer integerObj = 12345;
        Object plainObject = new Object();
        return Stream.of(Arguments.of(utilDate, true, "Object is a java.util.Date instance; should return true."), Arguments.of(instant, true, "Object is a java.time.Instant instance; should return true."), Arguments.of(null, false, "Null reference; should fall through instanceof checks and return false."), Arguments.of(stringObj, false, "Object is a String, not Date or Instant; should return false."), Arguments.of(integerObj, false, "Object is an Integer; should return false."), Arguments.of(sqlDate, true, "Object is a java.sql.Date (subclass of java.util.Date); should return true."), Arguments.of(sqlTimestamp, true, "Object is a java.sql.Timestamp (subclass of java.util.Date); should return true."), Arguments.of(anonymousDate, true, "Object is an anonymous subclass of java.util.Date; instanceof should succeed."), Arguments.of(localDateTime, false, "Object is a java.time.LocalDateTime, which is not an Instant; should return false."), Arguments.of(calendar, false, "Object is a java.util.Calendar, not a Date or Instant; should return false."), Arguments.of(plainObject, false, "Object is a plain Object instance; should return false."));
    }

    @Test
    @DisplayName("isApplicable should return true when the argument is a java.util.Date")
    void shouldReturnTrueForDate() {
        // given
        Date date = new Date();
        // when
        boolean result = converter.isApplicable(date);
        // then
        assertTrue(result, "DateTokenConverter.isApplicable should return true for Date instances");
    }

    @Test
    @DisplayName("isApplicable should return true when the argument is a java.time.Instant")
    void shouldReturnTrueForInstant() {
        // given
        Instant instant = Instant.now();
        // when
        boolean result = converter.isApplicable(instant);
        // then
        assertTrue(result, "DateTokenConverter.isApplicable should return true for Instant instances");
    }

    @Test
    @DisplayName("isApplicable should return false for non‑date objects")
    void shouldReturnFalseForOtherTypes() {
        // given
        Object[] nonDateObjects = { "a string", 123, new Object(), new StringBuilder("builder") };
        // then
        for (Object obj : nonDateObjects) {
            assertFalse(converter.isApplicable(obj), "DateTokenConverter.isApplicable should return false for instance of " + obj.getClass().getName());
        }
    }

    @Test
    @DisplayName("isApplicable should return false when the argument is null")
    void shouldReturnFalseForNull() {
        // when
        boolean result = converter.isApplicable(null);
        // then
        assertFalse(result, "DateTokenConverter.isApplicable should return false for null argument");
    }

    /**
     * Parameterized test that iterates over every scenario defined for
     * {@code DateTokenConverter.isApplicable(Object)}.
     *
     * @param input       the object passed to {@code isApplicable}
     * @param expected    the expected boolean result
     * @param description textual description of the test case
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIsApplicableCases")
    void shouldReturnExpectedResult(Object input, boolean expected, String description) {
        // when
        boolean actual = converter.isApplicable(input);
        // then
        if (expected) {
            assertTrue(actual, () -> "Expected true for case: " + description + " but got false.");
        } else {
            assertFalse(actual, () -> "Expected false for case: " + description + " but got true.");
        }
    }
}
