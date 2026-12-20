package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionRunnable;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.*;

import static org.junit.Assert.*;

public class CompressorTest {

    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressor-test-");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete temp directory
        deleteRecursively(tempDir.toFile());
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /*** Helper to write some content into a file ***/
    private File createFileWithContent(String fileName, String content) throws IOException {
        File f = new File(tempDir.toFile(), fileName);
        try (Writer w = new FileWriter(f)) {
            w.write(content);
        }
        return f;
    }

    /*** Helper to read all bytes from a file ***/
    private byte[] readAllBytes(File f) throws IOException {
        try (InputStream is = new FileInputStream(f)) {
            return is.readAllBytes();
        }
    }

    @Test
    public void testCompressWithNoneModeThrows() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        try {
            compressor.compress("src", "dest", null);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals("compress method called in NONE compression mode", e.getMessage());
        }
    }

    @Test
    public void testGzCompressCreatesGzFileAndDeletesSource() throws Exception {
        String originalContent = "Hello GZ compression!";
        File source = createFileWithContent("sample.txt", originalContent);
        File target = new File(tempDir.toFile(), "sample.txt.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), null);

        // source file should be deleted
        assertFalse("Source file should be deleted after compression", source.exists());

        // target file should exist
        assertTrue("Target .gz file should exist", target.exists());

        // Decompress and verify content
        try (InputStream fis = new FileInputStream(target);
             GZIPInputStream gzis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int n;
            while ((n = gzis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            String decompressed = baos.toString("UTF-8");
            assertEquals(originalContent, decompressed);
        }
    }

    @Test
    public void testZipCompressCreatesZipFileAndDeletesSource() throws Exception {
        String originalContent = "Hello ZIP compression!";
        File source = createFileWithContent("sample2.txt", originalContent);
        File target = new File(tempDir.toFile(), "archive.zip");

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), "inner.txt");

        // source file should be deleted
        assertFalse("Source file should be deleted after ZIP compression", source.exists());

        // target file should exist
        assertTrue("Target .zip file should exist", target.exists());

        // Verify zip entry name and content
        try (ZipFile zipFile = new ZipFile(target)) {
            ZipEntry entry = zipFile.getEntry("sample2"); // computeZipEntry strips .zip suffix, not .txt
            // According to computeFileNameStrWithoutCompSuffix, the inner entry name is derived from
            // the supplied innerEntryName, but zipCompress uses computeZipEntry(innerEntryName)
            // which creates a ZipEntry with name derived from innerEntryName (without .zip suffix).
            // In our call we passed "inner.txt", so the entry name will be "inner".
            entry = zipFile.getEntry("inner");
            assertNotNull("Expected inner entry inside zip", entry);
            try (InputStream is = zipFile.getInputStream(entry);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buf = new byte[1024];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                String zippedContent = baos.toString("UTF-8");
                assertEquals(originalContent, zippedContent);
            }
        }
    }

    @Test
    public void testZipCompressWhenSourceMissingAddsWarnAndReturns() throws Exception {
        File missingSource = new File(tempDir.toFile(), "doesNotExist.txt");
        File target = new File(tempDir.toFile(), "out.zip");

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        // No exception should be thrown; method should simply return
        compressor.compress(missingSource.getAbsolutePath(), target.getAbsolutePath(), "inner.txt");

        // Target should not be created
        assertFalse("Target zip should not be created when source is missing", target.exists());
    }

    @Test
    public void testZipCompressWhenInnerEntryNameIsNullAddsWarnAndReturns() throws Exception {
        File source = createFileWithContent("file.txt", "content");
        File target = new File(tempDir.toFile(), "out.zip");

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), null);

        // Nothing should be created and source should stay (method returns before deletion)
        assertTrue("Source file should still exist when innerEntryName is null", source.exists());
        assertFalse("Target zip should not be created when innerEntryName is null", target.exists());
    }

    @Test
    public void testZipCompressWhenTargetAlreadyExistsAddsWarnAndReturns() throws Exception {
        File source = createFileWithContent("source.txt", "data");
        File target = createFileWithContent("already.zip", "dummy"); // pre-create target

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), "inner.txt");

        // Source should remain because compression was aborted
        assertTrue("Source file should still exist when target already exists", source.exists());

        // Target should still be the original dummy file (size > 0)
        assertTrue("Target file should still exist", target.exists());
        assertEquals("Dummy", new String(readAllBytes(target)));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ suffix removal
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        // No suffix
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file", CompressionMode.GZ));

        // ZIP suffix removal
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        // No suffix
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));

        // NONE mode leaves unchanged
        assertEquals("anyname.gz", Compressor.computeFileNameStrWithoutCompSuffix("anyname.gz", CompressionMode.NONE));
        assertEquals("anyname.zip", Compressor.computeFileNameStrWithoutCompSuffix("anyname.zip", CompressionMode.NONE));
    }

    @Test
    public void testComputeZipEntryFromString() {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        ZipEntry entry = compressor.computeZipEntry("myfile.zip");
        // Should strip .zip suffix
        assertEquals("myfile", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromFile() {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        File fakeFile = new File("example.zip");
        ZipEntry entry = compressor.computeZipEntry(fakeFile);
        assertEquals("example", entry.getName());
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessarySuccess() {
        // Use a path inside the temporary directory that does not yet exist
        File nestedFile = new File(tempDir.toFile(), "a/b/c/d.txt");
        Compressor compressor = new Compressor(CompressionMode.NONE);
        // No exception should be thrown; directories are created
        compressor.createMissingTargetDirsIfNecessary(nestedFile);
        assertTrue("Parent directories should have been created", nestedFile.getParentFile().exists());
    }

    @Test
    public void testToStringReturnsClassName() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        assertEquals(Compressor.class.getName(), compressor.toString());
    }

    // Note: asyncCompress is not tested here because it requires a concrete Context
    // implementation with an ExecutorService, which is outside the scope of the given API.
}
