package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FileAppender_setFile_Test {

    /**
     * Instance under test – a generic {@code FileAppender}.
     */
    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test case.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the data for {@link #setFileHandlesVariousInputs(String, String)}.
     */
    static Stream<Arguments> provideFileNames() {
        return Stream.of(// branch‑coverage group
        Arguments.of(null, null), Arguments.of("  /var/log/app.log  ", "/var/log/app.log"), Arguments.of("application.log", "application.log"), // only spaces → empty string
        Arguments.of("   ", ""), // additional edge‑cases
        Arguments.of("\t\n  /tmp/log.txt \r\n", "/tmp/log.txt"), Arguments.of("log   .txt", "log   .txt"), Arguments.of("", ""), // Unicode spaces: trim() removes only <= '\u0020', so they stay.
        Arguments.of("   \u2003\u3000", "\u2003\u3000"), Arguments.of("   leading.txt", "leading.txt"), // literal string "null" should be stored unchanged
        Arguments.of("null", "null"));
    }

    @Test
    void setFileShouldAcceptNull() {
        // given
        String input = null;
        // when
        appender.setFile(input);
        // then
        assertNull(appender.getFile(), "File name should be null after calling setFile(null)");
    }

    @Test
    void setFileShouldTrimLeadingAndTrailingSpaces() {
        // given
        String input = "   /tmp/logs/app.log   ";
        String expected = "/tmp/logs/app.log";
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), "File name should be trimmed of surrounding whitespace");
    }

    @Test
    void setFileShouldLeaveAlreadyTrimmedValueUnchanged() {
        // given
        String input = "logs/app.log";
        // when
        appender.setFile(input);
        // then
        assertEquals(input, appender.getFile(), "File name that is already trimmed should remain unchanged");
    }

    @Test
    void setFileCanBeCalledMultipleTimes() {
        // given
        String first = "first.log";
        String second = "   second.log   ";
        String secondExpected = "second.log";
        // when
        appender.setFile(first);
        String afterFirst = appender.getFile();
        appender.setFile(second);
        String afterSecond = appender.getFile();
        // then
        assertEquals(first, afterFirst, "First call should store the exact string");
        assertEquals(secondExpected, afterSecond, "Second call should store the trimmed version of the string");
    }

    /**
     * Covers the exhaustive list of edge‑cases described in the JSON
     * specification. Each argument pair consists of the input string passed
     * to {@code setFile} and the expected result of {@code getFile()}.
     */
    @ParameterizedTest(name = "{index}: setFile({0}) → {1}")
    @MethodSource("provideFileNames")
    void setFileHandlesVariousInputs(String input, String expected) {
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), () -> "After setFile(\"" + input + "\") expected getFile() to be \"" + expected + "\"");
    }

    /**
     * Verifies that a second invocation of {@code setFile} overwrites the
     * previously stored value, regardless of the number of arguments supplied.
     */
    @Test
    void setFileMultipleInvocationsOverwritePrevious() {
        // first call
        appender.setFile("first.log");
        assertEquals("first.log", appender.getFile(), "First call should store \"first.log\"");
        // second call
        appender.setFile("second.log");
        assertEquals("second.log", appender.getFile(), "Second call should overwrite with \"second.log\"");
    }
}
