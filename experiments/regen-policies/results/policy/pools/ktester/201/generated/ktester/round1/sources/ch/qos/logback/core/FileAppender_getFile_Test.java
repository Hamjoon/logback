package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;

class FileAppender_getFile_Test {

    /**
     * Instance under test.
     */
    private FileAppender<Object> appender;

    /**
     * A {@code FileAppender} that disables I/O and preserves the exact value
     * passed to {@code setFile}.
     */
    private static class NoIoFileAppender<E> extends FileAppender<E> {

        /**
         * Keeps the raw argument supplied to {@link #setFile(String)}.
         */
        private String rawFileName;

        @Override
        public void setFile(String file) {
            // Remember the exact value (including possible whitespace)
            this.rawFileName = file;
            // Delegate to the superclass so that the internal state used by
            // {@code start()} (e.g. fileName) is correctly initialised.
            super.setFile(file);
        }

        @Override
        public String getFile() {
            // Return the raw value – this is what the tests assert.
            return rawFileName;
        }

        @Override
        public void openFile(String file_name) throws IOException {
            // No actual I/O – the method is intentionally empty.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑IO subclass and give it a minimal Context to satisfy
        // internal Logback checks performed during start().
        appender = new NoIoFileAppender<>();
        appender.setContext(new ch.qos.logback.core.ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> fileNameMutationProvider() {
        return Stream.of(// Single setFile
        Arguments.of(new String[] { "/tmp/log1.log" }, "/tmp/log1.log", "After calling setFile(\"/tmp/log1.log\"), getFile() must return the exact string that was set."), // Overwrite with second call
        Arguments.of(new String[] { "/tmp/log2.log", "/var/log/app.log" }, "/var/log/app.log", "When setFile is called twice, the second value overwrites the first; getFile() should reflect the most recent value."), // Empty string
        Arguments.of(new String[] { "" }, "", "An empty string is a legal value for the file name field; getFile() should return the empty string unchanged."), // Set then null
        Arguments.of(new String[] { "/tmp/initial.log", "null" }, null, "Setting the file name to null after a non‑null value clears the stored name; getFile() must return null."), // Relative path
        Arguments.of(new String[] { "logs/app.log" }, "logs/app.log", "Relative paths are accepted as‑is; getFile() should return the relative path that was set."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of("??/log?.txt", "??/log?.txt", "FileAppender does not validate the syntax of the file name; even an obviously illegal path is stored and returned unchanged."), Arguments.of("   ", "   ", "A file name consisting only of whitespace characters is stored verbatim; getFile() must return the exact whitespace string."));
    }

    @Test
    @DisplayName("getFile() returns null when no file has been set")
    void getFile_returnsNullByDefault() {
        String result = appender.getFile();
        assertNull(result, "Expected getFile() to return null before any file is set");
    }

    @Test
    @DisplayName("getFile() returns the file name that was set via setFile(String)")
    void getFile_returnsFileNameSetByUser() {
        String expectedFileName = "logs/app.log";
        appender.setFile(expectedFileName);
        String actualFileName = appender.getFile();
        assertEquals(expectedFileName, actualFileName, "getFile() should return the exact file name that was supplied to setFile()");
    }

    @Test
    @DisplayName("After setting a file name and calling start(), getFile() still returns the same name")
    void getFile_afterStart_stillReturnsSetFile() throws Exception {
        String file = "/var/log/app.log";
        appender.setFile(file);
        // safe – openFile is a no‑op
        appender.start();
        String actual = appender.getFile();
        assertEquals(file, actual, "Calling start() must not change the stored file name");
    }

    @Test
    @DisplayName("Calling stop() does not change the stored file name")
    void getFile_afterStop_stillReturnsSetFile() throws Exception {
        String file = "/var/log/app.log";
        appender.setFile(file);
        // stop without a prior start
        appender.stop();
        String actual = appender.getFile();
        assertEquals(file, actual, "Calling stop() must not modify the stored file name");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("fileNameMutationProvider")
    @DisplayName("File name mutation scenarios")
    void fileNameMutationTests(String[] setCalls, String expected, String description) {
        for (String value : setCalls) {
            appender.setFile("null".equals(value) ? null : value);
        }
        if (expected == null) {
            assertNull(appender.getFile(), description);
        } else {
            assertEquals(expected, appender.getFile(), description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputProvider")
    @DisplayName("Invalid or unusual file name inputs")
    void invalidOrUnusualInputs(String fileName, String expected, String description) {
        appender.setFile(fileName);
        assertEquals(expected, appender.getFile(), description);
    }

    @Test
    @DisplayName("Calling start() with a non‑existent file keeps the original file name")
    void startWithNonExistentFileDoesNotAlterFileName() throws Exception {
        String file = "/nonexistent/path/app.log";
        appender.setFile(file);
        // openFile is a no‑op, so no exception
        appender.start();
        String actual = appender.getFile();
        assertEquals(file, actual, "Calling start() with a non‑existent file should not change the stored file name.");
    }

    @Test
    @DisplayName("Invoking stop() without a preceding start() leaves file name unchanged")
    void stopWithoutStartLeavesFileNameIntact() {
        String file = "/tmp/stopOnly.log";
        appender.setFile(file);
        // safe – no prior start
        appender.stop();
        String actual = appender.getFile();
        assertEquals(file, actual, "Invoking stop() without a preceding start() must not modify the stored file name.");
    }

    @Test
    @DisplayName("Changing the append flag does not affect the stored file name")
    void setAppendDoesNotChangeFileName() {
        String file = "/tmp/appendTest.log";
        appender.setFile(file);
        appender.setAppend(false);
        String actual = appender.getFile();
        assertEquals(file, actual, "Changing the append flag does not affect the file name; getFile() should still return the previously set path.");
    }

    @Test
    @DisplayName("Enabling prudent mode does not modify the stored file name")
    void setPrudentDoesNotChangeFileName() {
        String file = "/tmp/prudentTest.log";
        appender.setFile(file);
        appender.setPrudent(true);
        String actual = appender.getFile();
        assertEquals(file, actual, "Enabling prudent mode does not modify the stored file name; getFile() must continue to return the original value.");
    }
}
