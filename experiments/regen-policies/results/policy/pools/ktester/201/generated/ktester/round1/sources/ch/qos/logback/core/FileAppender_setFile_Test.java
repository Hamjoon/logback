package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileAppender_setFile_Test {

    /**
     * Instance of the class under test.
     */
    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh FileAppender for each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started during a test (defensive cleanup).
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments for the trimming‑behavior tests.
     * Each argument consists of:
     * <ul>
     *   <li>the raw input string passed to {@code setFile}</li>
     *   <li>the expected value returned by {@code getFile}</li>
     *   <li>a short description used only for readability</li>
     * </ul>
     */
    private static Stream<Arguments> trimmingCases() {
        return Stream.of(Arguments.of("log.txt", "log.txt", "No surrounding whitespace"), Arguments.of("  log.txt", "log.txt", "Leading spaces are trimmed"), Arguments.of("log.txt   ", "log.txt", "Trailing spaces are trimmed"), Arguments.of("  log.txt   ", "log.txt", "Both leading and trailing spaces are trimmed"), Arguments.of("log  .txt", "log  .txt", "Internal spaces are preserved"), Arguments.of("\tlog.txt\n", "log.txt", "Tab and newline are trimmed as whitespace"), Arguments.of("   ", "", "String consisting only of spaces becomes empty"), Arguments.of("", "", "Empty string remains empty"));
    }

    @Test
    @DisplayName("setFile(null) should store a null file name")
    void setFile_nullValue_storesNull() {
        // Given
        String input = null;
        // When
        appender.setFile(input);
        // Then
        assertNull(appender.getFile(), "File name should be null when setFile is called with null");
    }

    @Test
    @DisplayName("setFile(non‑null) should store the trimmed file name")
    void setFile_nonNullValue_trimsAndStores() {
        // Given
        String input = "   /tmp/logs/app.log   ";
        String expected = "/tmp/logs/app.log";
        // When
        appender.setFile(input);
        // Then
        assertEquals(expected, appender.getFile(), "File name should be trimmed of leading and trailing whitespace");
    }

    @Test
    @DisplayName("setFile(non‑null without spaces) should store the exact value")
    void setFile_exactValue_storesAsIs() {
        // Given
        String input = "/var/log/app.log";
        // When
        appender.setFile(input);
        // Then
        assertEquals(input, appender.getFile(), "File name should be stored unchanged when it contains no surrounding whitespace");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("trimmingCases")
    @DisplayName("setFile should trim surrounding whitespace according to specification")
    void setFile_trimmingBehavior(String input, String expected, String _description) {
        // When
        appender.setFile(input);
        // Then
        assertEquals(expected, appender.getFile(), () -> "Expected trimmed value '" + expected + "' but got '" + appender.getFile() + "'");
    }

    @Test
    @DisplayName("setFile called multiple times should overwrite previous value")
    void setFile_multipleInvocations_overwritesPrevious() {
        // First invocation
        appender.setFile("first.log");
        assertEquals("first.log", appender.getFile(), "First call should store the given filename");
        // Second invocation with surrounding whitespace
        appender.setFile("  second.log  ");
        assertEquals("second.log", appender.getFile(), "Second call should overwrite with trimmed new filename");
    }
}
