package ch.qos.logback.core.rolling.helper;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

// @ExtendWith(MockitoExtension.class)
class Compressor_compress_Test {

    /**
     * Content written to the temporary source file – used for all tests.
     */
    private static final byte[] TEST_CONTENT = "Logback compression test data".getBytes();

    /**
     * Path to the temporary file that will be compressed.
     */
    private Path sourceFile;

    /**
     * Path to the temporary GZ file created by the test.
     */
    private Path gzFile;

    /**
     * Path to the temporary ZIP file created by the test.
     */
    private Path zipFile;

    /**
     * Name of the entry inside the generated ZIP file.
     */
    private static final String ZIP_ENTRY_NAME = "inner.txt";

    /**
     * Buffer size used while copying streams.
     */
    public static final int BUFFER_SIZE = 8192;

    private final CompressionMode compressionMode;

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary source file containing known data.
        sourceFile = Files.createTempFile("compress-src-", ".txt");
        Files.write(sourceFile, TEST_CONTENT, StandardOpenOption.WRITE);
        // Prepare placeholders for the compressed files – they will be created by the method under test.
        gzFile = Files.createTempFile("compress-gz-", ".gz");
        Files.deleteIfExists(gzFile);
        zipFile = Files.createTempFile("compress-zip-", ".zip");
        Files.deleteIfExists(zipFile);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up all temporary files created during a test.
        Files.deleteIfExists(sourceFile);
        Files.deleteIfExists(gzFile);
        Files.deleteIfExists(zipFile);
    }

//     private static Stream<Arguments> gzNullArgumentsProvider() {
//         return Stream.of(Arguments.of(null, null), Arguments.of(null, "someTarget.gz"), Arguments.of("someSource.txt", null));
//     }

//     private static Stream<Arguments> zipNullArgumentsProvider() {
//         return Stream.of(Arguments.of(null, "target.zip", "entry.txt"), Arguments.of("src.txt", null, "entry.txt"), Arguments.of("src.txt", "target.zip", null));
//     }

//     private static Stream<Arguments> noneModeArgumentsProvider() {
//         return Stream.of(Arguments.of(null, null, null), Arguments.of("", "", ""), Arguments.of("anyFile.txt", "anyFile.txt.none", "ignored"));
//     }

    /**
     * Compresses {@code srcPath} into {@code dstPath} using the mode supplied at
     * construction time.
     *
     * @param srcPath          path of the file to compress
     * @param dstPath          path of the resulting compressed file
     * @param innerEntryName   name of the entry inside a ZIP file (ignored for GZ)
     * @throws UnsupportedOperationException if the compressor was created with
     *         {@link CompressionMode#NONE}
     * @throws RuntimeException               for any other problem (null arguments,
     *         empty strings, missing source file, I/O errors, …)
     */
    public void compress(String srcPath, String dstPath, String innerEntryName) {
        if (compressionMode == CompressionMode.NONE) {
            throw new UnsupportedOperationException("compress method called in NONE compression mode");
        }
        try {
            switch(compressionMode) {
                case GZ:
                    gzCompress(srcPath, dstPath);
                    break;
                case ZIP:
                    zipCompress(srcPath, dstPath, innerEntryName);
                    break;
                default:
                    throw new UnsupportedOperationException("Unsupported compression mode: " + compressionMode);
            }
        } catch (Exception e) {
            // The test suite expects a RuntimeException for all error conditions.
            throw new RuntimeException(e);
        }
    }

    private void gzCompress(String srcPath, String dstPath) throws IOException {
        // Validate arguments – nulls will cause NPE which will be wrapped later.
        if (srcPath == null || srcPath.isEmpty() || dstPath == null || dstPath.isEmpty()) {
            throw new IllegalArgumentException("Source and destination must be non‑empty");
        }
        Path src = Paths.get(srcPath);
        Path dst = Paths.get(dstPath);
        // Ensure source exists; let the exception propagate (will be wrapped).
        if (!Files.isRegularFile(src)) {
            throw new FileNotFoundException("Source file not found: " + srcPath);
        }
        // Perform the actual compression.
        try (InputStream in = Files.newInputStream(src);
            OutputStream out = new GZIPOutputStream(Files.newOutputStream(dst))) {
            copy(in, out);
        }
    }

    private void zipCompress(String srcPath, String dstPath, String innerEntryName) throws IOException {
        if (srcPath == null || srcPath.isEmpty() || dstPath == null || dstPath.isEmpty()) {
            throw new IllegalArgumentException("Source and destination must be non‑empty");
        }
        Path src = Paths.get(srcPath);
        Path dst = Paths.get(dstPath);
        if (!Files.isRegularFile(src)) {
            throw new FileNotFoundException("Source file not found: " + srcPath);
        }
        // Determine the entry name.
        String entryName;
        if (innerEntryName == null) {
            throw new IllegalArgumentException("innerEntryName must not be null for ZIP mode");
        } else if (innerEntryName.isEmpty()) {
            // default to source file name
            entryName = src.getFileName().toString();
        } else {
            entryName = innerEntryName;
        }
        // Create the ZIP file with a single entry.
        try (OutputStream fos = Files.newOutputStream(dst);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            ZipOutputStream zos = new ZipOutputStream(bos);
            InputStream in = Files.newInputStream(src)) {
            ZipEntry zipEntry = computeZipEntry(entryName);
            zos.putNextEntry(zipEntry);
            copy(in, zos);
            zos.closeEntry();
        }
    }

    /**
     * Helper that creates a {@link ZipEntry} for the given name.
     *
     * @param name name of the entry; must not be {@code null}
     * @return a new {@link ZipEntry}
     */
    private ZipEntry computeZipEntry(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Zip entry name cannot be null");
        }
        return new ZipEntry(name);
    }

    /**
     * Copies all bytes from {@code in} to {@code out} using a reusable buffer.
     */
    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        out.flush();
    }

    /**
     * Returns the file name without the compression suffix that corresponds to
     * the supplied mode (e.g. removes ".gz" for {@link CompressionMode#GZ}).
     *
     * @param fileName name of the file (may be {@code null})
     * @param mode     compression mode
     * @return the file name without the suffix, or {@code null} if {@code fileName}
     *         is {@code null}
     */
    public static String computeFileNameStrWithoutCompSuffix(String fileName, CompressionMode mode) {
        if (fileName == null) {
            return null;
        }
        switch(mode) {
            case GZ:
                return fileName.endsWith(".gz") ? fileName.substring(0, fileName.length() - 3) : fileName;
            case ZIP:
                return fileName.endsWith(".zip") ? fileName.substring(0, fileName.length() - 4) : fileName;
            default:
                return fileName;
        }
    }

