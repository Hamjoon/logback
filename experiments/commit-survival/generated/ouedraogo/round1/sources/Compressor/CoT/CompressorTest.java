package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class CompressorTest {

    private static final String SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog";

    private File sourceFile;
    private File targetFile;
    private Compressor gzCompressor;
    private Compressor zipCompressor;
    private Compressor noneCompressor;

    @Before
    public void setUp() throws IOException {
        // create a temporary source file with some content
        sourceFile = File.createTempFile("compressor-test-src", ".txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(sourceFile), "UTF-8")) {
            w.write(SAMPLE_CONTENT);
        }

        // temporary target file (will be renamed / have suffix added by Compressor)
        targetFile = File.createTempFile("compressor-test-tgt", ".tmp");
        // delete it now – the compressor is expected to create a fresh file
        targetFile.delete();

        gzCompressor = new Compressor(CompressionMode.GZ);
        zipCompressor = new Compressor(CompressionMode.ZIP);
        noneCompressor = new Compressor(CompressionMode.NONE);
    }

    @After
    public void tearDown() {
        // clean up any files that may have been left behind
        if (sourceFile != null && sourceFile.exists()) {
            sourceFile.delete();
        }
        if (targetFile != null && targetFile.exists()) {
            targetFile.delete();
        }
        // also clean up possible .gz / .zip files that were created
        File gz = new File(sourceFile.getAbsolutePath() + ".gz");
        if (gz.exists()) gz.delete();

        File zip = new File(sourceFile.getAbsolutePath() + ".zip");
        if (zip.exists()) zip.delete();

        File zipWithTmp = new File(targetFile.getAbsolutePath() + ".zip");
        if (zipWithTmp.exists()) zipWithTmp.delete();
    }

    /*** -------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     *  -------------------------------------------------------------
     */

    @Test
    public void testGzCompressCreatesGzFileAndDeletesSource() throws IOException {
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPath = srcPath + ".gz";

        gzCompressor.compress(srcPath, tgtPath, null);

        File gzFile = new File(tgtPath);
        assertTrue("GZ file should have been created", gzFile.exists());
        assertFalse("Source file should have been deleted after compression", new File(srcPath).exists());

        // simple sanity check: the gz file should not be empty
        assertTrue("GZ file should contain data", gzFile.length() > 0);
    }

    @Test
    public void testGzCompressWhenSourceMissingDoesNotCreateTarget() {
        String missingSrc = sourceFile.getAbsolutePath() + ".doesnotexist";
        String tgtPath = missingSrc + ".gz";

        gzCompressor.compress(missingSrc, tgtPath, null);

        File gzFile = new File(tgtPath);
        assertFalse("Target GZ file must not be created when source is missing", gzFile.exists());
    }

    @Test
    public void testGzCompressWhenTargetAlreadyExistsDoesNotOverwrite() throws IOException {
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPath = srcPath + ".gz";

        // create a dummy target file before compression
        File preExisting = new File(tgtPath);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(preExisting), "UTF-8")) {
            w.write("dummy");
        }
        long originalSize = preExisting.length();

        gzCompressor.compress(srcPath, tgtPath, null);

        // target must still be the original dummy file (size unchanged)
        assertTrue("Pre‑existing target file must still exist", preExisting.exists());
        assertEquals("Target file must not have been overwritten", originalSize, preExisting.length());
        // source file must remain untouched because compression was aborted
        assertTrue("Source file must still exist when compression is aborted", new File(srcPath).exists());
    }

    @Test
    public void testZipCompressCreatesZipFileAndDeletesSource() throws IOException {
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPath = srcPath + ".zip";
        String innerEntry = "inner.txt";

        zipCompressor.compress(srcPath, tgtPath, innerEntry);

        File zipFile = new File(tgtPath);
        assertTrue("ZIP file should have been created", zipFile.exists());
        assertFalse("Source file should have been deleted after ZIP compression", new File(srcPath).exists());

        // Verify that the ZIP contains exactly one entry with the expected inner name
        try (ZipFile zf = new ZipFile(zipFile)) {
            ZipEntry entry = zf.getEntry(innerEntry);
            assertNotNull("ZIP must contain the inner entry name supplied", entry);
            // read the entry content and compare to original content
            try (InputStream is = zf.getInputStream(entry);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[1024];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                String entryContent = baos.toString("UTF-8");
                assertEquals("Content inside ZIP entry must match original file", SAMPLE_CONTENT, entryContent);
            }
        }
    }

    @Test
    public void testZipCompressWhenSourceMissingDoesNotCreateTarget() {
        String missingSrc = sourceFile.getAbsolutePath() + ".doesnotexist";
        String tgtPath = missingSrc + ".zip";

        zipCompressor.compress(missingSrc, tgtPath, "inner.txt");

        File zipFile = new File(tgtPath);
        assertFalse("ZIP file must not be created when source does not exist", zipFile.exists());
    }

    @Test
    public void testZipCompressWhenInnerEntryNameIsNullDoesNotCreateTarget() {
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPath = srcPath + ".zip";

        zipCompressor.compress(srcPath, tgtPath, null);

        File zipFile = new File(tgtPath);
        assertFalse("ZIP file must not be created when innerEntryName is null", zipFile.exists());
        // source file should still exist because compression was aborted early
        assertTrue("Source file must still exist when innerEntryName is null", new File(srcPath).exists());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testCompressWithNoneModeThrowsException() {
        noneCompressor.compress(sourceFile.getAbsolutePath(),
                sourceFile.getAbsolutePath() + ".out", null);
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ suffix handling
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        assertEquals("file.gz", Compressor.computeFileNameStrWithoutCompSuffix("file.gzx", CompressionMode.GZ));

        // ZIP suffix handling
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        assertEquals("archive.zip", Compressor.computeFileNameStrWithoutCompSuffix("archive.zipp", CompressionMode.ZIP));

        // NONE mode – should return the original string unchanged
        assertEquals("plain.txt", Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE));
    }

    @Test
    public void testToStringReturnsClassName() {
        assertEquals(Compressor.class.getName(), gzCompressor.toString());
    }

    /*** -------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     *  -------------------------------------------------------------
     */

    @Test
    public void testAsyncCompressThrowsWhenContextIsNull() {
        // No context is set on the compressor – the call should fail with NPE
        try {
            gzCompressor.asyncCompress(sourceFile.getAbsolutePath(),
                    sourceFile.getAbsolutePath() + ".gz", null);
            fail("Expected NullPointerException because context is not set");
        } catch (NullPointerException expected) {
            // expected path
        } catch (RolloverFailure rf) {
            fail("Unexpected RolloverFailure: " + rf.getMessage());
        }
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessaryHandlesFailureGracefully() throws IOException {
        // Create a file that will act as a "directory" to provoke failure
        File bogusDir = new File(sourceFile.getParentFile(), "bogusDir");
        // create a regular file where a directory is expected
        try (Writer w = new OutputStreamWriter(new FileOutputStream(bogusDir), "UTF-8")) {
            w.write("I am not a directory");
        }
        // Attempt to create a child under this "directory"
        File child = new File(bogusDir, "child.txt");
        // The method should not throw; it will log an error internally
        gzCompressor.createMissingTargetDirsIfNecessary(child);
        // Cleanup
        bogusDir.delete();
    }

    @Test
    public void testComputeZipEntryUsesCorrectNameWithoutSuffix() {
        // The entry name should be derived from the target zip file name without the .zip suffix
        ZipEntry entry = gzCompressor.computeZipEntry("myArchive.zip");
        assertEquals("myArchive", entry.getName());

        // When the filename does not end with .zip the full name is used
        ZipEntry entry2 = gzCompressor.computeZipEntry("noSuffix");
        assertEquals("noSuffix", entry2.getName());
    }

    @Test
    public void testCompressWithGzModeWhenTargetExtensionMissingIsHandled() throws IOException {
        // Supply a target name without .gz – compressor should add it automatically
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPathWithoutExt = srcPath + ".gzless";

        gzCompressor.compress(srcPath, tgtPathWithoutExt, null);

        File expectedGz = new File(tgtPathWithoutExt + ".gz");
        assertTrue("Compressor should have added .gz extension automatically", expectedGz.exists());
        assertFalse("Original source must be deleted", new File(srcPath).exists());
    }

    @Test
    public void testCompressWithZipModeAddsZipExtensionIfMissing() throws IOException {
        String srcPath = sourceFile.getAbsolutePath();
        String tgtPathWithoutExt = srcPath + ".zipless";

        zipCompressor.compress(srcPath, tgtPathWithoutExt, "inner.txt");

        File expectedZip = new File(tgtPathWithoutExt + ".zip");
        assertTrue("Compressor should have added .zip extension automatically", expectedZip.exists());
        assertFalse("Source file must be deleted after successful ZIP compression", new File(srcPath).exists());
    }

    /*** -------------------------------------------------------------
     *  Helper methods (none – all logic resides in test methods)
     *  -------------------------------------------------------------
     */

}
