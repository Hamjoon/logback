package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FileAppender_getFile_Test {

    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh instance for each test to avoid cross‑test interference.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was invoked.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #setFileThenGetFile_ReturnsExactValue}.
     *
     * @return a stream of {@code (setValue, expected)} pairs.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideFileNames() {
        return Stream.of(// regular Unix path
        org.junit.jupiter.params.provider.Arguments.of("/var/log/app.log", "/var/log/app.log"), // empty string – the field should hold the empty value
        org.junit.jupiter.params.provider.Arguments.of("", ""), // null – clears the file name, getFile() must return null
        org.junit.jupiter.params.provider.Arguments.of(null, null), // Windows style path – stored unchanged
        org.junit.jupiter.params.provider.Arguments.of("C:\\temp\\log.txt", "C:\\temp\\log.txt"));
    }

    @Test
    @DisplayName("getFile() returns null when no file has been set")
    void getFileReturnsNullByDefault() {
        // given – a newly created FileAppender (handled in @BeforeEach)
        // when
        String result = appender.getFile();
        // then
        assertNull(result, "Expected file name to be null before any call to setFile()");
    }

    @Test
    @DisplayName("getFile() returns the file name that was set via setFile()")
    void getFileReturnsSetValue() {
        // given
        String expectedFileName = "logs/app.log";
        // when
        appender.setFile(expectedFileName);
        String actualFileName = appender.getFile();
        // then
        assertEquals(expectedFileName, actualFileName, "getFile() should return the file name that was set with setFile()");
    }

    /**
     * Parameterized test covering a variety of {@code setFile} inputs and the
     * expected {@code getFile} results.
     *
     * <p>Scenarios:
     * <ul>
     *   <li>regular Unix path</li>
     *   <li>empty string</li>
     *   <li>null (clearing the value)</li>
     *   <li>Windows style path</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setFile({0}) → getFile() = {1}")
    @MethodSource("provideFileNames")
    @DisplayName("setFile() stores and getFile() returns the exact value")
    void setFileThenGetFile_ReturnsExactValue(String setValue, String expected) {
        // when – set the file name (null is allowed and should clear the field)
        appender.setFile(setValue);
        // then – getFile must return exactly what was stored (or null)
        assertEquals(expected, appender.getFile(), () -> "After setFile(" + (setValue == null ? "null" : "\"" + setValue + "\"") + "), getFile() should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }
}
