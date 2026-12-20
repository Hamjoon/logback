package ch.qos.logback.core.util;

import java.text.DateFormatSymbols;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class CharSequenceToRegexMapper_getRegexForShortMonths_Test {

    /**
     * The mapper instance under test.
     */
    private CharSequenceToRegexMapper mapper;

    /**
     * Preserve the original default locale so we can restore it after the tests.
     */
    private static Locale originalDefaultLocale;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the JVM's default locale once for the whole test suite.
        originalDefaultLocale = Locale.getDefault();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mapper with the current default locale.
        mapper = new CharSequenceToRegexMapper();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the default locale to the original value after each test.
        Locale.setDefault(originalDefaultLocale);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default locale for any other test suites that may run later.
        Locale.setDefault(originalDefaultLocale);
    }

    /**
     * Parameter source that supplies a set of locales known to have distinct short month
     * representations. The list includes locales with non‑ASCII characters and a locale
     * (KOREA) that contains empty strings in its month array.
     */
    static Stream<Locale> localeProvider() {
        return Stream.of(
                // English (US)
                Locale.US,
                // German
                Locale.GERMANY,
                // French
                Locale.FRANCE,
                // Japanese
                Locale.JAPAN,
                // Korean – contains empty strings for some months
                Locale.KOREA);
    }

    @Test
    void getRegexForShortMonths_matchesAllShortMonthNames() {
        // GIVEN
        String regex = mapper.getRegexForShortMonths();
        String[] shortMonths = DateFormatSymbols.getInstance().getShortMonths();
        // WHEN / THEN – each short month name should be accepted by the regex
        for (String month : shortMonths) {
            // Some locales (e.g., Korean) contain empty strings; skip those as they are
            // not relevant for this test (the default locale is forced to US).
            if (month.isEmpty()) {
                continue;
            }
            assertTrue(Pattern.matches(regex, month),
                    () -> "Regex [" + regex + "] should match short month [" + month + "]");
        }
    }

    @Test
    void getRegexForShortMonths_doesNotMatchUnrelatedStrings() {
        // GIVEN
        String regex = mapper.getRegexForShortMonths();
        // THEN – a string that is not a short month must not match
        assertFalse(Pattern.matches(regex, "XYZ"),
                () -> "Regex [" + regex + "] must not match unrelated string \"XYZ\"");
        assertFalse(Pattern.matches(regex, ""),
                () -> "Regex [" + regex + "] must not match the empty string");
    }

    /**
     * For each locale, verify that the regex returned by {@code getRegexForShortMonths()}
     * matches every non‑empty short month name and rejects unrelated strings.
     *
     * @param locale the locale under test
     */
    @ParameterizedTest
    @MethodSource("localeProvider")
    void getRegexForShortMonths_matchesLocaleSpecificMonths(Locale locale) {
        // GIVEN – switch the JVM default locale for the duration of this test case
        Locale.setDefault(locale);
        // re‑create to pick up the new locale
        mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();
        // Retrieve the short month array for the *current* default locale (which is the one we set)
        String[] shortMonths = DateFormatSymbols.getInstance().getShortMonths();
        // WHEN / THEN – each non‑empty short month name should be accepted by the regex
        for (String month : shortMonths) {
            if (month == null || month.isEmpty()) {
                // Some locales (e.g., Korean) contain empty entries; they are not expected to match.
                continue;
            }
            assertTrue(Pattern.matches(regex, month),
                    () -> String.format("Locale %s: regex [%s] should match short month [%s]",
                            locale, regex, month));
        }
        // AND – a few unrelated strings must not match
        assertFalse(Pattern.matches(regex, "XYZ"),
                () -> String.format("Locale %s: regex [%s] must not match unrelated string \"XYZ\"",
                        locale, regex));
        assertFalse(Pattern.matches(regex, ""),
                () -> String.format("Locale %s: regex [%s] must not match the empty string",
                        locale, regex));
    }

    /**
     * Legacy test that explicitly uses the US locale. This mirrors the original test
     * that was provided in the starter code and serves as a sanity‑check for the
     * default behaviour.
     */
    @Test
    void getRegexForShortMonths_matchesAllShortMonthNames_USLocale() {
        // GIVEN – force US locale (already set in @BeforeEach, but be explicit)
        Locale.setDefault(Locale.US);
        mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();
        String[] shortMonths = DateFormatSymbols.getInstance().getShortMonths();
        // WHEN / THEN – each short month name should be accepted by the regex
        for (String month : shortMonths) {
            if (month.isEmpty()) {
                // US locale does not have empty month strings, but guard anyway
                continue;
            }
            assertTrue(Pattern.matches(regex, month),
                    () -> "Regex [" + regex + "] should match short month [" + month + "]");
        }
    }

    /**
     * Additional negative test to ensure that the regex does not erroneously match
     * strings that are substrings of valid month names or contain extra characters.
     */
    @Test
    void getRegexForShortMonths_doesNotMatchPartialOrExtendedStrings() {
        // GIVEN
        Locale.setDefault(Locale.US);
        mapper = new CharSequenceToRegexMapper();
        String regex = mapper.getRegexForShortMonths();
        // THEN – partial matches should fail (Pattern.matches requires full match)
        assertFalse(Pattern.matches(regex, "Jan "), "Trailing space should not match");
        assertFalse(Pattern.matches(regex, " Jan"), "Leading space should not match");
        assertFalse(Pattern.matches(regex, "JanFeb"), "Concatenated months should not match");
        assertFalse(Pattern.matches(regex, "J"), "Single character should not match");
    }
}