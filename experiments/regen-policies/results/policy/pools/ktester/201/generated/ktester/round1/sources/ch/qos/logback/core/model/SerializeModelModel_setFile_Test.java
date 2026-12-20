package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_setFile_Test {

    private SerializeModelModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        model = null;
    }

    /**
     * Provides a stream of arguments for the "basic assignments" group.
     * Each argument consists of:
     *   1. The value passed to {@code setFile}
     *   2. The expected value returned by {@code getFile}
     *   3. A short description (used as the test's display name)
     */
    private static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(Arguments.of("example.txt", "example.txt", "Assign a typical non‑empty file name"), Arguments.of("", "", "Assign an empty string – should be stored unchanged"), Arguments.of(null, null, "Pass null – the field should become null without exception"), Arguments.of("   ", "   ", "Assign a whitespace‑only string – whitespace must be preserved"), Arguments.of("very_long_file_name_...........................................................................txt", "very_long_file_name_...........................................................................txt", "Assign a very long file name – no length limitation should exist"));
    }

    private static Stream<Arguments> specialCharsProvider() {
        return Stream.of(Arguments.of("file\nname.txt", "file\nname.txt", "String containing a newline character"), Arguments.of("dir/subdir/file.txt", "dir/subdir/file.txt", "Typical relative path with forward slashes"), Arguments.of("C:\\temp\\file.txt", "C:\\temp\\file.txt", "Windows style absolute path with backslashes"), Arguments.of("文件.txt", "文件.txt", "Unicode (non‑ASCII) filename"), Arguments.of("  leading_and_trailing_spaces.txt  ", "  leading_and_trailing_spaces.txt  ", "String with leading and trailing whitespace"));
    }

    @Test
    @DisplayName("setFile should store the provided filename and be retrievable via getFile")
    void testSetFileStoresFileName() {
        // given
        String expectedFileName = "logs/app.log";
        // when
        model.setFile(expectedFileName);
        // then
        assertEquals(expectedFileName, model.getFile(), "The file name set via setFile should be returned by getFile");
    }

    @Test
    @DisplayName("setFile should allow overwriting an existing file name")
    void testSetFileOverwritesPreviousValue() {
        // given
        String firstFile = "logs/first.log";
        String secondFile = "logs/second.log";
        // when
        model.setFile(firstFile);
        model.setFile(secondFile);
        // then
        assertEquals(secondFile, model.getFile(), "The second call to setFile should overwrite the previous value");
    }

    @Test
    @DisplayName("setFile should handle null values gracefully")
    void testSetFileWithNull() {
        // given
        String nullFile = null;
        // when
        model.setFile(nullFile);
        // then
        assertNull(model.getFile(), "When null is passed to setFile, getFile should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicAssignmentsProvider")
    @DisplayName("setFile basic assignment cases")
    void testSetFileBasicAssignments(String input, String expected, String description) {
        // when
        model.setFile(input);
        // then
        assertEquals(expected, model.getFile(), () -> "Failed case: " + description);
    }

    @Test
    @DisplayName("setFile called twice with the same value should remain idempotent")
    void testSetFileIdempotentSameValue() {
        // given
        String fileName = "example.txt";
        // when
        model.setFile(fileName);
        // second call with the same value
        model.setFile(fileName);
        // then
        assertEquals(fileName, model.getFile(), "Calling setFile repeatedly with the same value should not change the stored value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("specialCharsProvider")
    @DisplayName("setFile special characters and Unicode cases")
    void testSetFileSpecialCharacters(String input, String expected, String description) {
        // when
        model.setFile(input);
        // then
        assertEquals(expected, model.getFile(), () -> "Failed case: " + description);
    }
}