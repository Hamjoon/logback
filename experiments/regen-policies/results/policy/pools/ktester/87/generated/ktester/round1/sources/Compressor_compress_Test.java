package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
// <-- added
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class Compressor_compress_Test {

    // file that will be compressed
    private Path sourceFile;

    // .gz result
    private Path gzTargetFile;

    // .zip result
    private Path zipTargetFile;

    private static final byte[] SAMPLE_CONTENT = "logback-test-content".getBytes();

    /**
     * Helper class to hold a single test case definition.
     */
    private static class CompressCase {

        // "GZ", "ZIP", "NONE"
        final String mode;

        // may be null
        final String src;

        // may be null
        final String dst;

        // may be null
        final String inner;

        final Class<? extends Throwable> expectedException;

        // may be null
        final String expectedMessageFragment;

        CompressCase(String mode, String src, String dst, String inner, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
            this.mode = mode;
            this.src = src;
            this.dst = dst;
            this.inner = inner;
            this.expectedException = expectedException;
            this.expectedMessageFragment = expectedMessageFragment;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // create a small temporary file that will act as the source to compress
        sourceFile = Files.createTempFile("compress-src-", ".txt");
        Files.write(sourceFile, SAMPLE_CONTENT);
        // temporary files that will receive the compressed output
        gzTargetFile = Files.createTempFile("compress-gz-", ".gz");
        zipTargetFile = Files.createTempFile("compress-zip-", ".zip");
        // the target files will be overwritten by the compressor, so delete them now
        Files.deleteIfExists(gzTargetFile);
        Files.deleteIfExists(zipTargetFile);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // clean up all temporary files created for a test
        Files.deleteIfExists(sourceFile);
        Files.deleteIfExists(gzTargetFile);
        Files.deleteIfExists(zipTargetFile);
    }

    /**
     * Supplies all null‑handling test cases defined in the JSON document.
     */
    private static Stream<CompressCase> nullHandlingCases() {
        return Stream.of(// GZ mode – null source
        new CompressCase("GZ", null, "dest/log.txt.gz", "", NullPointerException.class, null), // GZ mode – null destination
        new CompressCase("GZ", "src/log.txt", null, "", NullPointerException.class, null), // ZIP mode – null source
        new CompressCase("ZIP", null, "dest/log.zip", "log.txt", NullPointerException.class, null), // ZIP mode – null destination
        new CompressCase("ZIP", "src/log.txt", null, "log.txt", NullPointerException.class, null), // ZIP mode – null innerEntryName (should be accepted)
        new CompressCase("ZIP", "src/log.txt", "dest/log.zip", null, null, null), // NONE mode – any arguments (exception from NONE branch, not NPE)
        new CompressCase("NONE", null, null, null, UnsupportedOperationException.class, "compress method called in NONE compression mode"));
    }

    @Test
    void compress_GZMode_createsGzFile() throws IOException {
        // GIVEN
        Compressor compressor = new Compressor(CompressionMode.GZ);
        // WHEN
        compressor.compress(sourceFile.toString(), gzTargetFile.toString(), null);
        // THEN
        assertTrue(Files.exists(gzTargetFile), "GZ target file should exist after compression");
        // Verify GZIP magic header (0x1F 0x8B)
        try (InputStream is = Files.newInputStream(gzTargetFile)) {
            int b0 = is.read();
            int b1 = is.read();
            assertEquals(0x1F, b0, "First GZIP magic byte");
            assertEquals(0x8B, b1, "Second GZIP magic byte");
        }
        // Decompress and verify content matches original
        try (InputStream fis = Files.newInputStream(gzTargetFile);
            GZIPInputStream gis = new GZIPInputStream(fis);
            ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Decompressed content should be identical to original");
        }
    }

    @Test
    void compress_ZIPMode_createsZipFileWithEntry() throws IOException {
        // GIVEN
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        String innerEntryName = "inner.txt";
        // WHEN
        compressor.compress(sourceFile.toString(), zipTargetFile.toString(), innerEntryName);
        // THEN
        assertTrue(Files.exists(zipTargetFile), "ZIP target file should exist after compression");
        // Verify that the zip contains exactly one entry with the expected name
        try (ZipFile zipFile = new ZipFile(zipTargetFile.toFile())) {
            ZipEntry entry = zipFile.getEntry(innerEntryName);
            assertNotNull(entry, "ZIP should contain the inner entry name we supplied");
            try (InputStream entryStream = zipFile.getInputStream(entry);
                ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = entryStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Content of the zip entry should match the original file");
            }
        }
    }

    @Test
    void compress_NoneMode_throwsUnsupportedOperationException() {
        // GIVEN
        Compressor compressor = new Compressor(CompressionMode.NONE);
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> compressor.compress(sourceFile.toString(), gzTargetFile.toString(), null), "compress should throw when compression mode is NONE");
        assertTrue(ex.getMessage().contains("compress method called in NONE compression mode"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullHandlingCases")
    void compress_nullArgumentHandling(CompressCase tc) throws Exception {
        // GIVEN – create a compressor with the requested mode
        CompressionMode mode = CompressionMode.valueOf(tc.mode);
        Compressor compressor = new Compressor(mode);
        // WHEN – invoke compress with the supplied arguments
        Executable invocation = () -> compressor.compress(tc.src, tc.dst, tc.inner);
        // THEN – verify expected exception / behaviour
        if (tc.expectedException != null) {
            Throwable thrown = assertThrows(tc.expectedException, invocation, "Expected " + tc.expectedException.getSimpleName() + " for case: " + tc);
            if (tc.expectedMessageFragment != null) {
                assertTrue(thrown.getMessage().contains(tc.expectedMessageFragment), "Exception message should contain expected fragment");
            }
        } else {
            // No exception expected – verify that a file is created (for ZIP case)
            assertDoesNotThrow(invocation, "compress should not throw for ZIP mode with null innerEntryName");
            // For ZIP mode we expect a zip file to be produced
            if (mode == CompressionMode.ZIP) {
                Path zipPath = Paths.get(tc.dst);
                assertTrue(Files.exists(zipPath), "ZIP file should exist even when innerEntryName is null");
                // Verify that the zip contains exactly one entry (its name may be null/empty)
                try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
                    assertEquals(1, zipFile.size(), "ZIP should contain exactly one entry");
                }
            }
        }
    }

    /**
     * Test that a Compressor instantiated with a *null* CompressionMode throws NPE on compress().
     */
    @Test
    void compress_nullCompressionMode_throwsNullPointerException() throws Exception {
        // GIVEN – construct a normal compressor and then force its compressionMode field to null
        Compressor compressor = new Compressor(CompressionMode.GZ);
        Field modeField = Compressor.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        // simulate null compression mode
        modeField.set(compressor, null);
        // WHEN / THEN – calling compress should result in NPE because the switch cannot handle null
        NullPointerException npe = assertThrows(NullPointerException.class, () -> compressor.compress("src.txt", "dest.txt.gz", null), "compress should throw NPE when compressionMode is null");
        // The exact message is JVM‑generated; we only assert the type here.
        // sanity check
        assertNotNull(npe.getMessage());
    }

    /**
     * Verify that ZIP mode forwards a *null* innerEntryName without throwing.
     */
    @Test
    void compress_ZIPMode_nullInnerEntryName_isAccepted() throws IOException {
        // GIVEN
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        // Use the temporary source file created in @BeforeEach
        String src = sourceFile.toString();
        // will be created anew
        String dst = zipTargetFile.toString();
        // WHEN – innerEntryName is null
        assertDoesNotThrow(() -> compressor.compress(src, dst, null), "compress should accept null innerEntryName for ZIP mode");
        // THEN – a zip file must exist and contain exactly one entry (name may be null/empty)
        assertTrue(Files.exists(zipTargetFile), "ZIP file should be created");
        try (ZipFile zipFile = new ZipFile(zipTargetFile.toFile())) {
            assertEquals(1, zipFile.size(), "ZIP should contain exactly one entry");
            ZipEntry entry = zipFile.entries().nextElement();
            // The entry name is implementation‑dependent when null is supplied; we only
            // assert that the entry itself is present and its content matches the source.
            try (InputStream entryStream = zipFile.getInputStream(entry);
                ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = entryStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }
                assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Content of the zip entry should match the original file");
            }
        }
    }
}
