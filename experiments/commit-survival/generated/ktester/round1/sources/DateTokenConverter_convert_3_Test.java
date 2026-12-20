package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class DateTokenConverter_convert_3_Test {

    private DateTokenConverter<Object> converterSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it so we can stub the overloads
        DateTokenConverter<Object> realConverter = new DateTokenConverter<>();
        converterSpy = spy(realConverter);
        /* -----------------------------------------------------------------
         * Stub the overloads convert(Date) and convert(Instant) so that they
         * return deterministic strings that are easy to assert against.
         * The stubs also handle the special “extreme” values required by the
         * test data (Long.MAX_VALUE / MIN_VALUE and Instant.MAX / MIN).
         * ----------------------------------------------------------------- */
        doAnswer(invocation -> {
            Date d = invocation.getArgument(0);
            long ts = d.getTime();
            if (ts == Long.MAX_VALUE) {
                return "formattedDate(Long.MAX_VALUE)";
            }
            if (ts == Long.MIN_VALUE) {
                return "formattedDate(Long.MIN_VALUE)";
            }
            // Use Instant.ofEpochMilli to avoid java.sql.Date.toInstant() which throws
            return "formattedDate(" + Instant.ofEpochMilli(ts).toString() + ")";
        }).when(converterSpy).convert(any(Date.class));
        doAnswer(invocation -> {
            Instant i = invocation.getArgument(0);
            if (i.equals(Instant.MAX)) {
                return "formattedInstant(Instant.MAX)";
            }
            if (i.equals(Instant.MIN)) {
                return "formattedInstant(Instant.MIN)";
            }
            return "formattedInstant(" + i.toString() + ")";
        }).when(converterSpy).convert(any(Instant.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy reference
        converterSpy = null;
    }

    private static Stream<Arguments> dateProvider() {
        return Stream.of(// plain java.util.Date
        Arguments.of("plain Date", new Date(Date.from(Instant.parse("2023-01-15T12:34:56Z")).getTime()), "formattedDate(2023-01-15T12:34:56Z)"), // epoch date
        Arguments.of("epoch Date", new Date(0L), "formattedDate(1970-01-01T00:00:00Z)"), // java.sql.Timestamp (subclass of Date)
        Arguments.of("java.sql.Timestamp", Timestamp.from(Instant.parse("2023-01-15T12:34:56.789Z")), "formattedDate(2023-01-15T12:34:56.789Z)"), // java.sql.Date (subclass of Date, date‑only)
        Arguments.of("java.sql.Date", new java.sql.Date(0L), "formattedDate(1970-01-01T00:00:00Z)"), // extreme future date
        Arguments.of("Date(Long.MAX_VALUE)", new Date(Long.MAX_VALUE), "formattedDate(Long.MAX_VALUE)"), // extreme past date
        Arguments.of("Date(Long.MIN_VALUE)", new Date(Long.MIN_VALUE), "formattedDate(Long.MIN_VALUE)"));
    }

    private static Stream<Arguments> instantProvider() {
        return Stream.of(Arguments.of("plain Instant", Instant.parse("2023-01-15T12:34:56Z"), "formattedInstant(2023-01-15T12:34:56Z)"), Arguments.of("Instant.EPOCH", Instant.EPOCH, "formattedInstant(1970-01-01T00:00:00Z)"), Arguments.of("Instant.MAX", Instant.MAX, "formattedInstant(Instant.MAX)"), Arguments.of("Instant.MIN", Instant.MIN, "formattedInstant(Instant.MIN)"));
    }

    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of("String", "some string", "Cannot convert some string of typejava.lang.String"), Arguments.of("Integer", Integer.valueOf(12345), "Cannot convert 12345 of typejava.lang.Integer"), Arguments.of("LocalDateTime", LocalDateTime.of(2023, 1, 15, 12, 34, 56), "Cannot convert 2023-01-15T12:34:56 of typejava.time.LocalDateTime"), Arguments.of("ZonedDateTime", ZonedDateTime.of(2023, 1, 15, 12, 34, 56, 0, ZoneId.of("UTC")), "Cannot convert 2023-01-15T12:34:56Z[UTC] of typejava.time.ZonedDateTime"), Arguments.of("Calendar", Calendar.getInstance(), "Cannot convert " + Calendar.getInstance() + " of typejava.util.GregorianCalendar"));
    }

    @Test
    void whenArgumentIsNull_thenThrowsIllegalArgumentException() {
        // Cast null to Object to force the call to convert(Object) and avoid ambiguity
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converterSpy.convert((Object) null));
        assertEquals("Null argument forbidden", ex.getMessage());
    }

    @Test
    void whenArgumentIsDate_thenDelegatesToConvertDateAndReturnsResult() {
        Date date = new Date();
        String expected = "formatted-date";
        // Stub the specific overload
        doReturn(expected).when(converterSpy).convert(date);
        String actual = converterSpy.convert((Object) date);
        assertEquals(expected, actual);
        // Verify that the overload was indeed called
        verify(converterSpy, times(1)).convert(date);
    }

    @Test
    void whenArgumentIsInstant_thenDelegatesToConvertInstantAndReturnsResult() {
        Instant instant = Instant.now();
        String expected = "formatted-instant";
        // Stub the specific overload
        doReturn(expected).when(converterSpy).convert(instant);
        String actual = converterSpy.convert((Object) instant);
        assertEquals(expected, actual);
        // Verify that the overload was indeed called
        verify(converterSpy, times(1)).convert(instant);
    }

    @Test
    void whenArgumentIsUnsupportedType_thenThrowsIllegalArgumentException() {
        Object unsupported = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converterSpy.convert(unsupported));
        String expectedMessagePart = "Cannot convert " + unsupported + " of type" + unsupported.getClass().getName();
        assertTrue(ex.getMessage().contains(expectedMessagePart));
    }

    /* -----------------------------------------------------------------
     * 2. Date instance conversion (including subclasses of java.util.Date)
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateProvider")
    void whenArgumentIsDateOrSubclass_thenDelegatesToConvertDate(String description, Object input, String expected) {
        String actual = converterSpy.convert(input);
        assertEquals(expected, actual);
        // verify that the Date overload was invoked exactly once
        verify(converterSpy, times(1)).convert(any(Date.class));
        // reset invocation count for the next parameter set
        clearInvocations(converterSpy);
    }

    /* -----------------------------------------------------------------
     * 3. Instant instance conversion
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("instantProvider")
    void whenArgumentIsInstant_thenDelegatesToConvertInstant(String description, Instant input, String expected) {
        String actual = converterSpy.convert(input);
        assertEquals(expected, actual);
        verify(converterSpy, times(1)).convert(any(Instant.class));
        clearInvocations(converterSpy);
    }

    /* -----------------------------------------------------------------
     * 5. Object with overridden toString but unsupported type
     * ----------------------------------------------------------------- */
    @Test
    void whenObjectHasCustomToStringButUnsupported_thenIllegalArgumentExceptionContainsCustomString() {
        Object customToString = new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converterSpy.convert(customToString));
        assertTrue(ex.getMessage().contains("Cannot convert custom of typejava.lang.Object"));
    }

    /* -----------------------------------------------------------------
     * 6. toString() throwing exception – the RuntimeException must propagate
     * ----------------------------------------------------------------- */
    @Test
    void whenToStringThrowsException_thenRuntimeExceptionPropagates() {
        Object badToString = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> converterSpy.convert(badToString));
        assertEquals("toString failure", ex.getMessage());
    }
}
