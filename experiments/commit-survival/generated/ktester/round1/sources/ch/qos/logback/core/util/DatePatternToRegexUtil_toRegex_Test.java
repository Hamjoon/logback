package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link DatePatternToRegexUtil}.
 */
class DatePatternToRegexUtil_toRegex_Test {

    /* --------------------------------------------------------------------- *
     *  Parameter sources for the parameterized tests
     * --------------------------------------------------------------------- */

    static Stream<Arguments> simpleDatePatterns() {
        return Stream.of(
                arguments("yyyy-MM-dd",
                        "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$",
                        "Standard ISO date pattern with year, month and day tokens."),
                arguments("dd/MM/yy",
                        "^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{2}$",
                        "Pattern using two‑digit year and '/' as literal separator.")
        );
    }

    static Stream<Arguments> timePatterns() {
        return Stream.of(
                arguments("HH:mm:ss",
                        "^(?:([01][0-9]|2[0-3]):[0-5][0-9]:[0-5][0-9])$",
                        "Pattern with hour, minute and second tokens separated by colons."),
                arguments("yyyyMMddHHmmssSSS",
                        "^\\d{4}(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01])([01][0-9]|2[0-3])[0-5][0-9][0-5][0-9]\\d{3}$",
                        "Full timestamp pattern combining year, month, day, hour, minute, second and millisecond tokens without separators.")
        );
    }

    static Stream<Arguments> literalAndQuotingHandling() {
        return Stream.of(
                arguments("'Date:' yyyy/MM/dd",
                        "^Date:\\s\\d{4}/(0[1-9]|1[0-2])/(0[1-9]|[12][0-9]|3[01])$",
                        "Pattern containing a quoted literal \"Date:\" followed by a space and a standard ISO date."),
                arguments("''yyyy''",
                        "^'\\d{4}'$",
                        "Pattern using double single‑quotes to represent a literal single‑quote before and after a year token."),
                arguments("yyyyXMM",
                        "^\\d{4}X(0[1-9]|1[0-2])$",
                        "Pattern containing an unsupported character 'X' between two valid tokens; treated as a literal.")
        );
    }

    static Stream<Arguments> edgeCasesAndMinimalPatterns() {
        return Stream.of(
                arguments("", "^$", "Empty pattern should produce an empty regex that still respects start‑and‑end anchors."),
                arguments("M/d/yy",
                        "^(0?[1-9]|1[0-2])/(0?[1-9]|[12][0-9]|3[01])/\\d{2}$",
                        "Pattern with single‑character month and day tokens (non‑padded) and a two‑digit year.")
        );
    }

    static Stream<Arguments> unmatchedQuoting() {
        return Stream.of(
                arguments("'yyyy-MM-dd", IllegalArgumentException.class,
                        "A pattern that starts a quoted literal with a single quote but never closes it should cause IllegalArgumentException."),
                arguments("yyyy-MM-dd'", IllegalArgumentException.class,
                        "A pattern that ends with an unmatched closing quote should also trigger IllegalArgumentException.")
        );
    }

    static Stream<Arguments> unsupportedTokenHandling() {
        return Stream.of(
                arguments("yyyy-Q-dd", IllegalArgumentException.class,
                        "The token 'Q' (quarter) is not supported; tokenizer should reject it."),
                arguments("yy@@MM", IllegalArgumentException.class,
                        "The token '@@' is not a valid date‑format symbol; utility should raise IllegalArgumentException.")
        );
    }

    static Stream<Arguments> invalidLiteralEscapeSequences() {
        return Stream.of(
                arguments("'''", IllegalArgumentException.class,
                        "Three consecutive single quotes produce an empty quoted literal followed by an unmatched quote; should throw IllegalArgumentException."),
                arguments("'", IllegalArgumentException.class,
                        "A pattern consisting of a single quote only is an incomplete literal and must raise IllegalArgumentException.")
        );
    }

    /* --------------------------------------------------------------------- *
     *  Simple unit tests
     * --------------------------------------------------------------------- */

    @Test
    void toRegex_givenEmptyPattern_returnsEmptyString() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertNotNull(regex, "Resulting regex should never be null");
        assertEquals("", regex, "Empty pattern must produce an empty regex");
    }

    @Test
    void toRegex_givenYearPattern_returnsFourDigits() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertEquals("\\d{4}", regex, "Pattern \"yyyy\" should be converted to a regex matching exactly four digits");
    }

    @Test
    void toRegex_givenIsoDatePattern_returnsExpectedRegex() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex,
                "Pattern \"yyyy-MM-dd\" should be converted to a regex matching a full ISO date");
    }

    @Test
    void toRegex_givenTimePattern_returnsExpectedRegex() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("HH:mm:ss");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertEquals("\\d{2}:\\d{2}:\\d{2}", regex,
                "Pattern \"HH:mm:ss\" should be converted to a regex matching a time stamp");
    }

    @Test
    void toRegex_givenDateTimePattern_returnsCombinedRegex() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy/MM/dd HH:mm");
        String regex = util.toRegex();
        assertNotNull(regex);
        assertEquals("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}", regex,
                "Pattern \"yyyy/MM/dd HH:mm\" should be converted to a regex matching a combined date‑time string");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleDatePatterns")
    void toRegex_simpleDatePatterns(String pattern, String expectedRegex, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String actual = util.toRegex();
        assertNotNull(actual, "Resulting regex must not be null");
        assertEquals(expectedRegex, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timePatterns")
    void toRegex_timePatterns(String pattern, String expectedRegex, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String actual = util.toRegex();
        assertNotNull(actual);
        assertEquals(expectedRegex, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("literalAndQuotingHandling")
    void toRegex_literalAndQuotingHandling(String pattern, String expectedRegex, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String actual = util.toRegex();
        assertNotNull(actual);
        assertEquals(expectedRegex, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCasesAndMinimalPatterns")
    void toRegex_edgeCasesAndMinimalPatterns(String pattern, String expectedRegex, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        String actual = util.toRegex();
        assertNotNull(actual);
        assertEquals(expectedRegex, actual, description);
    }

    @Test
    void toRegex_nullPattern_throwsNullPointerException() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(null);
        assertThrows(NullPointerException.class, util::toRegex,
                "Constructing with a null pattern should cause NullPointerException during tokenisation.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unmatchedQuoting")
    void toRegex_unmatchedQuoting(String pattern, Class<? extends Exception> expectedException, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        assertThrows(expectedException, util::toRegex, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTokenHandling")
    void toRegex_unsupportedTokenHandling(String pattern, Class<? extends Exception> expectedException, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        assertThrows(expectedException, util::toRegex, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidLiteralEscapeSequences")
    void toRegex_invalidLiteralEscapeSequences(String pattern, Class<? extends Exception> expectedException, String description) {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        assertThrows(expectedException, util::toRegex, description);
    }
}