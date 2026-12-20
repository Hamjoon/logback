package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Compressor_computeFileNameStrWithoutCompSuffix_Test {

    static Stream<Arguments> gzEndsWithProvider() {
        return Stream.of(arguments("logfile-2023-01-01.gz", "logfile-2023-01-01"));
    }

    static Stream<Arguments> gzNoEndsProvider() {
        return Stream.of(arguments("logfile-2023-01-01", "logfile-2023-01-01"));
    }

    static Stream<Arguments> zipEndsProvider() {
        return Stream.of(arguments("archive-2023.zip", "archive-2023"));
    }

    static Stream<Arguments> zipNoEndsProvider() {
        return Stream.of(arguments("archive-2023", "archive-2023"));
    }

    static Stream<String> noneProvider() {
        return Stream.of("anyfile.log");
    }

    static Stream<CompressionMode> nullFileNameProvider() {
        return Stream.of(CompressionMode.GZ, CompressionMode.ZIP);
    }

    static Stream<Arguments> emptyFileNameProvider() {
        return Stream.of(arguments("", CompressionMode.GZ), arguments("", CompressionMode.ZIP), arguments("", CompressionMode.NONE));
    }

    static Stream<Arguments> caseSensitiveProvider() {
        return Stream.of(arguments("logfile.GZ", CompressionMode.GZ, "logfile.GZ"), arguments("archive.ZIP", CompressionMode.ZIP, "archive.ZIP"));
    }

    static Stream<Arguments> multipleSuffixesProvider() {
        return Stream.of(// GZ mode – final suffix is .zip, so nothing is stripped
        arguments("logfile-2023-01-01.gz.zip", CompressionMode.GZ, "logfile-2023-01-01.gz.zip"), // ZIP mode – final suffix is .zip, it is stripped, leaving the .gz part
        arguments("logfile-2023-01-01.gz.zip", CompressionMode.ZIP, "logfile-2023-01-01.gz"));
    }

    static Stream<Arguments> suffixOnlyProvider() {
        return Stream.of(arguments(".gz", CompressionMode.GZ, ""), arguments(".zip", CompressionMode.ZIP, ""));
    }

    static Stream<Arguments> intermediateSuffixProvider() {
        return Stream.of(arguments("archive.tar.gz", CompressionMode.GZ, "archive.tar"), arguments("archive.tar.zip", CompressionMode.ZIP, "archive.tar"));
    }

    @Test
    void whenCompressionModeIsGz_andFileEndsWithGz_thenSuffixIsRemoved() {
        // given
        String fileName = "logfile.gz";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("logfile", result);
    }

    @Test
    void whenCompressionModeIsGz_andFileDoesNotEndWithGz_thenOriginalIsReturned() {
        // given
        String fileName = "logfile.txt";
        CompressionMode mode = CompressionMode.GZ;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals(fileName, result);
    }

    @Test
    void whenCompressionModeIsZip_andFileEndsWithZip_thenSuffixIsRemoved() {
        // given
        String fileName = "archive.zip";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals("archive", result);
    }

    @Test
    void whenCompressionModeIsZip_andFileDoesNotEndWithZip_thenOriginalIsReturned() {
        // given
        String fileName = "archive.tar";
        CompressionMode mode = CompressionMode.ZIP;
        // when
        String result = Compressor.computeFileNameStrWithoutCompSuffix(fileName, mode);
        // then
        assertEquals(fileName, result);
    }

    @Test
    void whenCompressionModeIsNone_thenOriginalIsReturnedRegardlessOfSuffix() {
        // given
        String fileNameWithGz = "data.gz";
        String fileNameWithZip = "data.zip";
        CompressionMode mode = CompressionMode.NONE;
        // when
        String resultGz = Compressor.computeFileNameStrWithoutCompSuffix(fileNameWithGz, mode);
        String resultZip = Compressor.computeFileNameStrWithoutCompSuffix(fileNameWithZip, mode);
        // then
        assertEquals(fileNameWithGz, resultGz);
        assertEquals(fileNameWithZip, resultZip);
    }

    @Test
    void whenCompressionModeIsNull_thenNullPointerExceptionIsThrown() {
        // given
        String fileName = "anyfile.txt";
        // when / then
        assertThrows(NullPointerException.class, () -> {
            Compressor.computeFileNameStrWithoutCompSuffix(fileName, null);
        });
    }

    @ParameterizedTest(name = "[{index}] GZ ends with .gz : {0}")
    @MethodSource("gzEndsWithProvider")
    void gzEndsWithSuffix(String fileNamePatternStr, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, CompressionMode.GZ));
    }

    @ParameterizedTest(name = "[{index}] GZ does NOT end with .gz : {0}")
    @MethodSource("gzNoEndsProvider")
    void gzDoesNotEndWithSuffix(String fileNamePatternStr, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, CompressionMode.GZ));
    }

    @ParameterizedTest(name = "[{index}] ZIP ends with .zip : {0}")
    @MethodSource("zipEndsProvider")
    void zipEndsWithSuffix(String fileNamePatternStr, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, CompressionMode.ZIP));
    }

    @ParameterizedTest(name = "[{index}] ZIP does NOT end with .zip : {0}")
    @MethodSource("zipNoEndsProvider")
    void zipDoesNotEndWithSuffix(String fileNamePatternStr, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, CompressionMode.ZIP));
    }

    @ParameterizedTest(name = "[{index}] NONE mode returns unchanged : {0}")
    @MethodSource("noneProvider")
    void noneModeReturnsOriginal(String fileNamePatternStr) {
        assertEquals(fileNamePatternStr, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, CompressionMode.NONE));
    }

    @ParameterizedTest(name = "[{index}] Null fileNamePatternStr throws NPE (mode={1})")
    @MethodSource("nullFileNameProvider")
    void nullFileNameThrowsNPE(CompressionMode mode) {
        assertThrows(NullPointerException.class, () -> Compressor.computeFileNameStrWithoutCompSuffix(null, mode));
    }

    @ParameterizedTest(name = "[{index}] Empty fileNamePatternStr returns empty (mode={1})")
    @MethodSource("emptyFileNameProvider")
    void emptyFileNameReturnsEmpty(String fileNamePatternStr, CompressionMode mode) {
        assertEquals("", Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode));
    }

    @ParameterizedTest(name = "[{index}] Case‑sensitive handling (mode={1})")
    @MethodSource("caseSensitiveProvider")
    void caseSensitiveSuffixHandling(String fileNamePatternStr, CompressionMode mode, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode));
    }

    @ParameterizedTest(name = "[{index}] Multiple suffixes (mode={1})")
    @MethodSource("multipleSuffixesProvider")
    void multipleSuffixesHandling(String fileNamePatternStr, CompressionMode mode, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode));
    }

    @ParameterizedTest(name = "[{index}] File name equal to suffix only (mode={1})")
    @MethodSource("suffixOnlyProvider")
    void suffixOnlyFileName(String fileNamePatternStr, CompressionMode mode, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode));
    }

    @ParameterizedTest(name = "[{index}] Intermediate suffix before final suffix (mode={1})")
    @MethodSource("intermediateSuffixProvider")
    void intermediateSuffixHandling(String fileNamePatternStr, CompressionMode mode, String expected) {
        assertEquals(expected, Compressor.computeFileNameStrWithoutCompSuffix(fileNamePatternStr, mode));
    }
}
