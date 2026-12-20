package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileAppender_rawFileProperty_Test {

    private FileAppender<String> appender;

    /**
     * A Mockito spy that suppresses the actual file‑opening logic.
     */
    private FileAppender<String> spyAppender;

    /**
     * Simple DTO to hold a single setFile test case.
     */
    private static final class SetFileCase {

        final String input;

        final String expected;

        final String description;

        SetFileCase(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real FileAppender and give it a Context so that start()
        // does not throw NPE.
        appender = new FileAppender<>();
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources (e.g. open file handles).
        appender.stop();
    }

    private static Stream<SetFileCase> provideSetFileCases() {
        return Stream.of(new SetFileCase(null, null, "When a new FileAppender instance is created and no file name has been set, rawFileProperty() should return null."), new SetFileCase("/tmp/logback-test.log", "/tmp/logback-test.log", "After calling setFile(\"/tmp/logback-test.log\") the rawFileProperty() must return the exact string that was set."), new SetFileCase("", "", "If setFile(\"\") is invoked with an empty string, rawFileProperty() should return the empty string (the method does not validate the value)."), new SetFileCase(null, null, "Calling setFile(null) explicitly clears the file name; rawFileProperty() must then return null."));
    }

    @Test
    @DisplayName("rawFileProperty() returns null when file name has not been set")
    void rawFilePropertyReturnsNullByDefault() {
        assertNull(appender.rawFileProperty(), "rawFileProperty() should return null when no file name is set");
    }

    @Test
    @DisplayName("rawFileProperty() returns the file name set via setFile")
    void rawFilePropertyReturnsConfiguredFileName() {
        String expectedFileName = "logs/app.log";
        appender.setFile(expectedFileName);
        assertEquals(expectedFileName, appender.rawFileProperty(), "rawFileProperty() should return the file name that was set via setFile()");
    }

    @Test
    @DisplayName("rawFileProperty() reflects the latest file name after multiple setFile calls")
    void rawFilePropertyReflectsLatestFileName() {
        appender.setFile("first.log");
        String latestFileName = "second.log";
        appender.setFile(latestFileName);
        assertEquals(latestFileName, appender.rawFileProperty(), "rawFileProperty() should reflect the most recent file name set");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSetFileCases")
    @DisplayName("rawFileProperty() reflects the value passed to setFile()")
    void rawFilePropertyReflectsSetFile(SetFileCase testCase) {
        appender.setFile(testCase.input);
        assertEquals(testCase.expected, appender.rawFileProperty(), "rawFileProperty() should return the value that was set via setFile()");
    }

    @Test
    @DisplayName("rawFileProperty() after start() still returns the configured file name")
    void rawFilePropertyAfterStart() throws IOException {
        // Use a temporary file so that openFile can succeed without touching the real FS.
        String fileName = Files.createTempFile("logback-test-", ".log").toString();
        appender.setFile(fileName);
        // openFile is executed on the temporary file.
        appender.start();
        assertEquals(fileName, appender.rawFileProperty(), "start() must not modify the raw file property");
    }

    @Test
    @DisplayName("rawFileProperty() reflects a new file name set after start()")
    void rawFilePropertyUpdatesAfterStart() throws IOException {
        // Initial start with a temporary file.
        String initialFile = Files.createTempFile("logback-test-initial-", ".log").toString();
        appender.setFile(initialFile);
        appender.start();
        // Change the file name after start().
        String newFile = Files.createTempFile("logback-test-new-", ".log").toString();
        appender.setFile(newFile);
        assertEquals(newFile, appender.rawFileProperty(), "Changing the file name after start() should be reflected by rawFileProperty()");
    }

    @Test
    @DisplayName("Changing other properties does not affect rawFileProperty()")
    void rawFilePropertyUnaffectedByOtherProperties() {
        String fileName = "/tmp/logback-test.log";
        appender.setFile(fileName);
        appender.setAppend(true);
        appender.setPrudent(false);
        assertEquals(fileName, appender.rawFileProperty(), "Other property changes must not modify the raw file property");
    }
}