package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

// Mockito not actually needed but kept per template
@ExtendWith(MockitoExtension.class)
class FileFilterUtil_extractCounter_Test {

    /**
     * Temporary directory used for creating test files
     */
    private static Path tempDir;

    /**
     * A sample file that matches the stem regex
     */
    private File matchingFile;

    /**
     * A sample file that does NOT match the stem regex
     */
    private File nonMatchingFile;

    /**
     * Creates a temporary folder that lives for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException {
        tempDir = Files.createTempDirectory("FileFilterUtilTest");
    }

    /**
     * Creates fresh files before each test method.
     */
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // file name that matches the regex "log-(\\d+)\\.txt"
        Path matchingPath = Files.createFile(tempDir.resolve("log-42.txt"));
        matchingFile = matchingPath.toFile();
        // file name that does NOT match the same regex
        Path nonMatchingPath = Files.createFile(tempDir.resolve("logfile.txt"));
        nonMatchingFile = nonMatchingPath.toFile();
    }

    /**
     * Deletes the files created for a single test.
     */
    @AfterEach
    void teardownAfterEach() throws IOException {
        Files.deleteIfExists(matchingFile.toPath());
        Files.deleteIfExists(nonMatchingFile.toPath());
    }

    /**
     * Removes the temporary directory after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete any leftover files (should be none) and the directory itself
        Files.list(tempDir).forEach(p -> {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        });
        Files.deleteIfExists(tempDir);
    }

    static Stream<Arguments> validExtractionProvider() throws IOException {
        // 1) Simple integer with leading zeros
        Path p1 = Files.createFile(tempDir.resolve("log-2023-001.txt"));
        // 2) Another leading‑zero example
        Path p2 = Files.createFile(tempDir.resolve("log-2023-007.txt"));
        // 3) Regex with two capturing groups – only the first is used
        Path p3 = Files.createFile(tempDir.resolve("log-12-abc"));
        return Stream.of(Arguments.of(p1.toFile(), "log-2023-(\\d+)\\.txt", 1), Arguments.of(p2.toFile(), "log-2023-(\\d+)\\.txt", 7), Arguments.of(p3.toFile(), "log-(\\d+)-(.+)", 12));
    }

    @Test
    @DisplayName("extractCounter returns correct integer when filename matches regex")
    void shouldExtractCounterWhenRegexMatches() {
        // given
        String stemRegex = "log-(\\d+)\\.txt";
        // when
        int result = FileFilterUtil.extractCounter(matchingFile, stemRegex);
        // then
        assertEquals(42, result, "The extracted counter should be the numeric part captured by the regex");
    }

    @Test
    @DisplayName("extractCounter throws IllegalStateException when filename does not match regex")
    void shouldThrowWhenRegexDoesNotMatch() {
        // given
        String stemRegex = "log-(\\d+)\\.txt";
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(nonMatchingFile, stemRegex));
        assertTrue(ex.getMessage().contains("should match"), "Exception message should indicate the regex did not match the filename");
    }

    @Test
    @DisplayName("extractCounter propagates NumberFormatException for non‑numeric counter")
    void shouldPropagateNumberFormatExceptionWhenCounterIsNotNumeric() throws IOException {
        // given: create a file whose captured group is not a number
        Path badFilePath = Files.createFile(tempDir.resolve("log-abc.txt"));
        File badFile = badFilePath.toFile();
        String stemRegex = "log-(\\d+)\\.txt";
        // when / then
        assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(badFile, stemRegex));
        // cleanup the extra file
        Files.deleteIfExists(badFilePath);
    }

    // ---------- Valid counter extraction (including leading zeros & multiple groups) ----------
    @ParameterizedTest(name = "{index} => file={1}, regex={2}, expected={3}")
    @MethodSource("validExtractionProvider")
    @DisplayName("extractCounter correctly parses various valid filenames")
    void shouldExtractCounterForValidInputs(File file, String stemRegex, int expected) {
        assertEquals(expected, FileFilterUtil.extractCounter(file, stemRegex), "The extracted counter should match the expected value");
    }

    // ---------- Invalid regex match ----------
    @Test
    @DisplayName("extractCounter throws IllegalStateException when filename does not match supplied regex")
    void shouldThrowIllegalStateWhenRegexDoesNotMatchFile() {
        File file = new File(tempDir.resolve("log-2023.txt").toString());
        String stemRegex = "log-2023-(\\d+)\\.txt";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, stemRegex));
        assertTrue(ex.getMessage().contains("should match"));
    }

    @Test
    @DisplayName("extractCounter throws IllegalStateException for completely unrelated filename")
    void shouldThrowIllegalStateForUnrelatedFile() {
        File file = new File(tempDir.resolve("randomfile").toString());
        String stemRegex = "log-(\\d+)\\.txt";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, stemRegex));
        assertTrue(ex.getMessage().contains("should match"));
    }

    // ---------- Null or empty inputs ----------
    @Test
    @DisplayName("extractCounter throws NullPointerException when file argument is null")
    void shouldThrowNPEWhenFileIsNull() {
        String stemRegex = "log-(\\d+)";
        assertThrows(NullPointerException.class, () -> FileFilterUtil.extractCounter(null, stemRegex));
    }

    @Test
    @DisplayName("extractCounter throws IllegalStateException when regex is empty")
    void shouldThrowIllegalStateWhenRegexIsEmpty() {
        File file = new File(tempDir.resolve("log-1.txt").toString());
        String emptyRegex = "";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> FileFilterUtil.extractCounter(file, emptyRegex));
        assertTrue(ex.getMessage().contains("should match"));
    }

    @Test
    @DisplayName("extractCounter throws NullPointerException when stemRegex is null")
    void shouldThrowNPEWhenRegexIsNull() {
        File file = new File(tempDir.resolve("log-1.txt").toString());
        assertThrows(NullPointerException.class, () -> FileFilterUtil.extractCounter(file, null));
    }

    // ---------- Invalid regex syntax ----------
    @Test
    @DisplayName("extractCounter throws PatternSyntaxException for malformed regex")
    void shouldThrowPatternSyntaxExceptionForBadRegex() {
        File file = new File(tempDir.resolve("log-1.txt").toString());
        String badRegex = "[unclosed";
        assertThrows(PatternSyntaxException.class, () -> FileFilterUtil.extractCounter(file, badRegex));
    }

    // ---------- Regex without capturing group ----------
    @Test
    @DisplayName("extractCounter throws IndexOutOfBoundsException when regex has no capturing group")
    void shouldThrowIndexOutOfBoundsWhenNoCapturingGroup() throws IOException {
        Path p = Files.createFile(tempDir.resolve("log-123.txt"));
        // no ()
        String regex = "log-\\d+\\.txt";
        assertThrows(IndexOutOfBoundsException.class, () -> FileFilterUtil.extractCounter(p.toFile(), regex));
        Files.deleteIfExists(p);
    }

    // ---------- Empty captured group ----------
    @Test
    @DisplayName("extractCounter throws NumberFormatException when captured group is empty")
    void shouldThrowNumberFormatWhenGroupEmpty() throws IOException {
        Path p = Files.createFile(tempDir.resolve("log-.txt"));
        // group may be empty
        String regex = "log-(\\d*)\\.txt";
        assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(p.toFile(), regex));
        Files.deleteIfExists(p);
    }

    // ---------- Counter numeric overflow ----------
    @Test
    @DisplayName("extractCounter throws NumberFormatException when counter exceeds Integer.MAX_VALUE")
    void shouldThrowNumberFormatWhenOverflow() throws IOException {
        // 2147483648 = Integer.MAX_VALUE + 1
        Path p = Files.createFile(tempDir.resolve("log-2147483648.txt"));
        String regex = "log-(\\d+)\\.txt";
        assertThrows(NumberFormatException.class, () -> FileFilterUtil.extractCounter(p.toFile(), regex));
        Files.deleteIfExists(p);
    }
}