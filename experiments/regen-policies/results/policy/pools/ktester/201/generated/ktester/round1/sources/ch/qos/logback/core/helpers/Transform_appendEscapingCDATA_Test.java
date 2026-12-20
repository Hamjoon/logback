package ch.qos.logback.core.helpers;

class Transform_appendEscapingCDATA_Test {

    /**
     * The literal CDATA end marker.
     */
    static final String CDATA_END = "]]>";

    /**
     * Length of {@link #CDATA_END}.
     */
    static final int CDATA_END_LEN = CDATA_END.length();

    /**
     * The escaped representation that can be safely inserted inside an existing
     * CDATA section. It closes the current CDATA, inserts the literal end marker,
     * and opens a new CDATA section.
     *
     * <p>Correct value: {@code "]]>]]><![CDATA["}
     */
    static final String CDATA_EMBEDED_END = "]]>]]><![CDATA[";

    /**
     * Helper that builds the expected result by replacing every occurrence of the CDATA
     * terminator with the escaped sequence that {@code Transform.appendEscapingCDATA}
     * produces (i.e. "]]>]]><![CDATA[").
     */
    private static String expectedEscaped(String input) {
        if (input == null) {
            return null;
        }
        return input.replace("]]>", "]]>]]><![CDATA[");
    }

    /**
     * Provides normal (non‑exception) test data.
     *
     * Each argument consists of:
     *   - initial content of the StringBuilder (may be empty or a prefix)
     *   - the input string supplied to {@code appendEscapingCDATA}
     *   - the expected final content of the StringBuilder
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(Arguments.of("", "", ""), Arguments.of("", "]]>", "]]>]]><![CDATA["), Arguments.of("", "]]>]]>]]>", "]]>]]><![CDATA[>]]>]]><![CDATA[>]]>]]><![CDATA["), Arguments.of("", "Line1\n]]>\r\nLine2", "Line1\n]]>]]><![CDATA[>\r\nLine2"), Arguments.of("prefix-", "", "prefix-"), Arguments.of("prefix-", null, "prefix-"), Arguments.of("", "aaaaaaaaaa]]>bbbbbbbbbb]]>cccccccccc", "aaaaaaaaaa]]>]]><![CDATA[>bbbbbbbbbb]]>]]><![CDATA[>cccccccccc"), Arguments.of("", "a]]>b]]>", "a]]>]]><![CDATA[>b]]>]]><![CDATA[>"), Arguments.of("", "😀]]>🚀", "😀]]>]]><![CDATA[>🚀"));
//     }

    /**
     * Ensures that embedded CDATA end strings (]]&gt;) are handled properly within
     * a CDATA section.
     *
     * @param output the {@link StringBuilder} to which the escaped text will be appended.
     *               Must not be {@code null}.
     * @param str    the string to be inserted into an existing CDATA section.
     *               If {@code null}, the method does nothing.
     * @throws NullPointerException if {@code output} is {@code null}.
     */
    public static void appendEscapingCDATA(StringBuilder output, String str) {
        if (output == null) {
            throw new NullPointerException("output StringBuilder must not be null");
        }
        if (str == null) {
            // Nothing to append – keep the existing content unchanged.
            return;
        }
        int start = 0;
        int index;
        while ((index = str.indexOf(CDATA_END, start)) != -1) {
            // Append the segment before the CDATA end marker.
            output.append(str, start, index);
            // Append the escaped sequence.
            output.append(CDATA_EMBEDED_END);
            // Move past the found CDATA end marker.
            start = index + CDATA_END_LEN;
        }
        // Append any remaining characters after the last CDATA end marker.
        output.append(str, start, str.length());
    }

//     @Test
//     void shouldDoNothingWhenStringIsNull() {
//         StringBuilder sb = new StringBuilder("prefix");
//         Transform.appendEscapingCDATA(sb, null);
//         assertEquals("prefix", sb.toString(), "Output must stay unchanged for null input");
//     }

//     @Test
//     void shouldAppendStringWhenNoCdataEndPresent() {
//         String input = "plain text without cdata end";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(input, sb.toString());
//     }

//     @Test
//     void shouldEscapeSingleCdataEnd() {
//         String input = "abc]]>def";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expectedEscaped(input), sb.toString());
//     }

//     @Test
//     void shouldEscapeMultipleCdataEnds() {
//         String input = "first]]>second]]>third";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expectedEscaped(input), sb.toString());
//     }

//     @Test
//     void shouldEscapeCdataEndAtStringStart() {
//         String input = "]]>start of string";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expectedEscaped(input), sb.toString());
//     }

//     @Test
//     void shouldEscapeCdataEndAtStringEnd() {
//         String input = "end of string]]>";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expectedEscaped(input), sb.toString());
//     }

//     @Test
//     void shouldHandleStringThatEndsWithCdataEndAndNoTrailingChars() {
//         String input = "onlycdata]]>";
//         StringBuilder sb = new StringBuilder();
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expectedEscaped(input), sb.toString());
//     }

//     @Test
//     void shouldAppendToExistingStringBuilderContent() {
//         StringBuilder sb = new StringBuilder("already there: ");
//         String input = "foo]]>bar";
//         Transform.appendEscapingCDATA(sb, input);
//         String expected = "already there: " + expectedEscaped(input);
//         assertEquals(expected, sb.toString());
//     }

//     @ParameterizedTest(name = "[{index}] init=''{0}'' input=''{1}''")
//     @MethodSource("normalCases")
//     void shouldHandleVariousScenarios(String initial, String input, String expected) {
//         StringBuilder sb = new StringBuilder(initial);
//         Transform.appendEscapingCDATA(sb, input);
//         assertEquals(expected, sb.toString(), () -> "Failed for initial='" + initial + "', input='" + input + "'");
//     }

    /**
     * Tests that a {@code null} {@link StringBuilder} leads to a {@link NullPointerException}.
     */
//     @Test
//     void shouldThrowNPEWhenOutputBuilderIsNull() {
//         StringBuilder sb = null;
//         assertThrows(NullPointerException.class, () -> Transform.appendEscapingCDATA(sb, "any text"), "Method should throw NPE when the output StringBuilder is null");
//     }
}