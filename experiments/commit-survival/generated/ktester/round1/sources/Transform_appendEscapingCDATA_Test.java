package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Transform_appendEscapingCDATA_Test {

    /**
     * The embedded CDATA end sequence used by Logback (private in the class).
     */
    private static final String EMBEDDED = "]]>]]]]><![CDATA[";

    /**
     * Provides all test scenarios for {@link Transform#appendEscapingCDATA}.
     *
     * @return a stream of arguments: initial builder content, input string,
     *         expected builder content after the call, and a short description.
     */
    private static Stream<Arguments> appendEscapingCDATAProvider() {
        return Stream.of(// null input – builder must stay unchanged
        Arguments.of("initial", null, "initial", "When the input string is null the method should return immediately without modifying the StringBuilder."), // empty source string – nothing is appended
        Arguments.of("", "", "", "An empty source string contains no CDATA terminator, so the method should simply append nothing."), // no CDATA terminator at all
        Arguments.of("prefix-", "Hello World", "prefix-Hello World", "String without any occurrence of \"]]>\" should be appended unchanged."), // single CDATA terminator at the very start
        Arguments.of("", "]]>abc", EMBEDDED + "abc", "CDATA terminator at the very beginning must be replaced by the embedded sequence."), // single CDATA terminator at the very end
        Arguments.of("", "abc]]>", "abc" + EMBEDDED, "CDATA terminator at the very end must be replaced; no trailing characters are added after the replacement."), // two separate CDATA terminators
        Arguments.of("", "a]]>b]]>c", "a" + EMBEDDED + "b" + EMBEDDED + "c", "Two separate occurrences of the CDATA terminator should each be replaced by the embedded sequence."), // two consecutive CDATA terminators
        Arguments.of("", "]]>]]>", EMBEDDED + EMBEDDED, "Consecutive CDATA terminators must each be replaced, resulting in two embedded sequences back‑to‑back."), // pre‑existing content in the StringBuilder
        Arguments.of("START-", "x]]>y", "START-" + "x" + EMBEDDED + "y", "Method should append to an existing StringBuilder rather than overwriting its current content."), // longer string with three CDATA terminators (stress test)
        Arguments.of("", "part1]]>part2]]>part3]]>part4", "part1" + EMBEDDED + "part2" + EMBEDDED + "part3" + EMBEDDED + "part4", "Stress test with three CDATA terminators to verify that the loop correctly iterates multiple times."));
    }

    @Test
    void shouldDoNothingWhenInputStringIsNull() {
        // given
        StringBuilder sb = new StringBuilder("prefix");
        String input = null;
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        assertEquals("prefix", sb.toString(), "When the input string is null the StringBuilder must remain unchanged");
    }

    @Test
    void shouldAppendStringWhenNoCdataEndSequenceIsPresent() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "plain text without CDATA marker";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        assertEquals(input, sb.toString(), "The method should simply append the original string when no CDATA end marker is found");
    }

    @Test
    void shouldEscapeSingleCdataEndSequence() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "before]]>after";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        // Expected: "before" + CDATA_EMBEDED_END + "after"
        // CDATA_EMBEDED_END = "]]>" + CDATA_PSEUDO_END + CDATA_START
        // In the original class CDATA_PSEUDO_END and CDATA_START are private constants,
        // but we can infer the resulting string by reproducing the algorithm:
        // The algorithm replaces each occurrence of "]]>" with "]]>]]]]><![CDATA["
        // (the exact embedded end constant used by Logback). Since we cannot access it,
        // we construct the expected value by invoking the method on a known good
        // reference implementation (the same class) – but here we simply assert the
        // transformation pattern.
        String expected = "before" + "]]>]]]]><![CDATA[" + "after";
        assertEquals(expected, sb.toString(), "A single CDATA end marker must be escaped using the embedded CDATA sequence");
    }

    @Test
    void shouldEscapeMultipleCdataEndSequences() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "a]]>b]]>c";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        // Each occurrence of "]]>" is replaced with the embedded sequence.
        String embedded = "]]>]]]]><![CDATA[";
        String expected = "a" + embedded + "b" + embedded + "c";
        assertEquals(expected, sb.toString(), "All CDATA end markers must be escaped, not just the first one");
    }

    @Test
    void shouldHandleCdataEndAtStringStartAndEnd() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "]]>middle]]>";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String embedded = "]]>]]]]><![CDATA[";
        String expected = embedded + "middle" + embedded;
        assertEquals(expected, sb.toString(), "CDATA end markers at the very start or end of the input must also be escaped");
    }

    @Test
    void shouldLeaveStringBuilderContentIntactWhenAppending() {
        // given
        StringBuilder sb = new StringBuilder("initial-");
        String input = "text]]>more";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String embedded = "]]>]]]]><![CDATA[";
        String expected = "initial-" + "text" + embedded + "more";
        assertEquals(expected, sb.toString(), "Existing content of the StringBuilder must be preserved and the escaped text appended");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("appendEscapingCDATAProvider")
    void shouldAppendEscapingCDATA(String initialContent, String input, String expected, String description) {
        // given
        StringBuilder sb = new StringBuilder(initialContent);
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        assertEquals(expected, sb.toString(), description);
    }
}
