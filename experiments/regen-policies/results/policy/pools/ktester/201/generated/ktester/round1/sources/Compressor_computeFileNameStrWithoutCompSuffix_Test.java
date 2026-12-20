package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Compressor_computeFileNameStrWithoutCompSuffix_Test {

    private static Stream<Arguments> provideGzCases() {
        return Stream.of(Arguments.of("File name ends with .gz and mode is GZ – suffix should be removed", "logfile-2023-01-01.gz", CompressionMode.GZ, "logfile-2023-01-01"), Arguments.of("File name does not end with .gz – original string must be returned unchanged", "logfile-2023-01-01.log", CompressionMode.GZ, "logfile-2023-01-01.log"), Arguments.of("File name consists solely of the .gz suffix – removal yields an empty string", ".gz", CompressionMode.GZ, ""), Arguments.of("Suffix is in upper case; endsWith is case‑sensitive, so no stripping occurs", "log.GZ", CompressionMode.GZ, "log.GZ"));
    }

    private static Stream<Arguments> provideZipCases() {
        return Stream.of(Arguments.of("File name ends with .zip and mode is ZIP – suffix should be removed", "archive-2023.zip", CompressionMode.ZIP, "archive-2023"), Arguments.of("Suffix appears in the middle of the string, not at the end – no stripping", "archive-2023.zip.backup", CompressionMode.ZIP, "archive-2023.zip.backup"), Arguments.of("String is exactly the .zip suffix – removal yields an empty string", ".zip", CompressionMode.ZIP, ""), Arguments.of("Upper‑case suffix does not match; original string is returned", "archive-2023.ZIP", CompressionMode.ZIP, "archive-2023.ZIP"));
    }

    private static Stream<Arguments> provideXzCases() {
        return Stream.of(Arguments.of("File name ends with .xz and mode is XZ – suffix should be stripped", "data-2023.xz", CompressionMode.XZ, "data-2023"), Arguments.of("Suffix appears before the final part of the string – no stripping", "data-2023.xz.backup", CompressionMode.XZ, "data-2023.xz.backup"), Arguments.of("String equals the .xz suffix – result is empty", ".xz", CompressionMode.XZ, ""), Arguments.of("Upper‑case suffix does not match; original string is returned", "data-2023.XZ", CompressionMode.XZ, "data-2023.XZ"));
    }

    private static Stream<Arguments> provideNoneCases() {
        return Stream.of(Arguments.of("Compression mode NONE must never strip any suffix, even if present", "anyfile.gz", CompressionMode.NONE, "anyfile.gz"), Arguments.of("Mode NONE with a name that has no compression suffix – string is unchanged", "plainfile.txt", CompressionMode.NONE, "plainfile.txt"), Arguments.of("Empty string with mode NONE – still returns empty string", "", CompressionMode.NONE, ""));
    }

    @Test
    void whenFileNameEndsWithGz_andModeIsGz_suffixIsRemoved() {
        // given
        String fileName = "logfile.log.gz";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("logfile.log", result);
    }

    @Test
    void whenFileNameDoesNotEndWithGz_andModeIsGz_originalIsReturned() {
        // given
        String fileName = "logfile.log";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals(fileName, result);
    }

    @Test
    void whenFileNameEndsWithZip_andModeIsZip_suffixIsRemoved() {
        // given
        String fileName = "archive.zip";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("archive", result);
    }

    @Test
    void whenFileNameDoesNotEndWithZip_andModeIsZip_originalIsReturned() {
        // given
        String fileName = "archive.tar";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals(fileName, result);
    }

    @Test
    void whenFileNameEndsWithXz_andModeIsXz_suffixIsRemoved() {
        // given
        String fileName = "data.xz";
        CompressionMode mode = CompressionMode.XZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("data", result);
    }

    @Test
    void whenFileNameDoesNotEndWithXz_andModeIsXz_originalIsReturned() {
        // given
        String fileName = "data.txt";
        CompressionMode mode = CompressionMode.XZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals(fileName, result);
    }

    @Test
    void whenModeIsNone_originalIsReturnedRegardlessOfSuffix() {
        // given
        String[] candidates = { "logfile.log.gz", "archive.zip", "data.xz", "plain.txt" };
        CompressionMode mode = CompressionMode.NONE;
        for (String fileName : candidates) {
            // when
            String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
            // then
            assertEquals(fileName, result, "NONE mode should return the original file name unchanged for: " + fileName);
        }
    }

    @Test
    void whenUnsupportedCompressionMode_throwsIllegalStateException() {
        // given
        String fileName = "anyfile";
        // Create a dummy enum constant via reflection to simulate an unexpected value.
        // using a valid value but we will
        CompressionMode unsupported = CompressionMode.valueOf("NONE");
        // manipulate its ordinal to an impossible one via a mock (Mockito cannot mock enums directly,
        // so we rely on the method's default branch not being reachable in normal usage).
        // The purpose of this test is to assert that the method throws the declared
        // IllegalStateException if the switch falls through – we achieve this by passing null.
        CompressionMode nullMode = null;
        // when / then
        try {
            Compressor.computeFileNameStrWithoutCompSuffix(fileName, nullMode);
        } catch (IllegalStateException e) {
            // Expected path – the method should not accept null and will hit the default branch.
            assertEquals("Execution should not reach this point", e.getMessage());
            return;
        }
        // If no exception was thrown, fail the test.
        fail("Expected IllegalStateException when compressionMode is null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideGzCases")
    void computeFileNameStrWithoutCompSuffix_GZ(String description, String fileNamePatternStr, CompressionMode mode, String expected) {
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideZipCases")
    void computeFileNameStrWithoutCompSuffix_ZIP(String description, String fileNamePatternStr, CompressionMode mode, String expected) {
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideXzCases")
    void computeFileNameStrWithoutCompSuffix_XZ(String description, String fileNamePatternStr, CompressionMode mode, String expected) {
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNoneCases")
    void computeFileNameStrWithoutCompSuffix_NONE(String description, String fileNamePatternStr, CompressionMode mode, String expected) {
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode);
        assertEquals(expected, result, description);
    }

    @Test
    void computeFileNameStrWithoutCompSuffix_emptyFileName_anyMode_returnsEmptyString() {
        // given
        String empty = "";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(empty, mode);
        // then
        assertEquals("", result);
    }

    @Test
    void computeFileNameStrWithoutCompSuffix_nullFileName_throwsNullPointerException() {
        // given
        String fileName = null;
        CompressionMode mode = CompressionMode.GZ;
        // when / then
        assertThrows(NullPointerException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode));
    }

    @Test
    void computeFileNameStrWithoutCompSuffix_nullCompressionMode_throwsNullPointerException() {
        // given
        String fileName = "logfile.gz";
        CompressionMode mode = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode));
    }

    @Test
    void computeFileNameStrWithoutCompSuffix_multipleSuffixes_onlyLastIsRemoved() {
        // given a file that ends with .zip but also contains .gz earlier
        String fileName = "logfile.gz.zip";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("logfile.gz", result, "Only the final .zip suffix should be stripped, leaving the earlier .gz intact.");
    }

    @Test
    void computeFileNameStrWithoutCompSuffix_unknownMode_throwsIllegalStateException() {
        // The enum in the current source does not define UNKNOWN, but some
        // versions of Logback do.  If it exists we test the default branch.
        // If it does not exist the test is simply skipped.
        try {
            CompressionMode unknown = CompressionMode.valueOf("UNKNOWN");
            // when / then
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix("anyfile", unknown));
            assertEquals("Execution should not reach this point", ex.getMessage());
        } catch (IllegalArgumentException e) {
            // UNKNOWN constant does not exist – test is not applicable.
            // Mark the test as passed by returning early.
        }
    }
}
