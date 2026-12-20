package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileAppender_rawFileProperty_Test {

    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // The FileAppender has a no‑arg constructor (inherited from OutputStreamAppender)
        // We can safely instantiate it without any external dependencies.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        // that might have been allocated if start() was called in a future test.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides diverse file name inputs together with the expected raw value.
     */
    private static Stream<Arguments> fileNameProvider() {
        return Stream.of(// Empty string – should be returned unchanged
        Arguments.of("", ""), // Complex relative path with parent references – unchanged
        Arguments.of("../temp/../logs/app.log", "../temp/../logs/app.log"), // Windows‑style absolute path – unchanged
        Arguments.of("C:\\logs\\app.log", "C:\\logs\\app.log"));
    }

    @Test
    void rawFileProperty_returnsNullWhenFileNotSet() {
        // GIVEN – a freshly created FileAppender with no file configured
        // WHEN
        String rawFile = appender.rawFileProperty();
        // THEN
        assertNull(rawFile, "rawFileProperty() should return null when no file is configured");
    }

    @Test
    void rawFileProperty_returnsFileNameAfterSetFile() {
        // GIVEN
        String expectedFile = "logs/app.log";
        appender.setFile(expectedFile);
        // WHEN
        String rawFile = appender.rawFileProperty();
        // THEN
        assertEquals(expectedFile, rawFile, "rawFileProperty() should return the file name that was set via setFile()");
    }

    @Test
    void rawFileProperty_reflectsChangesWhenFileIsUpdated() {
        // GIVEN
        String firstFile = "logs/first.log";
        String secondFile = "logs/second.log";
        appender.setFile(firstFile);
        assertEquals(firstFile, appender.rawFileProperty(), "Initial rawFileProperty() value should match the first file name");
        // WHEN – change the file name
        appender.setFile(secondFile);
        String rawFile = appender.rawFileProperty();
        // THEN
        assertEquals(secondFile, rawFile, "rawFileProperty() should reflect the most recent file name set via setFile()");
    }

    @ParameterizedTest(name = "[{index}] setFile(\"{0}\") → rawFileProperty() = \"{1}\"")
    @MethodSource("fileNameProvider")
    void rawFileProperty_returnsExactValueForVariousInputs(String inputFileName, String expectedRaw) {
        // GIVEN – a FileAppender instance
        // WHEN – set the file name with the supplied input
        appender.setFile(inputFileName);
        String actualRaw = appender.rawFileProperty();
        // THEN – the raw property must match exactly the value that was set
        assertEquals(expectedRaw, actualRaw, () -> "rawFileProperty() should return the exact string supplied to setFile(): " + inputFileName);
    }
}
