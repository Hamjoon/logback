package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Compressor_computeFileNameStrWithoutCompSuffix_Test {

    private static Stream<Arguments> gzModeProvider() {
        return Stream.of(Arguments.of("Ends with .gz – suffix should be removed", "logfile-2023-01-01.gz", "logfile-2023-01-01"), Arguments.of("Does not end with .gz – unchanged", "logfile-2023-01-01.log", "logfile-2023-01-01.log"), Arguments.of("Empty filename – unchanged", "", ""), Arguments.of("Only the suffix .gz – results in empty string", ".gz", ""), Arguments.of("Trailing .gz after another extension – only last suffix removed", "archive.tar.gz", "archive.tar"), Arguments.of("Upper‑case .GZ – not stripped (case‑sensitive)", "logfile-2023-01-01.GZ", "logfile-2023-01-01.GZ"));
    }

    private static Stream<Arguments> zipModeProvider() {
        return Stream.of(Arguments.of("Ends with .zip – suffix should be removed", "logfile-2023-01-01.zip", "logfile-2023-01-01"), Arguments.of("Does not end with .zip – unchanged", "logfile-2023-01-01.log", "logfile-2023-01-01.log"), Arguments.of("Empty filename – unchanged", "", ""), Arguments.of("Only the suffix .zip – results in empty string", ".zip", ""), Arguments.of("Trailing .zip after another extension – only last suffix removed", "archive.tar.zip", "archive.tar"), Arguments.of("Upper‑case .ZIP – not stripped (case‑sensitive)", "logfile-2023-01-01.ZIP", "logfile-2023-01-01.ZIP"), Arguments.of(".gz suffix should NOT be stripped in ZIP mode", "logfile-2023-01-01.gz", "logfile-2023-01-01.gz"));
    }

    private static Stream<Arguments> noneModeProvider() {
        return Stream.of(Arguments.of("Regular filename – unchanged", "logfile-2023-01-01.log", "logfile-2023-01-01.log"), Arguments.of(".gz suffix – unchanged", "logfile-2023-01-01.gz", "logfile-2023-01-01.gz"), Arguments.of(".zip suffix – unchanged", "logfile-2023-01-01.zip", "logfile-2023-01-01.zip"), Arguments.of("Empty filename – unchanged", "", ""));
    }

    @Test
    void whenGzModeAndFilenameEndsWithGz_thenSuffixIsRemoved() {
        // given
        String original = "logfile.log.gz";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(original, mode);
        // then
        assertEquals("logfile.log", result, "The .gz suffix should be stripped when compression mode is GZ");
    }

    @Test
    void whenGzModeAndFilenameDoesNotEndWithGz_thenReturnedUnchanged() {
        // given
        String original = "logfile.log";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(original, mode);
        // then
        assertEquals(original, result, "Filename without .gz suffix should be returned unchanged for GZ mode");
    }

    @Test
    void whenZipModeAndFilenameEndsWithZip_thenSuffixIsRemoved() {
        // given
        String original = "archive.log.zip";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(original, mode);
        // then
        assertEquals("archive.log", result, "The .zip suffix should be stripped when compression mode is ZIP");
    }

    @Test
    void whenZipModeAndFilenameDoesNotEndWithZip_thenReturnedUnchanged() {
        // given
        String original = "archive.log";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(original, mode);
        // then
        assertEquals(original, result, "Filename without .zip suffix should be returned unchanged for ZIP mode");
    }

    @Test
    void whenNoneMode_thenFilenameReturnedUnchangedRegardlessOfSuffix() {
        // given
        String withGz = "data.txt.gz";
        String withZip = "data.txt.zip";
        String plain = "data.txt";
        CompressionMode mode = CompressionMode.NONE;
        // when
        String resultGz = Compressor.computeFileNameStrWithoutCompSuffix(withGz, mode);
        String resultZip = Compressor.computeFileNameStrWithoutCompSuffix(withZip, mode);
        String resultPlain = Compressor.computeFileNameStrWithoutCompSuffix(plain, mode);
        // then
        assertAll(() -> assertEquals(withGz, resultGz, "NONE mode must not strip .gz"), () -> assertEquals(withZip, resultZip, "NONE mode must not strip .zip"), () -> assertEquals(plain, resultPlain, "NONE mode must return unchanged filename"));
    }

    @Test
    void whenCompressionModeIsNull_thenThrowsNullPointerException() {
        // given
        String filename = "anyfile.log.gz";
        // when / then
        assertThrows(NullPointerException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix(filename, null), "Passing a null CompressionMode should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("gzModeProvider")
    void gzModeTests(String description, String input, String expected) {
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.GZ);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("zipModeProvider")
    void zipModeTests(String description, String input, String expected) {
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.ZIP);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("noneModeProvider")
    void noneModeTests(String description, String input, String expected) {
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(input, CompressionMode.NONE);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void whenFileNameIsNull_thenThrowsNullPointerException() {
        // given
        String filename = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix(filename, CompressionMode.GZ), "Passing a null filename should throw NullPointerException");
    }
}
