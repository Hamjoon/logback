package ch.qos.logback.core.helpers;

class Transform_appendEscapingCDATA_Test {

    /**
     * The embedded CDATA end sequence used by Logback (private in the class).
     */
    private static final String EMBEDDED = "]]>]]]]><![CDATA[";

    /**
     * The CDATA end marker.
     */
    private static final String CDATA_END = "]]>";

    /**
     * Length of {@link #CDATA_END}.
     */
    private static final int CDATA_END_LEN = CDATA_END.length();

    /**
     * The embedded CDATA end sequence used by Logback.
     *
     * <p>It consists of:
     * <ul>
     *   <li>the original CDATA end {@code "]]>"}</li>
     *   <li>the CDATA pseudo‑end {@code "]]]]>"}</li>
     *   <li>the CDATA start marker {@code "<![CDATA["}</li>
     * </ul>
     *
     * The resulting string is {@code "]]>]]]]><![CDATA["}.
     */
    private static final String CDATA_EMBEDED_END = "]]>]]]]><![CDATA[";

    /**
     * Provides all test scenarios for {@link Transform#appendEscapingCDATA}.
     *
     * @return a stream of arguments: initial builder content, input string,
     *         expected builder content after the call, and a short description.
     */
//     private static Stream<Arguments> appendEscapingCDATAProvider() {
//         return Stream.of(Arguments.of("initial", null, "initial", "When the input string is null the method should return immediately without modifying the StringBuilder."), Arguments.of("", "", "", "An empty source string contains no CDATA terminator, so the method should simply append nothing."), Arguments.of("prefix-", "Hello World", "prefix-Hello World", "String without any occurrence of \"]]>\" should be appended unchanged."), Arguments.of("", "]]>abc", EMBEDDED + "abc", "CDATA terminator at the very beginning must be replaced by the embedded sequence."), Arguments.of("", "abc]]>", "abc" + EMBEDDED, "CDATA terminator at the very end must be replaced; no trailing characters are added after the replacement."), Arguments.of("", "a]]>b]]>c", "a" + EMBEDDED + "b" + EMBEDDED + "c", "Two separate occurrences of the CDATA terminator should each be replaced by the embedded sequence."), Arguments.of("", "]]>]]>", EMBEDDED + EMBEDDED, "Consecutive CDATA terminators must each be replaced, resulting in two embedded sequences back‑to‑back."), Arguments.of("START-", "x]]>y", "START-" + "x" + EMBEDDED + "y", "Method should append to an existing StringBuilder rather than overwriting its current content."), Arguments.of("", "part1]]>part2]]>part3]]>part4", "part1" + EMBEDDED + "part2" + EMBEDDED + "part3" + EMBEDDED + "part4", "Stress test with three CDATA terminators to verify that the loop correctly iterates multiple times."));
//     }

    /**
     * Ensures that embedded CDATA end strings ("]]>") are handled properly within
     * a CDATA section.
     *
     * <p>The caller is responsible for writing the opening {@code "<![CDATA["}
     * and the final {@code "]]>"} of the CDATA section.  This method only
     * escapes any inner occurrences of {@code "]]>"} by replacing them with the
     * embedded sequence defined by {@link #CDATA_EMBEDED_END}.
     *
     * @param output the {@link StringBuilder} to which the transformed text is appended
     * @param str    the input string that will be inserted into an existing CDATA section
     */
    public static void appendEscapingCDATA(StringBuilder output, String str) {
        // Guard against a null input – nothing to do.
        if (str == null) {
            return;
        }
        int start = 0;
        int idx;
        // Scan the input for every occurrence of the CDATA end marker.
        while ((idx = str.indexOf(CDATA_END, start)) != -1) {
            // Append the segment before the marker.
            output.append(str, start, idx);
            // Append the embedded replacement.
            output.append(CDATA_EMBEDED_END);
            // Move the start position past the marker we just processed.
            start = idx + CDATA_END_LEN;
        }
        // Append any remaining characters after the last marker (or the whole
        // string if no marker was found).
        output.append(str, start, str.length());
    }

//     @Test
//     void shouldDoNothingWhenInputStringIsNull() {
//         // given
//         StringBuilder sb = new StringBuilder("prefix");
//         String input = null;
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         assertEquals("prefix", sb.toString(), "When the input string is null the StringBuilder must remain unchanged");
//     }

//     @Test
//     void shouldAppendStringWhenNoCdataEndSequenceIsPresent() {
//         // given
//         StringBuilder sb = new StringBuilder();
//         String input = "plain text without CDATA marker";
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         assertEquals(input, sb.toString(), "The method should simply append the original string when no CDATA end marker is found");
//     }

//     @Test
//     void shouldEscapeSingleCdataEndSequence() {
//         // given
//         StringBuilder sb = new StringBuilder();
//         String input = "before]]>after";
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         String expected = "before" + EMBEDDED + "after";
//         assertEquals(expected, sb.toString(), "A single CDATA end marker must be escaped using the embedded CDATA sequence");
//     }

//     @Test
//     void shouldEscapeMultipleCdataEndSequences() {
//         // given
//         StringBuilder sb = new StringBuilder();
//         String input = "a]]>b]]>c";
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         String expected = "a" + EMBEDDED + "b" + EMBEDDED + "c";
//         assertEquals(expected, sb.toString(), "All CDATA end markers must be escaped, not just the first one");
//     }

//     @Test
//     void shouldHandleCdataEndAtStringStartAndEnd() {
//         // given
//         StringBuilder sb = new StringBuilder();
//         String input = "]]>middle]]>";
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         String expected = EMBEDDED + "middle" + EMBEDDED;
//         assertEquals(expected, sb.toString(), "CDATA end markers at the very start or end of the input must also be escaped");
//     }

//     @Test
//     void shouldLeaveStringBuilderContentIntactWhenAppending() {
//         // given
//         StringBuilder sb = new StringBuilder("initial-");
//         String input = "text]]>more";
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         String expected = "initial-" + "text" + EMBEDDED + "more";
//         assertEquals(expected, sb.toString(), "Existing content of the StringBuilder must be preserved and the escaped text appended");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("appendEscapingCDATAProvider")
//     void shouldAppendEscapingCDATA(String initialContent, String input, String expected, String description) {
//         // given
//         StringBuilder sb = new StringBuilder(initialContent);
//         // when
//         Transform.appendEscapingCDATA(sb, input);
//         // then
//         assertEquals(expected, sb.toString(), description);
//     }
}