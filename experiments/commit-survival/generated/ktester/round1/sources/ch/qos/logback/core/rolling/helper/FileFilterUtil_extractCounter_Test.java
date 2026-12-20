package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_extractCounter_Test {

    /**
     * Temporary directory used for creating test files.
     */
    private Path tempDir;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for each test.
        tempDir = Files.createTempDirectory("FileFilterUtilTest");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Recursively delete the temporary directory and its contents.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(// delete children before parents
            (p1, p2) -> p2.compareTo(p1)).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException e) {
                    // Swallow – test cleanup should not fail the suite.
                }
            });
        }
    }

    /**
     * Helper that creates an empty file with the given name inside the temporary directory.
     */
    private File createFileInTempDir(String fileName) throws IOException {
        Path filePath = tempDir.resolve(fileName);
        Files.createFile(filePath);
        return filePath.toFile();
    }

    private static Stream<Arguments> validMatchesProvider() {
        return Stream.of(// group: extractCounter - valid matches
        Arguments.of("log-2021-07-15-001.txt", "log-.*-(\\d{3})\\.txt", 1), Arguments.of("backup_42.log", "backup_(\\d+)\\.log", 42), // additional sanity checks
        Arguments.of("logfile_0005.txt", "logfile_(\\d+)\\.txt", 5), Arguments.of("archive_123.log", "archive_(\\d+)\\.log", 123));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// group: extractCounter - no match
        Arguments.of("log.txt", "log-(\\d{3})\\.txt", IllegalStateException.class), // group: extractCounter - null arguments
        Arguments.of(null, "log-(\\d{3})\\.txt", NullPointerException.class), Arguments.of("log-001.txt", null, NullPointerException.class), Arguments.of(null, null, NullPointerException.class), // group: extractCounter - invalid regex pattern
        Arguments.of("any.txt", "[unclosed", PatternSyntaxException.class), // group: extractCounter - missing capture group
        Arguments.of("log-001.txt", "log-\\d{3}\\.txt", IndexOutOfBoundsException.class), // group: extractCounter - non-numeric counter
        Arguments.of("log-abc.txt", "log-(\\w+)\\.txt", NumberFormatException.class), // group: extractCounter - counter overflow
        Arguments.of("log-12345678901234567890.txt", "log-(\\d{20})\\.txt", NumberFormatException.class));
    }

    @Test
    void shouldExtractCounterWhenFileNameMatchesRegex() throws IOException {
        // given
        String fileName = "logfile_123.txt";
        File file = createFileInTempDir(fileName);
        String stemRegex = "logfile_(\\d+)\\.txt";
        // when
        int result = FileFilterUtil.extractCounter(file, stemRegex);
        // then
        assertEquals(123, result, "The extracted counter should match the number in the file name");
    }

    @Test
    void shouldParseLeadingZerosCorrectly() throws IOException {
        // given
        String fileName = "archive_001.log";
        File file = createFileInTempDir(fileName);
        String stemRegex = "archive_(\\d+)\\.log";
        // when
        int result = FileFilterUtil.extractCounter(file, stemRegex);
        // then
        assertEquals(1, result, "Leading zeros should be ignored by Integer.parseInt");
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenFileNameDoesNotMatchRegex() throws IOException {
        // given
        String fileName = "unrelated.txt";
        File file = createFileInTempDir(fileName);
        String stemRegex = "logfile_(\\d+)\\.txt";
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, stemRegex), "Method should throw when the regex does not match the file name");
        assertTrue(ex.getMessage().contains(stemRegex));
        assertTrue(ex.getMessage().contains(fileName));
    }

    /**
     * Valid matches – the regex contains a capturing group that yields a numeric
     * string which can be parsed as {@code int}.
     */
    @ParameterizedTest(name = "[{index}] file=''{0}'', regex=''{1}'' → {2}")
    @MethodSource("validMatchesProvider")
    void shouldExtractCounterForValidMatches(String fileName, String stemRegex, int expected) throws IOException {
        File file = createFileInTempDir(fileName);
        int result = FileFilterUtil.extractCounter(file, stemRegex);
        assertEquals(expected, result);
    }

    /**
     * Exception scenarios – each entry defines the arguments (some may be {@code null})
     * and the exact exception type that must be thrown.
     */
    @ParameterizedTest(name = "[{index}] file=''{0}'', regex=''{1}'' → throws {2}")
    @MethodSource("exceptionCasesProvider")
    void shouldThrowExpectedException(String fileNameOrNull, String stemRegexOrNull, Class<? extends Throwable> expectedException) throws IOException {
        File file = (fileNameOrNull == null) ? null : createFileInTempDir(fileNameOrNull);
        assertThrows(expectedException, () -> FileFilterUtil.extractCounter(file, stemRegexOrNull));
    }
}
