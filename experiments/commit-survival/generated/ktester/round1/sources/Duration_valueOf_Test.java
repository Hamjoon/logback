package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Duration_valueOf_Test {

    /**
     * Provides all valid test cases extracted from the JSON specification.
     * Each argument consists of:
     * <ul>
     *   <li>input string</li>
     *   <li>expected builder method name (e.g. "buildByMilliseconds")</li>
     *   <li>numeric value that must be passed to the builder (as double)</li>
     *   <li>human‑readable description (used as test name)</li>
     * </ul>
     */
    static Stream<Arguments> validCases() {
        return Stream.of(// milliseconds – empty unit
        Arguments.of("100", "buildByMilliseconds", 100.0, "Empty unit defaults to milliseconds"), // milliseconds – explicit unit
        Arguments.of("250 milli", "buildByMilliseconds", 250.0, "'milli' unit"), Arguments.of("250 millisecond", "buildByMilliseconds", 250.0, "'millisecond' unit"), // seconds
        Arguments.of("5 second", "buildBySeconds", 5.0, "Standard second"), Arguments.of("5 seconde", "buildBySeconds", 5.0, "Alternative spelling 'seconde'"), // minutes
        Arguments.of("2 minute", "buildByMinutes", 2.0, "Minute unit"), // hours
        Arguments.of("1 hour", "buildByHours", 1.0, "Hour unit"), // days – fractional
        Arguments.of("0.5 day", "buildByDays", 0.5, "Fractional day"), // case‑insensitivity
        Arguments.of("10 SeCoNd", "buildBySeconds", 10.0, "Mixed‑case seconds"), Arguments.of("15 MINUTE", "buildByMinutes", 15.0, "Upper‑case minutes"), // decimal values
        Arguments.of("1.75 hour", "buildByHours", 1.75, "Decimal hours"), Arguments.of("0.125 second", "buildBySeconds", 0.125, "Small fractional seconds"), // zero and negative
        Arguments.of("0", "buildByMilliseconds", 0.0, "Zero defaults to milliseconds"), Arguments.of("-3 second", "buildBySeconds", -3.0, "Negative seconds"));
    }

    @Test
    void shouldParseMillisecondsWhenNoUnitIsProvided() {
        Duration d = Duration.valueOf("12");
        assertEquals(12L, d.getMilliseconds());
    }

    @Test
    void shouldParseVariousMillisecondSpellings() {
        assertEquals(159L, Duration.valueOf("159 milli").getMilliseconds());
        assertEquals(15L, Duration.valueOf("15 millis").getMilliseconds());
        assertEquals(8L, Duration.valueOf("8 milliseconds").getMilliseconds());
        // Fractional value is truncated toward zero when converted to long
        assertEquals(10L, Duration.valueOf("10.7 millisecond").getMilliseconds());
    }

    @Test
    void shouldParseSecondsAndCaseVariations() {
        assertEquals(10L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("10 SECOnds").getMilliseconds());
        assertEquals(12L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("12seconde").getMilliseconds());
        assertEquals(14L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("14 SECONDES").getMilliseconds());
        assertEquals(12L * Duration.SECONDS_COEFFICIENT, Duration.valueOf("12second").getMilliseconds());
        assertEquals(10_700L, Duration.valueOf("10.7 seconds").getMilliseconds());
    }

    @Test
    void shouldParseMinutes() {
        assertEquals(1L * Duration.MINUTES_COEFFICIENT, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(2_200L * Duration.MINUTES_COEFFICIENT, Duration.valueOf("2.2 minutes").getMilliseconds());
    }

    @Test
    void shouldParseHours() {
        assertEquals(1L * Duration.HOURS_COEFFICIENT, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(4_200L * Duration.HOURS_COEFFICIENT, Duration.valueOf("4.2 hours").getMilliseconds());
    }

    @Test
    void shouldParseDays() {
        assertEquals(5_000L * Duration.DAYS_COEFFICIENT, Duration.valueOf("5 days").getMilliseconds());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenPatternDoesNotMatch() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-duration"));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    void shouldThrowIllegalStateExceptionForUnknownUnit() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf("10 lightyears"));
        assertTrue(ex.getMessage().contains("Unexpected"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validCases")
    @DisplayName("valueOf should delegate to the correct builder")
    void shouldDelegateToCorrectBuilder(String input, String expectedBuilder, double expectedValue, String description) {
        // Mock the static builder methods of Duration.
        try (MockedStatic<Duration> mocked = mockStatic(Duration.class, CALLS_REAL_METHODS)) {
            // A dummy Duration instance that will be returned by the mocked builder.
            Duration dummyResult = mock(Duration.class);
            // Stub *all* builder methods to return the dummy – the verification step
            // will ensure that only the expected one was actually invoked.
            mocked.when(() -> Duration.buildByMilliseconds(anyDouble())).thenReturn(dummyResult);
            mocked.when(() -> Duration.buildBySeconds(anyDouble())).thenReturn(dummyResult);
            mocked.when(() -> Duration.buildByMinutes(anyDouble())).thenReturn(dummyResult);
            mocked.when(() -> Duration.buildByHours(anyDouble())).thenReturn(dummyResult);
            mocked.when(() -> Duration.buildByDays(anyDouble())).thenReturn(dummyResult);
            // Execute the method under test.
            Duration result = Duration.valueOf(input);
            // Verify that the correct builder was called with the exact double value.
            switch(expectedBuilder) {
                case "buildByMilliseconds":
                    mocked.verify(() -> Duration.buildByMilliseconds(expectedValue));
                    break;
                case "buildBySeconds":
                    mocked.verify(() -> Duration.buildBySeconds(expectedValue));
                    break;
                case "buildByMinutes":
                    mocked.verify(() -> Duration.buildByMinutes(expectedValue));
                    break;
                case "buildByHours":
                    mocked.verify(() -> Duration.buildByHours(expectedValue));
                    break;
                case "buildByDays":
                    mocked.verify(() -> Duration.buildByDays(expectedValue));
                    break;
                default:
                    fail("Unexpected builder name: " + expectedBuilder);
            }
            // No other builder should have been invoked.
            mocked.verifyNoMoreInteractions();
            // The returned instance must be the one supplied by the mocked builder.
            assertSame(dummyResult, result, "Duration.valueOf should return the instance produced by the builder");
        }
    }

    @Test
    @DisplayName("null input should raise NullPointerException")
    void shouldThrowNPEWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> Duration.valueOf(null));
    }

    @Test
    @DisplayName("non‑numeric leading part should raise IllegalArgumentException")
    void shouldThrowIAEWhenNumericPartMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("abc second"));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    @DisplayName("empty string should raise IllegalArgumentException")
    void shouldThrowIAEWhenStringIsEmpty() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(""));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    @DisplayName("whitespace‑only string should raise IllegalArgumentException")
    void shouldThrowIAEWhenStringIsOnlyWhitespace() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("   "));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    @DisplayName("missing numeric value should raise IllegalArgumentException")
    void shouldThrowIAEWhenNumericValueIsMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("second"));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    @DisplayName("leading/trailing spaces should raise IllegalArgumentException")
    void shouldThrowIAEWhenStringHasLeadingOrTrailingSpaces() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf(" 5 second "));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }

    @Test
    @DisplayName("unknown unit should raise IllegalStateException")
    void shouldThrowISEForUnknownUnit() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Duration.valueOf("10 week"));
        assertTrue(ex.getMessage().contains("Unexpected"));
    }

    @Test
    @DisplayName("pattern not matching should raise IllegalArgumentException")
    void shouldThrowIAEWhenPatternDoesNotMatch() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Duration.valueOf("not-a-duration"));
        assertTrue(ex.getMessage().contains("is not in the expected format"));
    }
}
