package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.util.Enumeration;
import java.util.zip.GZIPInputStream;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Comprehensive unit tests for {@link Compressor}.
 *
 * The tests cover:
 * <ul>
 *   <li>static helper {@code computeFileNameStrWithoutCompSuffix}</li>
 *   <li>instance helper {@code computeZipEntry}</li>
 *   <li>ZIP compression (happy path and error conditions)</li>
 *   <li>GZ compression (happy path and error conditions)</li>
 *   <li>directory‑creation helper (indirectly through compression)</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests create real temporary
 * files and inspect the resulting archives.
 */
public class CompressorTest {

    private static final String SAMPLE_CONTENT = "This is a test payload for compression.";

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = new File(System.getProperty("java.io.tmpdir"), "compressorTest-" + System.nanoTime());
        assertTrue("Unable to create temporary directory", tempDir.mkdirs());
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Utility: delete a directory tree. */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** Utility: create a file with given content. */
    private File createTempFile(String name, String content) throws IOException {
        File f = new File(tempDir, name);
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(content);
        }
        return f;
    }

    /** Utility: read all bytes from a gzip file. */
    private byte[] readGzip(File gzFile) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(gzFile));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = gis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    /** ------------------------------------------------------------
     *  Static helper tests
     *  ------------------------------------------------------------ */
    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GZ() {
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file", CompressionMode.GZ));
        assertEquals("file.txt", Compressor.computeFileNameStrWithoutCompSuffix("file.txt.gz", CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZIP() {
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));
        assertEquals("my.archive.zip", Compressor.computeFileNameStrWithoutCompSuffix("my.archive.zip", CompressionMode.ZIP));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_NONE() {
        assertEquals("plain.txt", Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE));
    }

    /** ------------------------------------------------------------
     *  computeZipEntry tests
     *  ------------------------------------------------------------ */
    @Test
    public void testComputeZipEntryFromString_GZMode() {
        Compressor c = new Compressor(CompressionMode.GZ);
        ZipEntry entry = c.computeZipEntry("mylog.gz");
        assertEquals("mylog", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromString_ZIPMode() {
        Compressor c = new Compressor(CompressionMode.ZIP);
        ZipEntry entry = c.computeZipEntry("mylog.zip");
        assertEquals("mylog", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromFile() {
        Compressor c = new Compressor(CompressionMode.ZIP);
        File fakeZippedFile = new File("sample.zip");
        ZipEntry entry = c.computeZipEntry(fakeZippedFile);
        assertEquals("sample", entry.getName());
    }

    /** ------------------------------------------------------------
     *  ZIP compression – happy path
     *  ------------------------------------------------------------ */
    @Test
    public void testZipCompressCreatesValidZipAndDeletesSource() throws Exception {
        // arrange
        File source = createTempFile("source.txt", SAMPLE_CONTENT);
        String targetPath = new File(tempDir, "compressed").getAbsolutePath(); // deliberately without .zip
        Compressor compressor = new Compressor(CompressionMode.ZIP);

        // act
        compressor.compress(source.getAbsolutePath(), targetPath, "inner.txt");

        // assert
        File targetZip = new File(targetPath + ".zip");
        assertTrue("Target zip file should exist", targetZip.exists());
        assertFalse("Source file should be deleted after compression", source.exists());

        // Verify zip content and entry name
        try (ZipFile zipFile = new ZipFile(targetZip)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            assertTrue("Zip should contain exactly one entry", entries.hasMoreElements());
            ZipEntry entry = entries.nextElement();
            assertEquals("inner.txt", entry.getName()); // innerEntryName is used as entry name
            // read entry content and compare
            byte[] zipContent = zipFile.getInputStream(entry).readAllBytes();
            assertEquals(SAMPLE_CONTENT, new String(zipContent));
            assertFalse("No more entries expected", entries.hasMoreElements());
        }
    }

    /** ------------------------------------------------------------
     *  ZIP compression – source file does not exist
     *  ------------------------------------------------------------ */
    @Test
    public void testZipCompressSourceMissingDoesNothing() throws Exception {
        // arrange
        String nonExistingPath = new File(tempDir, "doesNotExist.txt").getAbsolutePath();
        String targetPath = new File(tempDir, "target.zip").getAbsolutePath();
        Compressor compressor = new Compressor(CompressionMode.ZIP);

        // act
        compressor.compress(nonExistingPath, targetPath, "inner.txt");

        // assert
        File target = new File(targetPath);
        assertFalse("Target file must not be created when source is missing", target.exists());
    }

    /** ------------------------------------------------------------
     *  ZIP compression – null innerEntryName
     *  ------------------------------------------------------------ */
    @Test
    public void testZipCompressNullInnerEntryNameStopsProcessing() throws Exception {
        // arrange
        File source = createTempFile("source2.txt", SAMPLE_CONTENT);
        String targetPath = new File(tempDir, "target2").getAbsolutePath(); // no .zip
        Compressor compressor = new Compressor(CompressionMode.ZIP);

        // act
        compressor.compress(source.getAbsolutePath(), targetPath, null);

        // assert
        File target = new File(targetPath + ".zip");
        assertFalse("Target zip should not be created when innerEntryName is null", target.exists());
        assertTrue("Source file must remain because compression was aborted", source.exists());
    }

    /** ------------------------------------------------------------
     *  ZIP compression – target already exists
     *  ------------------------------------------------------------ */
    @Test
    public void testZipCompressTargetAlreadyExistsDoesNotOverwrite() throws Exception {
        // arrange
        File source = createTempFile("source3.txt", SAMPLE_CONTENT);
        File existingTarget = new File(tempDir, "already.zip");
        // create an empty zip file to simulate existing target
        try (FileWriter fw = new FileWriter(existingTarget)) {
            fw.write("");
        }
        Compressor compressor = new Compressor(CompressionMode.ZIP);

        // act
        compressor.compress(source.getAbsolutePath(), existingTarget.getAbsolutePath(), "inner.txt");

        // assert
        assertTrue("Existing target file must still exist", existingTarget.exists());
        assertTrue("Source file must remain because compression was skipped", source.exists());
    }

    /** ------------------------------------------------------------
     *  GZ compression – happy path
     *  ------------------------------------------------------------ */
    @Test
    public void testGzCompressCreatesValidGzAndDeletesSource() throws Exception {
        // arrange
        File source = createTempFile("plain.txt", SAMPLE_CONTENT);
        String targetPath = new File(tempDir, "plainCompressed").getAbsolutePath(); // without .gz
        Compressor compressor = new Compressor(CompressionMode.GZ);

        // act
        compressor.compress(source.getAbsolutePath(), targetPath, "ignored"); // innerEntryName ignored for GZ

        // assert
        File targetGz = new File(targetPath + ".gz");
        assertTrue("Target gz file should exist", targetGz.exists());
        assertFalse("Source file should be deleted after GZ compression", source.exists());

        // Verify gz content matches original
        byte[] decompressed = readGzip(targetGz);
        assertEquals(SAMPLE_CONTENT, new String(decompressed));
    }

    /** ------------------------------------------------------------
     *  GZ compression – source missing
     *  ------------------------------------------------------------ */
    @Test
    public void testGzCompressSourceMissingDoesNothing() throws Exception {
        // arrange
        String missingSource = new File(tempDir, "missing.txt").getAbsolutePath();
        String targetPath = new File(tempDir, "out.gz").getAbsolutePath();
        Compressor compressor = new Compressor(CompressionMode.GZ);

        // act
        compressor.compress(missingSource, targetPath, null);

        // assert
        File target = new File(targetPath);
        assertFalse("No target should be created when source is missing", target.exists());
    }

    /** ------------------------------------------------------------
     *  GZ compression – target already exists
     *  ------------------------------------------------------------ */
    @Test
    public void testGzCompressTargetAlreadyExistsDoesNotOverwrite() throws Exception {
        // arrange
        File source = createTempFile("source4.txt", SAMPLE_CONTENT);
        File existingTarget = new File(tempDir, "already.gz");
        // create an empty file to act as existing target
        existingTarget.createNewFile();
        Compressor compressor = new Compressor(CompressionMode.GZ);

        // act
        compressor.compress(source.getAbsolutePath(), existingTarget.getAbsolutePath(), null);

        // assert
        assertTrue("Existing target file must still exist", existingTarget.exists());
        assertTrue("Source file must remain because compression was skipped", source.exists());
    }

    /** ------------------------------------------------------------
     *  createMissingTargetDirsIfNecessary – indirect test
     *  ------------------------------------------------------------ */
    @Test
    public void testCreateMissingTargetDirectories() throws Exception {
        // arrange a nested target path that does not exist
        File nestedDir = new File(tempDir, "a/b/c");
        File targetFile = new File(nestedDir, "myfile.gz");
        // ensure parent directories are absent
        assertFalse("Parent directories should not exist before test", nestedDir.exists());

        Compressor compressor = new Compressor(CompressionMode.GZ);
        // act
        compressor.createMissingTargetDirsIfNecessary(targetFile);

        // assert
        assertTrue("Parent directories must be created", nestedDir.isDirectory());
    }

}
