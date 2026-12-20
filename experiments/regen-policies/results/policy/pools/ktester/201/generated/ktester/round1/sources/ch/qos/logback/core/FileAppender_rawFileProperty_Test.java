package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.io.IOException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
// <-- added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class FileAppender_rawFileProperty_Test {

    private FileAppender<String> appender;

    /* --------------------------------------------------------------------- */
    private static class TestFileAppender extends FileAppender<String> {

        TestFileAppender() {
            // Provide a minimal context so that start() does not NPE.
            setContext(new ContextBase());
        }

        @Override
        public void openFile(String file_name) throws IOException {
            // No‑op: we deliberately avoid touching the filesystem in unit tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test – simple tests do not start the appender
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was invoked elsewhere
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    static Stream<Arguments> simpleFileNameProvider() {
        return Stream.of(// empty string
        Arguments.of("/var/log/app.log"), Arguments.of(""), Arguments.of("   "), Arguments.of("C:\\temp\\log.txt"), Arguments.of("./relative/app.log"), Arguments.of("log.txt   "));
    }

    static Stream<Arguments> specialCharFileNameProvider() {
        return Stream.of(Arguments.of("log\nfile.txt"), Arguments.of("log\tfile.txt"));
    }

    static Stream<Arguments> unicodeFileNameProvider() {
        return Stream.of(Arguments.of("日志.log"), Arguments.of("π_σ_τ.log"));
    }

    @Test
    void rawFileProperty_ReturnsNull_WhenFileNotSet() {
        String result = appender.rawFileProperty();
        assertNull(result, "rawFileProperty should be null before any file is set");
    }

    @Test
    void rawFileProperty_ReturnsFileName_AfterSetFile() {
        String expectedFile = "logs/app.log";
        appender.setFile(expectedFile);
        assertEquals(expectedFile, appender.rawFileProperty(), "rawFileProperty should return the file name that was set via setFile");
    }

    @Test
    void rawFileProperty_UpdatesWhenFileIsChanged() {
        String firstFile = "first.log";
        appender.setFile(firstFile);
        assertEquals(firstFile, appender.rawFileProperty(), "Initial rawFileProperty value should match the first file name");
        String secondFile = "second.log";
        appender.setFile(secondFile);
        assertEquals(secondFile, appender.rawFileProperty(), "rawFileProperty should reflect the most recently set file name");
    }

    @Test
    void rawFileProperty_ReturnsNull_AfterSettingFileToNull() {
        appender.setFile("temp.log");
        assertNotNull(appender.rawFileProperty(), "Precondition: rawFileProperty should not be null after setting a file");
        appender.setFile(null);
        assertNull(appender.rawFileProperty(), "rawFileProperty should be null after setting the file to null");
    }

    /**
     * Simple file names – empty, whitespace, Windows path, relative, etc.
     */
    @ParameterizedTest(name = "{index} => fileName=''{0}''")
    @MethodSource("simpleFileNameProvider")
    void rawFileProperty_ReturnsExactValue_ForVariousInputs(String fileName) {
        appender.setFile(fileName);
        // FileAppender trims the supplied value, so we compare against the trimmed version.
        assertEquals(fileName.trim(), appender.rawFileProperty(), "rawFileProperty should return the trimmed string that was set");
    }

    /**
     * Special characters – newline and tab.
     */
    @ParameterizedTest(name = "{index} => fileName=''{0}''")
    @MethodSource("specialCharFileNameProvider")
    void rawFileProperty_PreservesSpecialCharacters(String fileName) {
        appender.setFile(fileName);
        assertEquals(fileName, appender.rawFileProperty(), "rawFileProperty should preserve special characters");
    }

    /**
     * Unicode handling – Chinese characters and Greek symbols.
     */
    @ParameterizedTest(name = "{index} => fileName=''{0}''")
    @MethodSource("unicodeFileNameProvider")
    void rawFileProperty_PreservesUnicode(String fileName) {
        appender.setFile(fileName);
        assertEquals(fileName, appender.rawFileProperty(), "rawFileProperty should preserve Unicode characters");
    }

    /**
     * Very long file name (boundary test).
     */
    @Test
    void rawFileProperty_HandlesVeryLongFileName() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        appender.setFile(longName);
        assertEquals(longName, appender.rawFileProperty(), "rawFileProperty should handle very long file names");
    }

    /**
     * Overwrite previous file name – second call wins.
     */
    @Test
    void rawFileProperty_OverwritePreviousValue() {
        appender.setFile("old.log");
        appender.setFile("newFile.log");
        assertEquals("newFile.log", appender.rawFileProperty(), "rawFileProperty must reflect the most recent value");
    }

    /**
     * Explicit null set must reset the internal state.
     */
    @Test
    void rawFileProperty_ReturnsNull_AfterExplicitNullSet() {
        appender.setFile("temp.log");
        appender.setFile(null);
        assertNull(appender.rawFileProperty(), "rawFileProperty should be null after setting file to null");
    }

    /**
     * When a file is set before {@code start()}, the value must survive the
     * start call.  The real {@code openFile} method would try to touch the
     * filesystem; we override it with a no‑op to keep the test side‑effect free.
     */
    @Test
    void rawFileProperty_RemainsAfterStart_WhenFileSetBeforeStart() throws IOException {
        TestFileAppender testAppender = new TestFileAppender();
        testAppender.setFile("/tmp/app.log");
        // now safe – context is set
        testAppender.start();
        assertEquals("/tmp/app.log", testAppender.rawFileProperty(), "rawFileProperty should retain the file name after start");
        testAppender.stop();
    }

    /**
     * Setting the file after the appender has been started must update the
     * raw property immediately.
     */
    @Test
    void rawFileProperty_UpdatesAfterStart() throws IOException {
        TestFileAppender testAppender = new TestFileAppender();
        // start with no file
        testAppender.start();
        testAppender.setFile("postStart.log");
        assertEquals("postStart.log", testAppender.rawFileProperty(), "rawFileProperty should reflect file name set after start");
        testAppender.stop();
    }

    /**
     * After {@code stop()}, clearing the file name (by calling {@code setFile(null)})
     * must make {@code rawFileProperty()} return {@code null}.
     */
    @Test
    void rawFileProperty_ReturnsNull_AfterStopAndClear() throws IOException {
        TestFileAppender testAppender = new TestFileAppender();
        testAppender.setFile("some.log");
        testAppender.start();
        testAppender.stop();
        testAppender.setFile(null);
        assertNull(testAppender.rawFileProperty(), "rawFileProperty should be null after stop and clearing the file name");
    }

    /**
     * After {@code stop()}, setting a new non‑null file name must be reflected.
     */
    @Test
    void rawFileProperty_ReflectsNewFile_AfterStop() throws IOException {
        TestFileAppender testAppender = new TestFileAppender();
        testAppender.setFile("initial.log");
        testAppender.start();
        testAppender.stop();
        testAppender.setFile("afterStop.log");
        assertEquals("afterStop.log", testAppender.rawFileProperty(), "rawFileProperty must reflect new file name after stop");
        // clean up
        testAppender.stop();
    }
}