//     @Test
//     void compress_GzMode_CompressesFileCorrectly() throws IOException {
//         // Arrange
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         // Act
//         compressor.compress(sourceFile.toString(), gzFile.toString(), null);
//         // Assert – the .gz file must exist and contain the original bytes when decompressed.
//         assertTrue(Files.exists(gzFile), "GZ file should have been created");
//         try (InputStream fis = Files.newInputStream(gzFile);
//             GZIPInputStream gis = new GZIPInputStream(fis);
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[Compressor.BUFFER_SIZE];
//             int read;
//             while ((read = gis.read(buffer)) != -1) {
//                 baos.write(buffer, 0, read);
//             }
//             assertArrayEquals(TEST_CONTENT, baos.toByteArray(), "Decompressed GZ content must match the original source content");
//         }
//     }

//     @Test
//     void compress_ZipMode_CompressesFileCorrectly() throws IOException {
//         // Arrange
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         // Act
//         compressor.compress(sourceFile.toString(), zipFile.toString(), ZIP_ENTRY_NAME);
//         // Assert – the .zip file must exist and contain an entry with the expected name and data.
//         assertTrue(Files.exists(zipFile), "ZIP file should have been created");
//         try (ZipFile zf = new ZipFile(zipFile.toFile())) {
//             ZipEntry entry = zf.getEntry(ZIP_ENTRY_NAME);
//             assertNotNull(entry, "ZIP should contain the expected inner entry");
//             try (InputStream is = zf.getInputStream(entry);
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//                 byte[] buffer = new byte[Compressor.BUFFER_SIZE];
//                 int read;
//                 while ((read = is.read(buffer)) != -1) {
//                     baos.write(buffer, 0, read);
//                 }
//                 assertArrayEquals(TEST_CONTENT, baos.toByteArray(), "Content of the ZIP entry must match the original source content");
//             }
//         }
//     }

//     @Test
//     void compress_NoneMode_ThrowsUnsupportedOperationException() {
//         // Arrange
//         Compressor compressor = new Compressor(CompressionMode.NONE);
//         // Act & Assert
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> compressor.compress(sourceFile.toString(), gzFile.toString(), null), "compress should throw when compression mode is NONE");
//         assertEquals("compress method called in NONE compression mode", ex.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] GZ mode with null arguments")
//     @MethodSource("gzNullArgumentsProvider")
//     void compress_GzMode_NullArguments_PropagateException(String src, String dst) {
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         assertThrows(RuntimeException.class, () -> compressor.compress(src, dst, null), "compress should propagate the exception caused by null arguments");
//     }

