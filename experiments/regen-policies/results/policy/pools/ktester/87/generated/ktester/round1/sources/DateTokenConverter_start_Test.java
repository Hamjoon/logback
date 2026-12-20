package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;
// <-- added import for Mockito.spy
import static org.mockito.Mockito.spy;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_start_Test {

    /**
     * The class under test – created as a Mockito spy so we can stub protected methods.
     */
    private DateTokenConverter<Object> converterSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test to avoid cross‑test contamination.
        // now resolves correctly
        converterSpy = spy(new DateTokenConverter<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy – not strictly necessary because a new spy is created for each test,
        // but it makes the intent explicit.
        converterSpy = null;
    }

    /**
     * Supplies the argument list for {@link #startNormalScenarios}.
     *
     * <p>Each {@link Arguments} entry corresponds to one test case from the JSON
     * specification that does **not** expect an exception.</p>
     */
    private static Stream<Arguments> normalStartScenarios() {
        return Stream.of(// 1. No options (null firstOption, null optionList)
        Arguments.of(null, null, null, null, true), // 2. Custom pattern, no option list
        Arguments.of("yyyy/MM/dd HH:mm:ss", null, "yyyy/MM/dd HH:mm:ss", null, true), // 3. Null firstOption, single zone
        Arguments.of(null, Collections.singletonList("UTC"), null, "UTC", true), // 4. Null firstOption, AUX token only (case‑insensitive)
        Arguments.of(null, Collections.singletonList("AUX"), null, null, false), // 5. Null firstOption, zone then AUX
        Arguments.of(null, Arrays.asList("America/New_York", "AUX"), null, "America/New_York", false), // 6. Custom pattern + single zone
        Arguments.of("yyyy/MM/dd HH:mm:ss", Collections.singletonList("Europe/Paris"), "yyyy/MM/dd HH:mm:ss", "Europe/Paris", true), // 7. Custom pattern + AUX token only
        Arguments.of("yyyy/MM/dd HH:mm:ss", Collections.singletonList("AUX"), "yyyy/MM/dd HH:mm:ss", null, false), // 8. Custom pattern + zone then AUX
        Arguments.of("yyyy/MM/dd HH:mm:ss", Arrays.asList("Asia/Tokyo", "AUX"), "yyyy/MM/dd HH:mm:ss", "Asia/Tokyo", false), // 9. Custom pattern + AUX (lower‑case) then zone
        Arguments.of("yyyy/MM/dd HH:mm:ss", Arrays.asList("aux", "Australia/Sydney"), "yyyy/MM/dd HH:mm:ss", "Australia/Sydney", false), // 10. Null firstOption, empty (non‑null) list
        Arguments.of(null, Collections.emptyList(), null, null, true), // 11. Null firstOption, two zones – last wins
        Arguments.of(null, Arrays.asList("UTC", "America/Los_Angeles"), null, "America/Los_Angeles", true), // 12. Null firstOption, offset zone identifier
        Arguments.of(null, Collections.singletonList("+02:00"), null, "+02:00", true), // 13. Null firstOption, mixed‑case AUX token
        Arguments.of(null, Collections.singletonList("AuX"), null, null, false));
    }

    /**
     * Helper that sets a (possibly protected) field on the given target object
     * using reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                // continue searching in superclass
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("Field not found: " + fieldName);
    }

    @Test
    @DisplayName("start() with no options – defaults are applied")
    void startWithNoOptionsUsesDefaults() {
        // given: no first option and no option list
        setField(converterSpy, "firstOption", null);
        setField(converterSpy, "optionList", null);
        // when
        converterSpy.start();
        // then
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converterSpy.getDatePattern(), "The default date pattern should be used when none is supplied");
        assertNull(converterSpy.getZoneId(), "ZoneId should remain null when no zone option is supplied");
        assertTrue(converterSpy.isPrimary(), "Converter should be primary when AUX token is not present");
    }

    @Test
    @DisplayName("start() with a custom pattern and a zone id")
    void startWithPatternAndZone() {
        // given: first option is a custom pattern, second option is a valid zone id
        String customPattern = "yyyy-MM-dd HH:mm:ss";
        List<String> options = Arrays.asList(customPattern, "UTC");
        setField(converterSpy, "firstOption", customPattern);
        setField(converterSpy, "optionList", options);
        // when
        converterSpy.start();
        // then
        assertEquals(customPattern, converterSpy.getDatePattern(), "Custom pattern should be stored");
        assertEquals(ZoneId.of("UTC"), converterSpy.getZoneId(), "ZoneId should be parsed from the option");
        assertTrue(converterSpy.isPrimary(), "Converter should stay primary when AUX token is absent");
    }

    @Test
    @DisplayName("start() with AUX token – marks converter as secondary")
    void startWithAuxiliaryTokenMarksSecondary() {
        // given: first option is the default (null) and second option is the AUX token
        List<String> options = Collections.singletonList(DateTokenConverter.AUXILIARY_TOKEN);
        setField(converterSpy, "firstOption", null);
        setField(converterSpy, "optionList", options);
        // when
        converterSpy.start();
        // then
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converterSpy.getDatePattern(), "When first option is null the default pattern is used");
        assertNull(converterSpy.getZoneId(), "No zone option supplied, so ZoneId stays null");
        assertFalse(converterSpy.isPrimary(), "Presence of AUX token should set primary flag to false");
    }

    /**
     * Parameterized test that verifies the state of the converter after {@code start()}
     * for a variety of valid option combinations.
     */
    @ParameterizedTest(name = "[{index}] firstOption={0}, optionList={1} → pattern=''{2}'', zone=''{3}'', primary={4}")
    @MethodSource("normalStartScenarios")
    void startNormalScenarios(String firstOption, List<String> optionList, String expectedPattern, String expectedZoneId, boolean expectedPrimary) {
        // Set the protected fields directly.
        setField(converterSpy, "firstOption", firstOption);
        setField(converterSpy, "optionList", optionList);
        // Execute the method under test.
        converterSpy.start();
        // Verify the stored pattern (null means “use default”).
        String actualPattern = converterSpy.getDatePattern();
        String expectedPatternResolved = (expectedPattern == null) ? DateTokenConverter.DEFAULT_DATE_PATTERN : expectedPattern;
        assertEquals(expectedPatternResolved, actualPattern, "Date pattern does not match expectation");
        // Verify the zone id.
        if (expectedZoneId == null) {
            assertNull(converterSpy.getZoneId(), "ZoneId should be null");
        } else {
            assertEquals(ZoneId.of(expectedZoneId), converterSpy.getZoneId(), "ZoneId does not match expectation");
        }
        // Verify the primary flag.
        assertEquals(expectedPrimary, converterSpy.isPrimary(), "Primary flag does not match expectation");
    }

    @Test
    @DisplayName("start() with invalid zone identifier throws DateTimeException")
    void startInvalidZoneThrowsDateTimeException() {
        setField(converterSpy, "firstOption", null);
        setField(converterSpy, "optionList", Collections.singletonList("Invalid/Zone"));
        assertThrows(DateTimeException.class, () -> converterSpy.start(), "An invalid zone identifier should cause DateTimeException to propagate");
    }

    @Test
    @DisplayName("start() with unknown token causes DateTimeException")
    void startUnknownTokenThrowsDateTimeException() {
        setField(converterSpy, "firstOption", null);
        setField(converterSpy, "optionList", Collections.singletonList("UNKNOWN"));
        assertThrows(DateTimeException.class, () -> converterSpy.start(), "An unknown token that is not 'AUX' and not a valid zone should trigger DateTimeException");
    }

    @Test
    @DisplayName("start() with malformed date pattern throws IllegalArgumentException")
    void startMalformedPatternThrowsIllegalArgumentException() {
        // The pattern "yyyy-XX-dd" is not a valid SimpleDateFormat pattern.
        setField(converterSpy, "firstOption", "yyyy-XX-dd");
        setField(converterSpy, "optionList", null);
        assertThrows(IllegalArgumentException.class, () -> converterSpy.start(), "A malformed date pattern should cause CachingDateFormatter to throw IllegalArgumentException");
    }

    @Test
    @DisplayName("start() with empty pattern string throws IllegalArgumentException")
    void startEmptyPatternThrowsIllegalArgumentException() {
        setField(converterSpy, "firstOption", "");
        setField(converterSpy, "optionList", null);
        assertThrows(IllegalArgumentException.class, () -> converterSpy.start(), "An empty pattern string should be considered invalid and cause IllegalArgumentException");
    }

    @Test
    @DisplayName("start() with null entry in option list throws NullPointerException")
    void startNullEntryInOptionListThrowsNullPointerException() {
        // List with a valid zone followed by a null entry.
        List<String> options = Arrays.asList("UTC", null);
        setField(converterSpy, "firstOption", null);
        setField(converterSpy, "optionList", options);
        assertThrows(NullPointerException.class, () -> converterSpy.start(), "ZoneId.of(null) should throw NullPointerException and be propagated");
    }
}
