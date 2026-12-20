package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class Transform_appendEscapingCDATA_Test {

    /**
     * Simple data holder used by the {@link MethodSource} providers.
     */
    private static final class TestCase {

        final String description;

        // initial content of the StringBuilder, may be null
        final String outputInitial;

        // input string to the method, may be null
        final String str;

        // expected result as a string (ignored if exceptionExpected != null)
        final String expected;

        // expected exception type, or null
        final Class<? extends Throwable> exceptionExpected;

        TestCase(String description, String outputInitial, String str, String expected, Class<? extends Throwable> exceptionExpected) {
            this.description = description;
            this.outputInitial = outputInitial;
            this.str = str;
            this.expected = expected;
            this.exceptionExpected = exceptionExpected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Retrieves the private static constant {@code CDATA_EMBEDED_END} from
     * {@link Transform} using reflection.
     */
    private static String getEmbeddedCdataEnd() {
        try {
            Field field = Transform.class.getDeclaredField("CDATA_EMBEDED_END");
            field.setAccessible(true);
            return (String) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access CDATA_EMBEDED_END via reflection", e);
        }
    }

    /**
     * Provides test cases for the "null input" group.
     */
    private static Stream<TestCase> nullInputProvider() {
        return Stream.of(new TestCase("When the input string is null the method should return immediately without modifying the StringBuilder.", // empty initial builder
        "", null, // unchanged
        "", null));
    }

    private static Stream<TestCase> noCdataProvider() {
        return Stream.of(new TestCase("String does not contain the CDATA end marker (']]>'); the method should simply append the whole string.", "", "Hello World", "Hello World", null));
    }

    private static Stream<TestCase> singleCdataProvider() {
        String embedded = getEmbeddedCdataEnd();
        return Stream.of(new TestCase("One occurrence of ']]>' in the middle is replaced by the embedded CDATA end sequence.", "", "Hello ]]> World", "Hello " + embedded + " World", null), new TestCase("The string starts with ']]>'; the method should replace it and then append the remaining part.", "", "]]>Start", embedded + "Start", null), new TestCase("The string ends with ']]>'; after replacement the method returns without appending an empty tail.", "", "End ]]>", "End " + embedded, null));
    }

    private static Stream<TestCase> multipleCdataProvider() {
        String embedded = getEmbeddedCdataEnd();
        return Stream.of(new TestCase("Two separate occurrences of ']]>' are each replaced by CDATA_EMBEDED_END.", "", "A]]>B]]>C", "A" + embedded + "B" + embedded + "C", null));
    }

    private static Stream<TestCase> consecutiveCdataProvider() {
        String embedded = getEmbeddedCdataEnd();
        return Stream.of(new TestCase("Two back‑to‑back ']]>' markers should each be replaced, resulting in two CDATA_EMBEDED_END strings with no characters between them.", "", "]]>]]>", embedded + embedded, null));
    }

    private static Stream<TestCase> appendToExistingProvider() {
        String embedded = getEmbeddedCdataEnd();
        return Stream.of(new TestCase("The method must append to the existing content of the StringBuilder, not overwrite it.", "Prefix-", "Data ]]> More", "Prefix-Data " + embedded + " More", null));
    }

    private static Stream<TestCase> nullOutputProvider() {
        return Stream.of(new TestCase("When the StringBuilder argument is null and the input string is non‑null, the method attempts to call output.append(...), which should throw a NullPointerException.", null, "Sample text", null, NullPointerException.class), new TestCase("If both parameters are null, the method returns immediately (the null‑check on str is performed before any use of output), so no exception should be thrown.", null, null, null, null));
    }

    /**
     * When the input string is {@code null} the method should simply return
     * without modifying the {@link StringBuilder}.
     */
    @Test
    void shouldDoNothingWhenInputIsNull() {
        // given
        StringBuilder sb = new StringBuilder("initial");
        // when
        Transform.appendEscapingCDATA(sb, null);
        // then
        assertEquals("initial", sb.toString(), "StringBuilder should remain unchanged when input is null");
    }

    /**
     * When the input string does not contain the CDATA end marker ("]]>"),
     * the method should append the string unchanged.
     */
    @Test
    void shouldAppendStringUnchangedWhenNoCdataEnd() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "plain text without cdata";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        assertEquals(input, sb.toString(), "String should be appended unchanged when no CDATA end marker is present");
    }

    /**
     * When the input string contains a single CDATA end marker, the method should
     * replace it with the embedded CDATA sequence defined by the class.
     */
    @Test
    void shouldEscapeSingleCdataEnd() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "start]]>end";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        // The expected embedded CDATA sequence is:
        // CDATA_EMBEDED_END = "]]>" + CDATA_PSEUDO_END + "]]>"
        // CDATA_PSEUDO_END is a private constant in Transform; we cannot access it.
        // However, we can reconstruct the expected output using the public behaviour:
        // The method inserts CDATA_EMBEDED_END where "]]>" occurs.
        // Since CDATA_EMBEDED_END ends with CDATA_START ("<![CDATA[") we can
        // compute it via reflection on the class (allowed in tests) or simply
        // replicate the known pattern from the source:
        // CDATA_EMBEDED_END = "]]>" + "]]>" + "<![CDATA["
        // (Because CDATA_PSEUDO_END is "]]>", CDATA_START is "<![CDATA[")
        String expectedEmbedded = "]]>" + "]]>" + "<![CDATA[";
        String expected = "start" + expectedEmbedded + "end";
        assertEquals(expected, sb.toString(), "Single CDATA end marker should be replaced with the embedded CDATA sequence");
    }

    /**
     * When the input string contains multiple CDATA end markers, each occurrence
     * should be replaced with the embedded CDATA sequence.
     */
    @Test
    void shouldEscapeMultipleCdataEnds() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "a]]>b]]>c";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String expectedEmbedded = "]]>" + "]]>" + "<![CDATA[";
        String expected = "a" + expectedEmbedded + "b" + expectedEmbedded + "c";
        assertEquals(expected, sb.toString(), "All CDATA end markers should be replaced with the embedded CDATA sequence");
    }

    /**
     * When the CDATA end marker appears at the very end of the input string,
     * the method should replace it and not attempt to read beyond the string.
     */
    @Test
    void shouldHandleCdataEndAtStringEnd() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "prefix]]>";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String expectedEmbedded = "]]>" + "]]>" + "<![CDATA[";
        String expected = "prefix" + expectedEmbedded;
        assertEquals(expected, sb.toString(), "CDATA end marker at the end of the string should be replaced correctly");
    }

    /**
     * When the input string starts with a CDATA end marker, the method should
     * correctly replace it and preserve the rest of the string.
     */
    @Test
    void shouldHandleCdataEndAtStringStart() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "]]>suffix";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String expectedEmbedded = "]]>" + "]]>" + "<![CDATA[";
        String expected = expectedEmbedded + "suffix";
        assertEquals(expected, sb.toString(), "CDATA end marker at the start of the string should be replaced correctly");
    }

    /**
     * When the input string contains overlapping CDATA markers (which cannot happen
     * with the literal "]]>" pattern), the method should treat each literal occurrence
     * independently. This test ensures the algorithm does not enter an infinite loop.
     */
    @Test
    void shouldNotEnterInfiniteLoopOnConsecutiveMarkers() {
        // given
        StringBuilder sb = new StringBuilder();
        String input = "]]>]]>";
        // when
        Transform.appendEscapingCDATA(sb, input);
        // then
        String expectedEmbedded = "]]>" + "]]>" + "<![CDATA[";
        // Two occurrences => two embedded sequences
        String expected = expectedEmbedded + expectedEmbedded;
        assertEquals(expected, sb.toString(), "Consecutive CDATA end markers should each be replaced without looping forever");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullInputProvider")
    void testNullInput(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "StringBuilder content should be unchanged when input string is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("noCdataProvider")
    void testNoCdata(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "String without CDATA end marker should be appended unchanged");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("singleCdataProvider")
    void testSingleCdata(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "Single CDATA end marker should be replaced with the embedded CDATA sequence");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("multipleCdataProvider")
    void testMultipleCdata(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "All CDATA end markers should be replaced with the embedded CDATA sequence");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consecutiveCdataProvider")
    void testConsecutiveCdata(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "Consecutive CDATA end markers should each be replaced without looping forever");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("appendToExistingProvider")
    void testAppendToExisting(TestCase tc) {
        StringBuilder sb = new StringBuilder(tc.outputInitial);
        Transform.appendEscapingCDATA(sb, tc.str);
        assertEquals(tc.expected, sb.toString(), "Method must correctly append to an already populated StringBuilder");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("nullOutputProvider")
    void testNullOutput(TestCase tc) {
        if (tc.exceptionExpected != null) {
            // Expecting an exception – the builder is null, so we pass null directly.
            assertThrows(tc.exceptionExpected, () -> Transform.appendEscapingCDATA(null, tc.str), "Expected exception when output is null and input is non‑null");
        } else {
            // No exception expected – both parameters null.
            assertDoesNotThrow(() -> Transform.appendEscapingCDATA(null, tc.str), "Method should return silently when both parameters are null");
        }
    }
}