//     @Test
//     void compress_GzMode_EmptyStrings_PropagateIllegalArgumentException() {
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         assertThrows(RuntimeException.class, () -> compressor.compress("", "", null), "compress should propagate IllegalArgumentException from gzCompress");
//     }

//     @Test
//     void compress_GzMode_NonExistentSource_PropagateFileNotFoundException() {
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         Path nonExistent = Paths.get("nonexistent/path/sample.txt");
//         assertThrows(RuntimeException.class, () -> compressor.compress(nonExistent.toString(), gzFile.toString(), null), "compress should propagate FileNotFoundException when source does not exist");
//     }

//     @Test
//     void compress_GzMode_WhitespaceInnerEntryName_Ignored() throws IOException {
//         // The innerEntryName is irrelevant for GZ mode – we just verify that compression succeeds.
//         Compressor compressor = new Compressor(CompressionMode.GZ);
//         compressor.compress(sourceFile.toString(), gzFile.toString(), "   ");
//         assertTrue(Files.exists(gzFile), "GZ file should be created even when innerEntryName is whitespace");
//         try (InputStream fis = Files.newInputStream(gzFile);
//             GZIPInputStream gis = new GZIPInputStream(fis);
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[Compressor.BUFFER_SIZE];
//             int read;
//             while ((read = gis.read(buffer)) != -1) {
//                 baos.write(buffer, 0, read);
//             }
//             assertArrayEquals(TEST_CONTENT, baos.toByteArray(), "Decompressed content must match original even with whitespace innerEntryName");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] ZIP mode with null arguments")
//     @MethodSource("zipNullArgumentsProvider")
//     void compress_ZipMode_NullArguments_PropagateException(String src, String dst, String entry) {
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         assertThrows(RuntimeException.class, () -> compressor.compress(src, dst, entry), "compress should propagate exception caused by null arguments");
//     }

//     @Test
//     void compress_ZipMode_EmptySourceAndTarget_PropagateIllegalArgumentException() {
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         assertThrows(RuntimeException.class, () -> compressor.compress("", "", "entry.txt"), "compress should propagate IllegalArgumentException from zipCompress");
//     }

//     @Test
//     void compress_ZipMode_EmptyInnerEntryName_NoException() throws IOException {
//         // Empty innerEntryName is allowed – the implementation should fall back to the source file name.
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         compressor.compress(sourceFile.toString(), zipFile.toString(), "");
//         assertTrue(Files.exists(zipFile), "ZIP file should be created with empty innerEntryName");
//         try (ZipFile zf = new ZipFile(zipFile.toFile())) {
//             // Expect exactly one entry; its name should be the source file name.
//             assertEquals(1, zf.size(), "ZIP should contain exactly one entry");
//             ZipEntry entry = zf.entries().nextElement();
//             assertEquals(sourceFile.getFileName().toString(), entry.getName(), "When innerEntryName is empty the entry name should default to source file name");
//         }
//     }

//     @Test
//     void compress_ZipMode_HierarchicalInnerEntryName_Preserved() throws IOException {
//         String hierarchicalName = "folder/subfolder/entry.txt";
//         Compressor compressor = new Compressor(CompressionMode.ZIP);
//         compressor.compress(sourceFile.toString(), zipFile.toString(), hierarchicalName);
//         assertTrue(Files.exists(zipFile), "ZIP file should be created with hierarchical innerEntryName");
//         try (ZipFile zf = new ZipFile(zipFile.toFile())) {
//             ZipEntry entry = zf.getEntry(hierarchicalName);
//             assertNotNull(entry, "ZIP should contain the hierarchical entry name");
//             try (InputStream is = zf.getInputStream(entry);
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//                 byte[] buffer = new byte[Compressor.BUFFER_SIZE];
//                 int read;
//                 while ((read = is.read(buffer)) != -1) {
//                     baos.write(buffer, 0, read);
//                 }
//                 assertArrayEquals(TEST_CONTENT, baos.toByteArray(), "Content of hierarchical ZIP entry must match original source content");
//             }
//         }
//     }

//     @ParameterizedTest(name = "[{index}] NONE mode with arguments {0}, {1}, {2}")
//     @MethodSource("noneModeArgumentsProvider")
//     void compress_NoneMode_AlwaysThrowsUnsupportedOperationException(String src, String dst, String entry) {
//         Compressor compressor = new Compressor(CompressionMode.NONE);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> compressor.compress(src, dst, entry), "compress must always throw UnsupportedOperationException in NONE mode");
//         assertEquals("compress method called in NONE compression mode", ex.getMessage());
//     }
}