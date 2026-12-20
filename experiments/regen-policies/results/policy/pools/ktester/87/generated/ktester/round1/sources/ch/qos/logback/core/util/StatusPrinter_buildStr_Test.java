package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class StatusPrinter_buildStr_Test {

    /**
     * -----------------------------------------------------------------------
     *  Helper class – a thin concrete {@link Status} implementation used only
     *  in the parameterised tests.  It simply forwards the constructor arguments
     *  to the protected {@code StatusBase} constructor.
     *  -----------------------------------------------------------------------
     */
    private static final class SimpleStatus extends StatusBase {

        SimpleStatus(int level, String message, Throwable throwable) {
//             super(level, message, throwable);
        }
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("When the StringBuilder argument is null the method should throw a NullPointerException before any processing.", null, "  ", createStatus(Status.INFO, "msg", null)), Arguments.of("When the indentation argument is null the method should throw a NullPointerException.", new StringBuilder(), null, createStatus(Status.INFO, "msg", null)), Arguments.of("When the Status argument is null the method should throw a NullPointerException.", new StringBuilder(), "  ", null));
    }

    private static Stream<Arguments> standardFormattingProvider() {
        return Stream.of(Arguments.of("A simple INFO status without a throwable should be appended as '<indentation>INFO - <message>\\n'.", new StringBuilder(), "    ", createStatus(Status.INFO, "Application started", null), "    INFO - Application started\n"), Arguments.of("A WARN status with a tab indentation should be formatted correctly.", new StringBuilder(), "\t", createStatus(Status.WARN, "Low disk space", null), "\tWARN - Low disk space\n"), Arguments.of("When no indentation is provided, the status line should start directly with the level.", new StringBuilder(), "", createStatus(Status.ERROR, "Fatal error", null), "ERROR - Fatal error\n"));
    }

    private static Stream<Arguments> throwableHandlingProvider() {
        return Stream.of(Arguments.of("When the status contains a throwable, its class name and message should be appended on a new line prefixed by the same indentation.", new StringBuilder(), "  ", createStatus(Status.ERROR, "Exception occurred", new RuntimeException("boom")), "  ERROR - Exception occurred\n  java.lang.RuntimeException: boom\n"), Arguments.of("Only the top‑most throwable is printed; nested causes are not printed by buildStr (consistent with typical implementation).", new StringBuilder(), "--", createStatus(Status.WARN, "Wrapped", new IllegalArgumentException("bad arg", new NullPointerException())), "--WARN - Wrapped\n--java.lang.IllegalArgumentException: bad arg\n"));
    }

    private static Stream<Arguments> emptyMessageProvider() {
        return Stream.of(Arguments.of("An empty message should still result in a line containing the level and a trailing space before the newline.", new StringBuilder(), "  ", createStatus(Status.INFO, "", null), "  INFO - \n"), Arguments.of("If the message is null, the string \"null\" should be printed as the message.", new StringBuilder(), "  ", createStatus(Status.INFO, null, null), "  INFO - null\n"));
    }

    private static Stream<Arguments> longIndentationProvider() {
        return Stream.of(Arguments.of("Very long indentation strings should be preserved exactly in the output.", new StringBuilder(), "........................................", createStatus(Status.INFO, "debugging", null), "........................................INFO - debugging\n"), Arguments.of("When the StringBuilder already contains content, buildStr should append after the existing text without overwriting.", new StringBuilder("prefix\n"), "  ", createStatus(Status.INFO, "second line", null), "prefix\n  INFO - second line\n"));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("Message containing newline and tab characters should be preserved verbatim in the output.", new StringBuilder(), "  ", createStatus(Status.INFO, "Line1\nLine2\tTabbed", null), "  INFO - Line1\nLine2\tTabbed\n"), Arguments.of("Unicode characters in the message should be rendered correctly.", new StringBuilder(), "  ", createStatus(Status.WARN, "Unicode: \u2603", null), "  WARN - Unicode: \u2603\n"));
    }

    /**
     * Factory method that creates a {@link Status} instance of the appropriate
     * concrete type (INFO, WARN or ERROR) based on the supplied level.
     *
     * @param level     one of {@link Status#INFO}, {@link Status#WARN} or {@link Status#ERROR}
     * @param message   the status message (may be {@code null})
     * @param throwable optional throwable associated with the status (may be {@code null})
     * @return a {@link Status} ready for use in the tests
     */
    private static Status createStatus(int level, String message, Throwable throwable) {
        // The origin argument is not relevant for the tests – we pass {@code null}.
        switch(level) {
            case Status.INFO:
                return (throwable == null) ? new InfoStatus(message, null) : new InfoStatus(message, null, throwable);
            case Status.WARN:
                return (throwable == null) ? new WarnStatus(message, null) : new WarnStatus(message, null, throwable);
            case Status.ERROR:
                return (throwable == null) ? new ErrorStatus(message, null) : new ErrorStatus(message, null, throwable);
            default:
                // Fallback – should never happen in the current test suite.
                throw new IllegalArgumentException("Unsupported level: " + level);
        }
    }

    /**
     * Verify that a simple {@link InfoStatus} without children is rendered with the
     * expected prefix and message.
     */
    @Test
    void simpleInfoStatus_isFormattedCorrectly() {
        // given
        StringBuilder sb = new StringBuilder();
        Status info = new InfoStatus("simple-message", this);
        // when
        StatusPrinter.buildStr(sb, "", info);
        // then
        String result = sb.toString();
        assertTrue(result.contains("|-INFO"), "Result should contain the INFO marker");
        assertTrue(result.contains("simple-message"), "Result should contain the original message");
    }

    /**
     * Verify that a status having children is rendered with a “+” marker for the
     * parent and an indented “|-” marker for each child.
     */
    @Test
    void parentWithChildren_isRenderedWithHierarchy() {
        // given
        StringBuilder sb = new StringBuilder();
        // parent status
        InfoStatus parent = new InfoStatus("parent", this);
        // children
        WarnStatus child1 = new WarnStatus("child-warn", this);
        InfoStatus child2 = new InfoStatus("child-info", this);
        parent.add(child1);
        parent.add(child2);
        // when
        StatusPrinter.buildStr(sb, "", parent);
        // then
        String result = sb.toString();
        // parent line should start with "+ INFO"
        assertTrue(result.contains("+ INFO"), "Parent line should start with '+ INFO'");
        // child lines should be indented (four spaces) and start with "|-WARN" / "|-INFO"
        assertTrue(result.contains("    |-WARN"), "Child WARN line should be indented and start with '|-WARN'");
        assertTrue(result.contains("    |-INFO"), "Child INFO line should be indented and start with '|-INFO'");
    }

    /**
     * Verify that when a status carries an exception, the exception's class name
     * appears in the rendered output.
     */
    @Test
    void statusWithException_includesExceptionInfo() {
        // given
        StringBuilder sb = new StringBuilder();
        Exception ex = new Exception("boom");
        InfoStatus statusWithEx = new InfoStatus("msg-with-exception", this, ex);
        // when
        StatusPrinter.buildStr(sb, "", statusWithEx);
        // then
        String result = sb.toString();
        // The line should still contain the INFO marker and the original message
        assertTrue(result.contains("|-INFO"), "Result should contain the INFO marker");
        assertTrue(result.contains("msg-with-exception"), "Result should contain the original message");
        // The exception class name should be present (stack‑trace snippet)
        assertTrue(result.contains("java.lang.Exception"), "Result should contain the exception class name");
    }

    /**
     * Verify that an {@link ErrorStatus} (which is a subclass of {@link Status})
     * is rendered with the ERROR marker.
     */
    @Test
    void errorStatus_isRenderedWithErrorMarker() {
        // given
        StringBuilder sb = new StringBuilder();
        ErrorStatus error = new ErrorStatus("critical failure", this);
        // when
        StatusPrinter.buildStr(sb, "", error);
        // then
        String result = sb.toString();
        assertTrue(result.contains("|-ERROR"), "Result should contain the ERROR marker");
        assertTrue(result.contains("critical failure"), "Result should contain the original message");
    }

    /**
     * Null handling **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullHandlingProvider")
    void nullHandling_throwsNPE(String description, StringBuilder sb, String indentation, Status status) {
        assertThrows(NullPointerException.class, () -> StatusPrinter.buildStr(sb, indentation, status), description);
    }

    /**
     * Standard formatting **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("standardFormattingProvider")
    void standardFormatting_formatsAccordingToSpec(String description, StringBuilder sb, String indentation, Status status, String expected) {
        StatusPrinter.buildStr(sb, indentation, status);
        assertEquals(expected, sb.toString(), description);
    }

    /**
     * Throwable handling **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("throwableHandlingProvider")
    void throwableHandling_includesTopmostThrowable(String description, StringBuilder sb, String indentation, Status status, String expected) {
        StatusPrinter.buildStr(sb, indentation, status);
        assertEquals(expected, sb.toString(), description);
    }

    /**
     * Empty or null message **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyMessageProvider")
    void emptyOrNullMessage_formatsCorrectly(String description, StringBuilder sb, String indentation, Status status, String expected) {
        StatusPrinter.buildStr(sb, indentation, status);
        assertEquals(expected, sb.toString(), description);
    }

    /**
     * Long indentation and repeated calls **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("longIndentationProvider")
    void longIndentation_andRepeatedCalls_behaveAsExpected(String description, StringBuilder sb, String indentation, Status status, String expected) {
        StatusPrinter.buildStr(sb, indentation, status);
        assertEquals(expected, sb.toString(), description);
    }

    /**
     * Special characters in message **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialCharactersProvider")
    void specialCharacters_inMessage_preserved(String description, StringBuilder sb, String indentation, Status status, String expected) {
        StatusPrinter.buildStr(sb, indentation, status);
        assertEquals(expected, sb.toString(), description);
    }
}