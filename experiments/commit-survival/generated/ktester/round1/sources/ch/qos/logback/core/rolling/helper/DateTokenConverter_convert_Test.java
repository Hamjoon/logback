package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.time.DateTimeException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_convert_Test {

    /**
     * Mocked collaborator that performs the actual formatting.
     */
    @Mock
    CachingDateFormatter mockCdf;

    /**
     * The class under test with the mock injected into its private field.
     */
    @InjectMocks
    DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        // Mockito resets mocks automatically with the MockitoExtension,
        // but we can explicitly clear interactions for clarity.
        clearInvocations(mockCdf);
    }

    /**
     * Uses reflection to replace the private {@code cdf} field of the converter.
     *
     * @param target the converter instance
     * @param cdf    the {@link CachingDateFormatter} to inject (may be {@code null})
     */
    private static void setCdfViaReflection(DateTokenConverter<?> target, CachingDateFormatter cdf) {
        try {
            Field field = DateTokenConverter.class.getDeclaredField("cdf");
            field.setAccessible(true);
            field.set(target, cdf);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideConvertDateSuccessCases() {
        return Stream.of(// epoch start
        Arguments.of(new Date(0L), "1970-01-01"), // typical recent timestamp (2023‑03‑15 12:34:56 UTC)
        Arguments.of(new Date(1_678_876_496_000L), "2023-03-15"), // far‑future date (2099‑12‑31)
        Arguments.of(new Date(4_102_444_800_000L), "2099-12-31"), // leap‑day date (2020‑02‑29)
        Arguments.of(new Date(1_582_934_400_000L), "2020-02-29"));
    }

    private static Stream<Arguments> provideConvertDateExceptionCases() {
        return Stream.of(Arguments.of(new Date(Long.MAX_VALUE)), Arguments.of(new Date(Long.MIN_VALUE)));
    }

    @Test
    @DisplayName("convert(Date) should delegate to CachingDateFormatter.format(long)")
    void testConvertDateDelegatesToCachingDateFormatter() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        when(mockCdf.format(date.getTime())).thenReturn("2022-01-01");
        // WHEN
        String result = converter.convert(date);
        // THEN
        assertEquals("2022-01-01", result, "The formatted string should be returned unchanged");
        verify(mockCdf, times(1)).format(date.getTime());
    }

    @Test
    @DisplayName("convert(Date) should throw NullPointerException when given null")
    void testConvertDateWithNull() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert(nullDate), "Passing a null Date should result in a NullPointerException");
    }

    /**
     * Successful conversions after the converter has been started.
     */
    @ParameterizedTest(name = "[{index}] convert({0}) → \"{1}\"")
    @MethodSource("provideConvertDateSuccessCases")
    @DisplayName("convert(Date) after start() should return formatted string")
    void testConvertDateAfterStart(Date date, String expected) {
        // Simulate a proper start() call.
        converter.start();
        // Replace the (possibly) newly created formatter with our mock.
        setCdfViaReflection(converter, mockCdf);
        // Mock the formatter to return the expected string.
        when(mockCdf.format(date.getTime())).thenReturn(expected);
        // Execute the method under test.
        String result = converter.convert(date);
        // Verify behaviour.
        assertEquals(expected, result, "Formatted output should match the stubbed value");
        verify(mockCdf, times(1)).format(date.getTime());
    }

    @Test
    @DisplayName("convert(Date) after start() should throw NullPointerException for null argument")
    void testConvertDateNullAfterStart() {
        // Simulate a proper start() call.
        converter.start();
        setCdfViaReflection(converter, mockCdf);
        // Null argument must still trigger NPE.
        assertThrows(NullPointerException.class, () -> converter.convert((Date) null), "convert(null) must throw NullPointerException even after start()");
    }

    @Test
    @DisplayName("convert(Date) without calling start() should throw NullPointerException")
    void testConvertDateWithoutStart() {
        // Ensure the internal formatter is still null.
        setCdfViaReflection(converter, null);
        Date date = new Date(1_678_876_496_000L);
        assertThrows(NullPointerException.class, () -> converter.convert(date), "Calling convert before start() should result in NullPointerException");
    }

    /**
     * Conversions that are expected to propagate a DateTimeException from the formatter.
     */
    @ParameterizedTest(name = "[{index}] convert({0}) → DateTimeException")
    @MethodSource("provideConvertDateExceptionCases")
    @DisplayName("convert(Date) should propagate DateTimeException from formatter")
    void testConvertDatePropagatesDateTimeException(Date date) {
        // Simulate a proper start() call and inject the mock.
        converter.start();
        setCdfViaReflection(converter, mockCdf);
        // Stub the formatter to throw DateTimeException for the given epoch.
        when(mockCdf.format(date.getTime())).thenThrow(new DateTimeException("Unsupported epoch value"));
        // Verify that the exception bubbles up.
        assertThrows(DateTimeException.class, () -> converter.convert(date), "convert should propagate DateTimeException from CachingDateFormatter");
    }
}
