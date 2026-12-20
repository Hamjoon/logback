package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class CompressorTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressor-test-").toFile();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    private File createFileWithContent(String name, String content) throws IOException {
        File f = new File(tempDir, name);
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(content);
        }
        return f;
    }

    private byte[] readFile(File f) throws IOException {
        return Files.readAllBytes(f.toPath());
    }

    private String readAllFromGzip(File gzFile) throws IOException {
        try (InputStream fis = new FileInputStream(gzFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             java.util.zip.GZIPInputStream gzis = new java.util.zip.GZIPInputStream(bis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = gzis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString("UTF-8");
        }
    }

    private String readFirstEntryFromZip(File zipFile) throws IOException {
        try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(new FileInputStream(zipFile))) {
            java.util.zip.ZipEntry entry = zis.getNextEntry();
            assertNotNull("ZIP should contain an entry", entry);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = zis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString("UTF-8");
        }
    }

    // -----------------------------------------------------------------
    // Tests for computeFileNameStrWithoutCompSuffix
    // -----------------------------------------------------------------
    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GZ() {
        assertEquals("myfile", Compressor.computeFileNameStrWithoutCompSuffix("myfile.gz", CompressionMode.GZ));
        assertEquals("myfile", Compressor.computeFileNameStrWithoutCompSuffix("myfile", CompressionMode.GZ));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZIP() {
        assertEquals("myfile", Compressor.computeFileNameStrWithoutCompSuffix("myfile.zip", CompressionMode.ZIP));
        assertEquals("myfile", Compressor.computeFileNameStrWithoutCompSuffix("myfile", CompressionMode.ZIP));
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_NONE() {
        assertEquals("myfile.gz", Compressor.computeFileNameStrWithoutCompSuffix("myfile.gz", CompressionMode.NONE));
        assertEquals("myfile.zip", Compressor.computeFileNameStrWithoutCompSuffix("myfile.zip", CompressionMode.NONE));
        assertEquals("myfile", Compressor.computeFileNameStrWithoutCompSuffix("myfile", CompressionMode.NONE));
    }

    // -----------------------------------------------------------------
    // Tests for computeZipEntry
    // -----------------------------------------------------------------
    @Test
    public void testComputeZipEntryStrippingSuffix() {
        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);

        ZipEntry gzEntry = gzCompressor.computeZipEntry("archive.gz");
        assertEquals("archive", gzEntry.getName());

        ZipEntry zipEntry = zipCompressor.computeZipEntry("archive.zip");
        assertEquals("archive", zipEntry.getName());

        ZipEntry noneEntry = new Compressor(CompressionMode.NONE).computeZipEntry("plain.txt");
        assertEquals("plain.txt", noneEntry.getName());
    }

    // -----------------------------------------------------------------
    // GZ compression tests
    // -----------------------------------------------------------------
    @Test
    public void testGzCompressSuccess() throws Exception {
        File source = createFileWithContent("test.txt", "Hello GZ!");
        File target = new File(tempDir, "test.txt.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), null);

        // source file should be deleted
        assertFalse("Source file should be deleted after compression", source.exists());

        // target file should exist and be a valid GZ file
        assertTrue("GZ file should exist", target.exists());

        String decompressed = readAllFromGzip(target);
        assertEquals("Hello GZ!", decompressed);
    }

    @Test
    public void testGzCompressWhenSourceMissing() {
        File missing = new File(tempDir, "does-not-exist.txt");
        File target = new File(tempDir, "out.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.compress(missing.getAbsolutePath(), target.getAbsolutePath(), null);

        // No target should be created
        assertFalse("Target should not be created when source is missing", target.exists());
    }

    @Test
    public void testGzCompressWhenTargetAlreadyExists() throws Exception {
        File source = createFileWithContent("src.txt", "data");
        File target = createFileWithContent("dest.gz", "already there");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), null);

        // source file should not be deleted because compression was aborted
        assertTrue("Source file should still exist when target already exists", source.exists());

        // target should remain unchanged
        assertTrue("Target file should still exist", target.exists());
        String content = new String(readFile(target), "UTF-8");
        assertEquals("already there", content);
    }

    // -----------------------------------------------------------------
    // ZIP compression tests
    // -----------------------------------------------------------------
    @Test
    public void testZipCompressSuccess() throws Exception {
        File source = createFileWithContent("log.txt", "ZIP CONTENT");
        File target = new File(tempDir, "logArchive.zip");
        String innerName = "innerLog.txt";

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), innerName);

        // source file should be deleted
        assertFalse("Source file should be deleted after ZIP compression", source.exists());

        // target ZIP should exist
        assertTrue("ZIP file should exist", target.exists());

        // verify inner entry name and content
        String entryContent = readFirstEntryFromZip(target);
        assertEquals("ZIP CONTENT", entryContent);
    }

    @Test
    public void testZipCompressMissingSource() {
        File missing = new File(tempDir, "missing.txt");
        File target = new File(tempDir, "out.zip");
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(missing.getAbsolutePath(), target.getAbsolutePath(), "inner.txt");

        assertFalse("Target should not be created when source is missing", target.exists());
    }

    @Test
    public void testZipCompressNullInnerEntryName() throws Exception {
        File source = createFileWithContent("src.txt", "data");
        File target = new File(tempDir, "out.zip");

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), null);

        // Neither source nor target should be altered
        assertTrue("Source should remain because innerEntryName is null", source.exists());
        assertFalse("Target should not be created when innerEntryName is null", target.exists());
    }

    @Test
    public void testZipCompressWhenTargetAlreadyExists() throws Exception {
        File source = createFileWithContent("src.txt", "data");
        File target = createFileWithContent("out.zip", "already there");
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.compress(source.getAbsolutePath(), target.getAbsolutePath(), "inner.txt");

        // source should remain because compression aborted
        assertTrue("Source should still exist when target already exists", source.exists());

        // target should remain unchanged
        assertTrue("Target should still exist", target.exists());
        String content = new String(readFile(target), "UTF-8");
        assertEquals("already there", content);
    }

    // -----------------------------------------------------------------
    // createMissingTargetDirsIfNecessary test
    // -----------------------------------------------------------------
    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        File deepDir = new File(tempDir, "a/b/c");
        File target = new File(deepDir, "file.txt");

        // Ensure parent directories do not exist
        assertFalse(deepDir.exists());

        Compressor compressor = new Compressor(CompressionMode.NONE);
        // This method is package‑private; we can invoke it directly because the test is in the same package
        compressor.createMissingTargetDirsIfNecessary(target);

        // Directories should now exist
        assertTrue("Parent directories should be created", deepDir.isDirectory());
    }

    // -----------------------------------------------------------------
    // asyncCompress test – expects NPE because no context is set
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testAsyncCompressWithoutContextThrowsNPE() throws Exception {
        File source = createFileWithContent("async.txt", "async data");
        File target = new File(tempDir, "async.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        // No context is injected, so asyncCompress should hit a NPE when trying to obtain the executor service
        compressor.asyncCompress(source.getAbsolutePath(), target.getAbsolutePath(), null);
    }

    // -----------------------------------------------------------------
    // toString test
    // -----------------------------------------------------------------
    @Test
    public void testToString() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        assertEquals("ch.qos.logback.core.rolling.helper.Compressor", compressor.toString());
    }

    // -----------------------------------------------------------------
    // CompressionRunnable test – runs in the current thread
    // -----------------------------------------------------------------
    @Test
    public void testCompressionRunnableInvokesCompress() throws Exception {
        File source = createFileWithContent("run.txt", "runnable");
        File target = new File(tempDir, "run.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        Compressor.CompressionRunnable runnable = compressor.new CompressionRunnable(
                source.getAbsolutePath(),
                target.getAbsolutePath(),
                null);

        runnable.run();

        // after run, source should be gone and target should contain compressed data
        assertFalse(source.exists());
        assertTrue(target.exists());
        String decompressed = readAllFromGzip(target);
        assertEquals("runnable", decompressed);
    }
}
