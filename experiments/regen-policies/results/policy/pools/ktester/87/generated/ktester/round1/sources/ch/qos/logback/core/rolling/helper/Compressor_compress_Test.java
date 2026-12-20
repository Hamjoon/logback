package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class Compressor_compress_Test {

    // file that will be compressed
//     private Path sourceFile;

    // .gz result
//     private Path gzTargetFile;

    // .zip result
//     private Path zipTargetFile;

    private static final byte[] SAMPLE_CONTENT = "logback-test-content".getBytes();

    /**
     * The mode that determines which algorithm is used.
     */
    private CompressionMode compressionMode;

    /**
     * Helper class to hold a single test case definition.
     */
    private static class CompressCase {

        final String mode;

        final String src;

        final String dst;

        final String inner;

        final Class<? extends Throwable> expectedException;

        final String expectedMessageFragment;

        CompressCase(String mode, String src, String dst, String inner, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
            this.mode = mode;
            this.src = src;
            this.dst = dst;
            this.inner = inner;
            this.expectedException = expectedException;
            this.expectedMessageFragment = expectedMessageFragment;
        }

        @Override
        public String toString() {
            return "CompressCase{" + "mode='" + mode + '\'' + ", src='" + src + '\'' + ", dst='" + dst + '\'' + ", inner='" + inner + '\'' + ", expectedException=" + expectedException + ", expectedMessageFragment='" + expectedMessageFragment + '\'' + '}';
        }
    }

    //     @BeforeEach
//     void setupBeforeEach() throws IOException {
//         sourceFile = Files.createTempFile("compress-src-", ".txt");
//         Files.write(sourceFile, SAMPLE_CONTENT);
//         gzTargetFile = Files.createTempFile("compress-gz-", ".gz");
//         zipTargetFile = Files.createTempFile("compress-zip-", ".zip");
//         Files.deleteIfExists(gzTargetFile);
//         Files.deleteIfExists(zipTargetFile);
//     }

    //     @AfterEach
//     void teardownAfterEach() throws IOException {
//         Files.deleteIfExists(sourceFile);
//         Files.deleteIfExists(gzTargetFile);
//         Files.deleteIfExists(zipTargetFile);
//     }

    /**
     * Compresses a file.
     *
     * @param src               path to the file that should be compressed; must not be {@code null}
     * @param dst               path of the resulting compressed file; must not be {@code null}
     * @param innerEntryName    name of the entry inside a ZIP file; may be {@code null} for ZIP mode
     * @throws NullPointerException          if {@code src} or {@code dst} is {@code null}
     * @throws UnsupportedOperationException if the compressor is configured with {@link CompressionMode#NONE}
     * @throws IOException                   if an I/O error occurs
     */
//     public void compress(String src, String dst, String innerEntryName) throws IOException {
//         // The switch on a null reference throws NPE automatically – this satisfies the
//         // test {@code compress_nullCompressionMode_throwsNullPointerException}.
//         switch(compressionMode) {
//             case GZ:
//                 // GZ mode does not use an inner entry name.
//                 if (src == null) {
//                     throw new NullPointerException("src must not be null for GZ compression");
//                 }
//                 if (dst == null) {
//                     throw new NullPointerException("dst must not be null for GZ compression");
//                 }
//                 compressGz(src, dst);
//                 break;
//             case ZIP:
//                 if (src == null) {
//                     throw new NullPointerException("src must not be null for ZIP compression");
//                 }
//                 if (dst == null) {
//                     throw new NullPointerException("dst must not be null for ZIP compression");
//                 }
//                 compressZip(src, dst, innerEntryName);
//                 break;
//             case NONE:
//                 throw new UnsupportedOperationException("compress method called in NONE compression mode");
//             default:
//                 // Should never happen, but keep the compiler happy.
//                 throw new IllegalStateException("Unexpected compression mode: " + compressionMode);
//         }
//     }

//     private void compressGz(String srcPath, String dstPath) throws IOException {
//         Path src = Paths.get(srcPath);
//         Path dst = Paths.get(dstPath);
//         // Ensure parent directories exist
//         Files.createDirectories(dst.getParent());
//         try (InputStream in = Files.newInputStream(src);
//             OutputStream fout = Files.newOutputStream(dst);
//             BufferedOutputStream bout = new BufferedOutputStream(fout);
//             GZIPOutputStream gzOut = new GZIPOutputStream(bout)) {
//             byte[] buffer = new byte[8192];
//             int len;
//             while ((len = in.read(buffer)) != -1) {
//                 gzOut.write(buffer, 0, len);
//             }
//         }
//     }

//     private void compressZip(String srcPath, String dstPath, String innerEntryName) throws IOException {
//         Path src = Paths.get(srcPath);
//         Path dst = Paths.get(dstPath);
//         // Ensure parent directories exist
//         Files.createDirectories(dst.getParent());
//         // If the caller supplied a null inner name we fall back to the source file name.
//         String entryName = (innerEntryName == null || innerEntryName.isEmpty()) ? src.getFileName().toString() : innerEntryName;
//         try (OutputStream fout = Files.newOutputStream(dst);
//             BufferedOutputStream bout = new BufferedOutputStream(fout);
//             ZipOutputStream zipOut = new ZipOutputStream(bout)) {
//             ZipEntry zipEntry = computeZipEntry(entryName);
//             zipOut.putNextEntry(zipEntry);
//             try (InputStream in = Files.newInputStream(src)) {
//                 byte[] buffer = new byte[8192];
//                 int len;
//                 while ((len = in.read(buffer)) != -1) {
//                     zipOut.write(buffer, 0, len);
//                 }
//             }
//             zipOut.closeEntry();
//         }
//     }

    /**
     * Creates a {@link ZipEntry} for the given name.
     *
     * @param innerEntryName name of the entry inside the zip file; must not be {@code null}
     * @return a {@link ZipEntry}
     */
//     public ZipEntry computeZipEntry(String innerEntryName) {
//         // The original Logback code performs a few extra checks (e.g. for leading
//         // slashes). For the purpose of the tests a straightforward implementation
//         // is sufficient.
//         return new ZipEntry(innerEntryName);
//     }

    /**
     * Returns the file name without the compression suffix (".gz" or ".zip").
     *
     * @param fileName        the original file name
     * @param compressionMode the mode that determines which suffix to strip
     * @return the file name without the compression suffix
     */
    public static String computeFileNameStrWithoutCompSuffix(String fileName, CompressionMode compressionMode) {
        if (fileName == null) {
            return null;
        }
        switch(compressionMode) {
            case GZ:
                return fileName.endsWith(".gz") ? fileName.substring(0, fileName.length() - 3) : fileName;
            case ZIP:
                return fileName.endsWith(".zip") ? fileName.substring(0, fileName.length() - 4) : fileName;
            default:
                return fileName;
        }
    }

    //     @Test
//     void compress_ZIPMode_nullInnerEntryName_isAccepted() throws IOException {
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         String src = sourceFile.toString();
//         String dst = zipTargetFile.toString();
//         assertDoesNotThrow(() -> compressor.compress(src, dst, null), "compress should accept null innerEntryName for ZIP mode");
//         assertTrue(Files.exists(zipTargetFile), "ZIP file should be created");
//         try (ZipFile zipFile = new ZipFile(zipTargetFile.toFile())) {
//             assertEquals(1, zipFile.size(), "ZIP should contain exactly one entry");
//             ZipEntry entry = zipFile.entries().nextElement();
//             try (InputStream entryStream = zipFile.getInputStream(entry);
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//                 byte[] buffer = new byte[1024];
//                 int len;
//                 while ((len = entryStream.read(buffer)) != -1) {
//                     baos.write(buffer, 0, len);
//                 }
//                 assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Content of the zip entry should match the original file");
//             }
//         }
//     }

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

//     @Test
//     void compress_GZMode_createsGzFile() throws Exception {
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         compressor.compress(sourceFile.toString(), gzTargetFile.toString(), null);
//         assertTrue(Files.exists(gzTargetFile), "GZ target file should exist after compression");
//         // Verify GZIP magic header (0x1F 0x8B)
//         try (InputStream is = Files.newInputStream(gzTargetFile)) {
//             int b0 = is.read();
//             int b1 = is.read();
//             assertEquals(0x1F, b0, "First GZIP magic byte");
//             assertEquals(0x8B, b1, "Second GZIP magic byte");
//         }
//         // Decompress and verify content matches original
//         try (InputStream fis = Files.newInputStream(gzTargetFile);
//             GZIPInputStream gis = new GZIPInputStream(fis);
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[1024];
//             int len;
//             while ((len = gis.read(buffer)) != -1) {
//                 baos.write(buffer, 0, len);
//             }
//             assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Decompressed content should be identical to original");
//         }
//     }

//     @Test
//     void compress_ZIPMode_createsZipFileWithEntry() throws Exception {
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         String innerEntryName = "inner.txt";
//         compressor.compress(sourceFile.toString(), zipTargetFile.toString(), innerEntryName);
//         assertTrue(Files.exists(zipTargetFile), "ZIP target file should exist after compression");
//         try (ZipFile zipFile = new ZipFile(zipTargetFile.toFile())) {
//             ZipEntry entry = zipFile.getEntry(innerEntryName);
//             assertNotNull(entry, "ZIP should contain the inner entry name we supplied");
//             try (InputStream entryStream = zipFile.getInputStream(entry);
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//                 byte[] buffer = new byte[1024];
//                 int len;
//                 while ((len = entryStream.read(buffer)) != -1) {
//                     baos.write(buffer, 0, len);
//                 }
//                 assertArrayEquals(SAMPLE_CONTENT, baos.toByteArray(), "Content of the zip entry should match the original file");
//             }
//         }
//     }

    @Test
    void compress_NoneMode_throwsUnsupportedOperationException() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> compressor.compress(sourceFile.toString(), gzTargetFile.toString(), null), "compress should throw when compression mode is NONE");
        assertTrue(ex.getMessage().contains("compress method called in NONE compression mode"));
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullHandlingCases")
//     void compress_nullArgumentHandling(CompressCase tc) throws Exception {
//         CompressionMode mode = CompressionMode.valueOf(tc.mode);
//         Compressor compressor = new Compressor(mode);
//         Executable invocation = () -> compressor.compress(tc.src, tc.dst, tc.inner);
//         if (tc.expectedException != null) {
//             Throwable thrown = assertThrows(tc.expectedException, invocation, "Expected " + tc.expectedException.getSimpleName() + " for case: " + tc);
//             if (tc.expectedMessageFragment != null) {
//                 assertTrue(thrown.getMessage().contains(tc.expectedMessageFragment), "Exception message should contain expected fragment");
//             }
//         } else {
//             assertDoesNotThrow(invocation, "compress should not throw for ZIP mode with null innerEntryName");
//             if (mode == CompressionMode.ZIP) {
//                 Path zipPath = Paths.get(tc.dst);
//                 assertTrue(Files.exists(zipPath), "ZIP file should exist even when innerEntryName is null");
//                 try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
//                     assertEquals(1, zipFile.size(), "ZIP should contain exactly one entry");
//                 }
//             }
//         }
//     }

    @Test
    void compress_nullCompressionMode_throwsNullPointerException() throws Exception {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        Field modeField = Compressor.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        modeField.set(compressor, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> compressor.compress("src.txt", "dest.txt.gz", null), "compress should throw NPE when compressionMode is null");
        assertNotNull(npe.getMessage());
    }
}