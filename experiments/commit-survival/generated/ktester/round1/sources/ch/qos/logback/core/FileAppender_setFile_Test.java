package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class FileAppender_setFile_Test {

    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // The appender does not hold onto external resources, but we stop it
        // in case a future implementation acquires them.
        appender.stop();
    }

    /**
     * Provides test data for the first group – handling of {@code null} and various
     * whitespace scenarios.
     *
     * The expected value {@code "null"} signals that the getter must return {@code null}.
     */
    private static Stream<Arguments> nullAndWhitespaceProvider() {
        return Stream.of(// null input
        Arguments.of(null, "null", "When the argument is null the internal fileName field must be set to null."), // normal file name without surrounding whitespace
        Arguments.of("log.txt", "log.txt", "A normal file name without surrounding whitespace should be stored unchanged."), // leading & trailing spaces
        Arguments.of("   logs/app.log   ", "logs/app.log", "Leading and trailing spaces must be trimmed; the resulting file name should be \"logs/app.log\"."), // string consisting only of whitespace -> empty string
        Arguments.of("   ", "", "A string consisting only of whitespace is trimmed to an empty string; getFile() should return an empty string, not null."), // mixed whitespace characters
        Arguments.of("\t\n  /var/log/app.log \r\n", "/var/log/app.log", "All whitespace characters (space, tab, newline, carriage‑return) at the ends must be removed, preserving internal characters."));
    }

    /**
     * Provides test data for the second group – various edge‑case inputs.
     */
    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// empty string
        Arguments.of("", "", "An empty string should be stored unchanged; getFile() must return an empty string."), // internal whitespace
        Arguments.of("log .txt", "log .txt", "Internal whitespace is not trimmed; the exact string should be kept."), // leading tab (trimmed)
        Arguments.of("\tlog.txt", "log.txt", "A leading tab character is considered whitespace by String.trim() and must be removed."), // trailing spaces
        Arguments.of("log.txt   ", "log.txt", "Trailing spaces are trimmed; the resulting file name should be \"log.txt\"."), // Unicode EM SPACE – not trimmed by String.trim()
        Arguments.of("\u2003log.txt\u2003", "\u2003log.txt\u2003", "Unicode EM SPACE (\\u2003) is not removed by String.trim(); the method should leave the string unchanged."), // internal newline character – should be preserved
        Arguments.of("log\n.txt", "log\n.txt", "Newline characters inside the string are not trimmed; the internal newline must be preserved."));
    }

    @Test
    void setFile_shouldAcceptNull_andResultInNullFileName() {
        // given
        String input = null;
        // when
        appender.setFile(input);
        // then
        assertNull(appender.getFile(), "When setFile(null) is called, getFile() should return null.");
    }

    @Test
    void setFile_shouldTrimLeadingAndTrailingSpaces() {
        // given
        String input = "   /tmp/logs/app.log   ";
        String expected = "/tmp/logs/app.log";
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), "setFile should trim leading and trailing whitespace.");
    }

    @Test
    void setFile_shouldPreserveInternalSpaces() {
        // given
        String input = "  /tmp/log file with spaces.log  ";
        String expected = "/tmp/log file with spaces.log";
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), "Only leading/trailing spaces should be removed; internal spaces must stay intact.");
    }

    @Test
    void setFile_withEmptyStringShouldResultInEmptyFileName() {
        // given
        String input = "";
        String expected = "";
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), "An empty string should be stored as an empty file name (no trimming effect).");
    }

    @ParameterizedTest(name = "[{index}] setFile({0}) → {1}")
    @MethodSource("nullAndWhitespaceProvider")
    void setFile_nullAndWhitespaceHandling(String input, String expected, String description) {
        // when
        appender.setFile(input);
        // then
        if ("null".equals(expected)) {
            assertNull(appender.getFile(), description);
        } else {
            assertEquals(expected, appender.getFile(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] setFile({0}) → {1}")
    @MethodSource("additionalEdgeCasesProvider")
    void setFile_additionalEdgeCases(String input, String expected, String description) {
        // when
        appender.setFile(input);
        // then
        assertEquals(expected, appender.getFile(), description);
    }
}
