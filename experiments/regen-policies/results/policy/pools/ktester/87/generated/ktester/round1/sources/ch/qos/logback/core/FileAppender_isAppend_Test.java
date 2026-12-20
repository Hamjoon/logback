package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.nio.file.Files;

class FileAppender_isAppend_Test {

    private FileAppender<Object> fileAppender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        fileAppender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        // that might have been allocated if start() were called in future extensions.
        fileAppender.stop();
    }

    @Test
    @DisplayName("Default append flag should be true")
    void defaultAppendIsTrue() {
        // Given – a newly constructed FileAppender (setup in @BeforeEach)
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertTrue(result, "FileAppender should append by default");
    }

    @Test
    @DisplayName("setAppend(false) should make isAppend() return false")
    void setAppendFalse() {
        // Given
        fileAppender.setAppend(false);
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertFalse(result, "FileAppender should not append after setAppend(false)");
    }

    @Test
    @DisplayName("setAppend(true) should make isAppend() return true")
    void setAppendTrue() {
        // Given – first change the flag to false to ensure the setter really toggles it
        fileAppender.setAppend(false);
        assertFalse(fileAppender.isAppend(), "Pre‑condition failed: append should be false");
        // When – set it back to true
        fileAppender.setAppend(true);
        boolean result = fileAppender.isAppend();
        // Then
        assertTrue(result, "FileAppender should append after setAppend(true)");
    }

    @Test
    @DisplayName("setAppend(false) before start() keeps flag false")
    void appendFlagPreservedAfterStartWhenFalse() {
        // Given
        fileAppender.setAppend(false);
        // start() may try to open a file only if a file name is set; we do not set one
        // to keep the test focused on the flag handling.
        fileAppender.start();
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertFalse(result, "Append flag set to false must stay false after start()");
    }

    @Test
    @DisplayName("setAppend(true) before start() keeps flag true")
    void appendFlagPreservedAfterStartWhenTrue() {
        // Given
        fileAppender.setAppend(true);
        fileAppender.start();
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertTrue(result, "Append flag set to true must stay true after start()");
    }

    @Test
    @DisplayName("Enabling prudent mode forces append to true even if previously false")
    void prudentModeOverridesAppendFalse() {
        // Given
        fileAppender.setAppend(false);
        // When
        fileAppender.setPrudent(true);
        // Then
        assertTrue(fileAppender.isAppend(), "When prudent mode is enabled, append must be forced to true");
    }

    @Test
    @DisplayName("Calling setAppend(false) twice is idempotent")
    void idempotentSetAppendFalse() {
        // Given
        fileAppender.setAppend(false);
        // When – call again
        fileAppender.setAppend(false);
        // Then
        assertFalse(fileAppender.isAppend(), "Repeated setAppend(false) calls must leave the flag false");
    }

    @Test
    @DisplayName("Multiple toggles – true → false → true leaves flag true")
    void multipleTogglesEndsTrue() {
        // Given
        fileAppender.setAppend(true);
        fileAppender.setAppend(false);
        fileAppender.setAppend(true);
        // Then
        assertTrue(fileAppender.isAppend(), "The final state after true→false→true toggles must be true");
    }

    @Test
    @DisplayName("Multiple toggles – false → true → false leaves flag false")
    void multipleTogglesEndsFalse() {
        // Given
        fileAppender.setAppend(false);
        fileAppender.setAppend(true);
        fileAppender.setAppend(false);
        // Then
        assertFalse(fileAppender.isAppend(), "The final state after false→true→false toggles must be false");
    }

    @Test
    @DisplayName("setFile() does not change default append flag")
    void setFileDoesNotAffectAppend() {
        // Given
        fileAppender.setFile("target/test-output.log");
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertTrue(result, "Setting a file name must not modify the default append flag (should stay true)");
    }

    @Test
    @DisplayName("setFile() after setAppend(false) keeps append false")
    void setFileAfterAppendFalseKeepsFlag() {
        // Given
        fileAppender.setAppend(false);
        fileAppender.setFile("target/another.log");
        // When
        boolean result = fileAppender.isAppend();
        // Then
        assertFalse(result, "Explicitly setting append to false must survive a later setFile() call");
    }

    @Test
    @DisplayName("openFile() with default settings leaves append true")
    void openFileLeavesAppendTrue(@TempDir Path tempDir) throws IOException {
        // Given – a temporary file path
        Path logFile = tempDir.resolve("temp-open.log");
        // Ensure the file exists so that openFile does not fail on missing parent directories
        Files.createFile(logFile);
        // When
        fileAppender.openFile(logFile.toString());
        // Then
        assertTrue(fileAppender.isAppend(), "Opening a file should not modify the default append flag (should stay true)");
    }

    @Test
    @DisplayName("openFile() after setAppend(false) keeps append false")
    void openFileAfterAppendFalseKeepsFlag(@TempDir Path tempDir) throws IOException {
        // Given
        fileAppender.setAppend(false);
        Path logFile = tempDir.resolve("temp-open-false.log");
        Files.createFile(logFile);
        // When
        fileAppender.openFile(logFile.toString());
        // Then
        assertFalse(fileAppender.isAppend(), "If append was set to false before openFile(), the flag must stay false");
    }
}