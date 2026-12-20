package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Compressor}.
 *
 * <p>The tests avoid any external Logback dependencies – they use only the
 * classes, constructors and methods that appear in the source supplied in the
 * prompt.  A small concrete subclass of {@link Compressor} is used to capture
 * status/info/warn/error messages that the original class adds via the
 * {@code ContextAwareBase} API.</p>
 */
public class CompressorTest {

    /** Temporary directory used for all file‑system tests. */
    private File tempDir;

    /** List that stores the messages added through the {@code ContextAwareBase} API. */
    private List<String> infos = new ArrayList<>();
    private List<String> warns = new ArrayList<>();
    private List<String> errors = new ArrayList<>();
    private List<Status> statuses = new ArrayList<>();

    /** Simple concrete subclass that records all status/info/warn/error calls. */
    private class RecordingCompressor extends Compressor {
        RecordingCompressor(CompressionMode mode) {
            super(mode);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " : " + ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex);
        }

        @Override
        public void addStatus(Status status) {
            statuses.add(status);
        }
    }

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressorTest").toFile();
        tempDir.deleteOnExit();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Helper to delete a directory tree. */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** Helper that creates a file with the given content. */
    private File createFile(String name, String content) throws IOException {
        File f = new File(tempDir, name);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) {
            w.write(content);
        }
        return f;
    }

    /* -------------------------------------------------------------
     *  Tests for computeFileNameStrWithoutCompSuffix()
     * ------------------------------------------------------------- */
    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo.gz", CompressionMode.GZ));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo.zip", CompressionMode.ZIP));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo", CompressionMode.GZ));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo", CompressionMode.ZIP));
        assertEquals("foo", Compressor.computeFileNameStrWithoutCompSuffix("foo", CompressionMode.NONE));
    }

    /* -------------------------------------------------------------
     *  Tests for computeZipEntry()
     * ------------------------------------------------------------- */
    @Test
    public void testComputeZipEntryFromString() {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);
        ZipEntry entry = comp.computeZipEntry("mylog.zip");
        assertEquals("mylog", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromFile() {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);
        File dummy = new File("dummy.zip");
        ZipEntry entry = comp.computeZipEntry(dummy);
        assertEquals("dummy", entry.getName());
    }

    /* -------------------------------------------------------------
     *  ZIP compression – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressSuccess() throws Exception {
        // arrange
        File source = createFile("plain.txt", "Hello world");
        File target = new File(tempDir, "archive.zip");
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);

        // act
        comp.compress(source.getAbsolutePath(),
                      target.getAbsolutePath(),
                      "inner.txt");

        // assert – compressed file exists and contains the expected entry
        assertTrue("ZIP file should be created", target.exists());

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(target))) {
            ZipEntry entry = zis.getNextEntry();
            assertNotNull("ZIP must contain one entry", entry);
            assertEquals("inner.txt", entry.getName());

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = zis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            assertEquals("Hello world", baos.toString("UTF-8"));
        }

        // original file must have been deleted
        assertFalse("Original file should be deleted", source.exists());

        // some informational messages should have been recorded
        assertTrue(infos.stream().anyMatch(m -> m.contains("ZIP compressing")));
    }

    /* -------------------------------------------------------------
     *  ZIP compression – source does not exist
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressSourceMissing() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);
        File missing = new File(tempDir, "doesNotExist.txt");
        File target = new File(tempDir, "out.zip");

        comp.compress(missing.getAbsolutePath(),
                      target.getAbsolutePath(),
                      "inner.txt");

        // should have produced a warning status and not created a zip file
        assertTrue(warns.isEmpty()); // direct warns not used – a WarnStatus is added
        assertTrue(statuses.stream().anyMatch(s -> s instanceof WarnStatus &&
                s.getMessage().contains("does not exist")));
        assertFalse(target.exists());
    }

    /* -------------------------------------------------------------
     *  ZIP compression – null innerEntryName
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressNullInnerEntryName() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);
        File source = createFile("plain.txt", "content");
        File target = new File(tempDir, "out.zip");

        comp.compress(source.getAbsolutePath(),
                      target.getAbsolutePath(),
                      null);

        assertTrue(statuses.stream().anyMatch(s -> s instanceof WarnStatus &&
                s.getMessage().contains("innerEntryName parameter cannot be null")));
        // No zip should be produced
        assertFalse(target.exists());
        // source file should still exist because compression never started
        assertTrue(source.exists());
    }

    /* -------------------------------------------------------------
     *  ZIP compression – target already exists
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressTargetAlreadyExists() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.ZIP);
        File source = createFile("plain.txt", "content");
        // pre‑create the target file
        File target = createFile("out.zip", "dummy");

        comp.compress(source.getAbsolutePath(),
                      target.getAbsolutePath(),
                      "inner.txt");

        assertTrue(statuses.stream().anyMatch(s -> s instanceof WarnStatus &&
                s.getMessage().contains("exist already")));
        // original file must NOT be deleted because compression was aborted
        assertTrue(source.exists());
    }

    /* -------------------------------------------------------------
     *  GZ compression – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testGzCompressSuccess() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.GZ);
        File source = createFile("plain.txt", "gzip test");
        File target = new File(tempDir, "plain.txt.gz");

        comp.compress(source.getAbsolutePath(),
                      target.getAbsolutePath(),
                      null); // innerEntryName ignored for GZ

        // compressed file must exist
        assertTrue(target.exists());

        // original file must be deleted
        assertFalse(source.exists());

        // decompress to verify content
        try (InputStream gis = new java.util.zip.GZIPInputStream(new FileInputStream(target))) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = gis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            assertEquals("gzip test", baos.toString("UTF-8"));
        }

        // info messages recorded
        assertTrue(infos.stream().anyMatch(m -> m.contains("GZ compressing")));
    }

    /* -------------------------------------------------------------
     *  GZ compression – source missing
     * ------------------------------------------------------------- */
    @Test
    public void testGzCompressSourceMissing() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.GZ);
        File missing = new File(tempDir, "no.txt");
        File target = new File(tempDir, "no.txt.gz");

        comp.compress(missing.getAbsolutePath(),
                      target.getAbsolutePath(),
                      null);

        assertTrue(statuses.stream().anyMatch(s -> s instanceof WarnStatus &&
                s.getMessage().contains("does not exist")));
        assertFalse(target.exists());
    }

    /* -------------------------------------------------------------
     *  GZ compression – target already exists
     * ------------------------------------------------------------- */
    @Test
    public void testGzCompressTargetAlreadyExists() throws Exception {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.GZ);
        File source = createFile("plain.txt", "content");
        // create a dummy target
        File target = createFile("plain.txt.gz", "dummy");

        comp.compress(source.getAbsolutePath(),
                      target.getAbsolutePath(),
                      null);

        // a warning should be issued (via addWarn)
        assertTrue(warns.stream().anyMatch(m -> m.contains("exist already")));
        // source file must still exist
        assertTrue(source.exists());
        // target unchanged
        assertEquals("dummy", new String(Files.readAllBytes(target.toPath()), "UTF-8"));
    }

    /* -------------------------------------------------------------
     *  NONE compression – should throw
     * ------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testCompressNoneModeThrows() {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.NONE);
        comp.compress("a", "b", "c");
    }

    /* -------------------------------------------------------------
     *  createMissingTargetDirsIfNecessary – creates parent dirs
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParents() {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.GZ);
        File deepFile = new File(tempDir, "a/b/c/d.txt");
        // ensure parent does NOT exist
        assertFalse(deepFile.getParentFile().exists());

        comp.createMissingTargetDirsIfNecessary(deepFile);

        // parent directories should now exist
        assertTrue(deepFile.getParentFile().exists());
        // no error messages should have been recorded
        assertTrue(errors.isEmpty());
    }

    /* -------------------------------------------------------------
     *  toString() – sanity check
     * ------------------------------------------------------------- */
    @Test
    public void testToStringReturnsClassName() {
        RecordingCompressor comp = new RecordingCompressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), comp.toString());
    }
}
