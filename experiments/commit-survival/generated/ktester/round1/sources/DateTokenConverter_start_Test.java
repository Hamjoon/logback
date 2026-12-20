package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.DateTimeException;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_start_Test {

    /**
     * Test‑specific subclass that makes the protected option accessors
     * configurable for the tests.
     */
    private static class TestableDateTokenConverter<T> extends DateTokenConverter<T> {

        private String firstOption;

        private List<String> optionList;

        /**
         * Override with the same (public) visibility as in {@link DynamicConverter}.
         */
        @Override
        public void setOptionList(List<String> list) {
            this.optionList = list;
        }

        public void setFirstOption(String opt) {
            this.firstOption = opt;
        }

        /**
         * Override with the same (public) visibility as in {@link DynamicConverter}.
         */
        @Override
        public String getFirstOption() {
            return firstOption;
        }

        @Override
        protected List<String> getOptionList() {
            return optionList;
        }
    }

    /* --------------------------------------------------------------
     * Helper to obtain the private CachingDateFormatter (cdf) field.
     * -------------------------------------------------------------- */
    private static Object getCdf(DateTokenConverter<?> converter) throws Exception {
        Field f = DateTokenConverter.class.getDeclaredField("cdf");
        f.setAccessible(true);
        return f.get(converter);
    }

    /**
     * Scenario 1: No options supplied.
     * Expected: default date pattern is used, primary flag stays true,
     * and no ZoneId is set.
     */
//     @Test
//     void start_whenNoOptions_thenUsesDefaultPatternAndPrimary() {
//         TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
//         converter.setFirstOption(null);
//         converter.setOptionList(null);
//         converter.start();
//         assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern(), "Date pattern should fall back to the default");
//         assertNull(converter.getZoneId(), "ZoneId should be null when not supplied");
//         assertTrue(converter.isPrimary(), "Converter should be primary when AUX token is absent");
//         assertNotNull(getCdf(converter));
//     }

    /**
     * Scenario 2: Only a custom date pattern is supplied as the first option.
     * Expected: the custom pattern is stored, primary remains true, no ZoneId.
     */
//     @Test
//     void start_whenCustomPatternOnly_thenUsesCustomPattern() {
//         String customPattern = "yyyy/MM/dd HH:mm:ss.SSS";
//         TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
//         converter.setFirstOption(customPattern);
//         converter.setOptionList(null);
//         converter.start();
//         assertEquals(customPattern, converter.getDatePattern(), "Date pattern should be the custom one supplied");
//         assertNull(converter.getZoneId(), "ZoneId should be null when not supplied");
//         assertTrue(converter.isPrimary(), "Converter should stay primary without AUX token");
//         assertNotNull(getCdf(converter));
//     }

    /**
     * Scenario 3: AUX token is present among the options.
     * Expected: primary flag becomes false, other settings unchanged.
     */
//     @Test
//     void start_whenAuxTokenPresent_thenIsNotPrimary() {
//         String customPattern = "yyyy-MM-dd";
//         List<String> options = Arrays.asList(customPattern, "AUX");
//         TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
//         converter.setFirstOption(customPattern);
//         converter.setOptionList(options);
//         converter.start();
//         assertEquals(customPattern, converter.getDatePattern(), "Date pattern should be the first option");
//         assertNull(converter.getZoneId(), "ZoneId should be null when not supplied");
//         assertFalse(converter.isPrimary(), "Converter should be non‑primary when AUX token is present");
//         assertNotNull(getCdf(converter));
//     }

    /**
     * Scenario 4: A valid ZoneId string is supplied after the first option.
     * Expected: the ZoneId is parsed and stored.
     */
//     @Test
//     void start_whenZoneIdOptionProvided_thenZoneIdIsSet() {
//         String customPattern = "dd MMM yyyy";
//         String zone = "America/New_York";
//         List<String> options = Arrays.asList(customPattern, zone);
//         TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
//         converter.setFirstOption(customPattern);
//         converter.setOptionList(options);
//         converter.start();
//         assertEquals(customPattern, converter.getDatePattern(), "Date pattern should be the first option");
//         assertEquals(ZoneId.of(zone), converter.getZoneId(), "ZoneId should be parsed from the option string");
//         assertTrue(converter.isPrimary(), "Converter should remain primary when AUX token is absent");
//         assertNotNull(getCdf(converter));
//     }

    /**
     * Scenario 5: Combination of custom pattern, AUX token and ZoneId.
     * Expected: custom pattern is used, primary is false, ZoneId is set.
     */
//     @Test
//     void start_whenPatternAuxAndZoneProvided_thenAllFieldsSetCorrectly() {
//         String customPattern = "HH:mm:ss";
//         String zone = "Europe/Paris";
//         List<String> options = Arrays.asList(customPattern, "AUX", zone);
//         TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
//         converter.setFirstOption(customPattern);
//         converter.setOptionList(options);
//         converter.start();
//         assertEquals(customPattern, converter.getDatePattern(), "Date pattern should be the first option");
//         assertEquals(ZoneId.of(zone), converter.getZoneId(), "ZoneId should be correctly parsed");
//         assertFalse(converter.isPrimary(), "Converter should be non‑primary because AUX token is present");
//         assertNotNull(getCdf(converter));
//     }

    @Test
    void start_defaultPatternAndNoOptions() throws Exception {
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(null);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertTrue(converter.isPrimary());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_customPatternWithoutOptionList() throws Exception {
        String pattern = "dd/MMM/yyyy";
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(pattern);
        converter.setOptionList(null);
        converter.start();
        assertEquals(pattern, converter.getDatePattern());
        assertTrue(converter.isPrimary());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_auxiliaryTokenOnly() throws Exception {
        List<String> options = Collections.singletonList("AUX");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertFalse(converter.isPrimary());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_validZoneIdOnly() throws Exception {
        List<String> options = Collections.singletonList("UTC");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertTrue(converter.isPrimary());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_mixedAuxTokenAndZoneId() throws Exception {
        List<String> options = Arrays.asList("AUX", "America/New_York");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertFalse(converter.isPrimary());
        assertEquals(ZoneId.of("America/New_York"), converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_invalidZoneIdThrowsException() {
        List<String> options = Collections.singletonList("INVALID_ZONE");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        assertThrows(DateTimeException.class, converter::start, "Invalid zone identifier should propagate DateTimeException");
    }

    @Test
    void start_optionListNullButFirstOptionPresent() throws Exception {
        String pattern = "dd-MM-yyyy";
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(pattern);
        converter.setOptionList(null);
        converter.start();
        assertEquals(pattern, converter.getDatePattern());
        assertTrue(converter.isPrimary());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_emptyOptionListNonNull() throws Exception {
        List<String> empty = Collections.emptyList();
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(empty);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertTrue(converter.isPrimary());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_multipleZoneIdentifiersLastOneWins() throws Exception {
        List<String> options = Arrays.asList("America/New_York", "Europe/Paris");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertEquals(ZoneId.of("Europe/Paris"), converter.getZoneId(), "The last zone identifier should overwrite previous ones");
        assertTrue(converter.isPrimary());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_auxTokenCaseInsensitivity() throws Exception {
        List<String> options = Collections.singletonList("aUx");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertFalse(converter.isPrimary(), "Token should be recognised case‑insensitively");
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_duplicateAuxTokens() throws Exception {
        List<String> options = Arrays.asList("AUX", "aux");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertFalse(converter.isPrimary(), "Primary must stay false after duplicate AUX tokens");
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_customPatternWithAuxAndZoneId() throws Exception {
        String pattern = "dd/MM/yyyy";
        String zone = "Asia/Tokyo";
        List<String> options = Arrays.asList("AUX", zone);
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(pattern);
        converter.setOptionList(options);
        converter.start();
        assertEquals(pattern, converter.getDatePattern());
        assertEquals(ZoneId.of(zone), converter.getZoneId());
        assertFalse(converter.isPrimary());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_customPatternWithMultipleZonesLastWins() throws Exception {
        String pattern = "dd-MM-yyyy";
        List<String> options = Arrays.asList("UTC", "Australia/Sydney");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(pattern);
        converter.setOptionList(options);
        converter.start();
        assertEquals(pattern, converter.getDatePattern());
        assertEquals(ZoneId.of("Australia/Sydney"), converter.getZoneId(), "Last zone identifier should be stored");
        assertTrue(converter.isPrimary());
        assertNotNull(getCdf(converter));
    }

    @Test
    void start_invalidZoneAfterValidZoneThrowsException() {
        List<String> options = Arrays.asList("UTC", "BAD_ZONE");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        assertThrows(DateTimeException.class, converter::start, "Exception from invalid zone must propagate even after a valid one");
    }

    @Test
    void start_invalidZoneWithCustomPatternThrowsException() {
        String pattern = "yyyyMMdd";
        List<String> options = Collections.singletonList("NOT_A_ZONE");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(pattern);
        converter.setOptionList(options);
        assertThrows(DateTimeException.class, converter::start, "Invalid zone after a custom pattern should propagate DateTimeException");
    }

    @Test
    void start_auxTokenAfterValidZonePrimaryFlagFalse() throws Exception {
        List<String> options = Arrays.asList("Europe/London", "AUX");
        TestableDateTokenConverter<Object> converter = new TestableDateTokenConverter<>();
        converter.setFirstOption(null);
        converter.setOptionList(options);
        converter.start();
        assertEquals(ZoneId.of("Europe/London"), converter.getZoneId(), "ZoneId should be set before AUX token is processed");
        assertFalse(converter.isPrimary(), "Primary flag must be false after processing AUX token");
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertNotNull(getCdf(converter));
    }
}