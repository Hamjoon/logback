package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.Collections;
import java.util.concurrent.*;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompressorTest {

    /* -----------------------------------------------------------------------
     * Helper objects & constants
     * --------------------------------------------------------------------- */
    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog";

    private File sourceFile;
    private File targetFile;
    private TestContext testContext; // simple Context implementation for async tests

    /** Simple Context implementation that only supplies an ExecutorService. */
    private static class TestContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public String getName() { return "test-context"; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void setName(String name) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void register(Listener listener) {}
        @Override public void deregister(Listener listener) {}
        // other Context methods are omitted for brevity – they are not used by Compressor
    }

    /** Write the SAMPLE_TEXT into the given file (UTF‑8). */
    private void writeSample(File f) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) {
            w.write(SAMPLE_TEXT);
        }
    }

    /** Read all bytes from a file and return as a String (UTF‑8). */
    private String readAll(File f) throws IOException {
        return new String(Files.readAllBytes(f.toPath()), "UTF-8");
    }

    @Before
    public void setUp() throws IOException {
        sourceFile = File.createTempFile("compressor-src-", ".txt");
        writeSample(sourceFile);
        // target will be created by each test – we just keep a reference
        testContext = new TestContext();
    }

    @After
    public void tearDown() {
        if (sourceFile != null && sourceFile.exists()) sourceFile.delete();
        if (targetFile != null && targetFile.exists()) targetFile.delete();
        testContext.getExecutorService().shutdownNow();
    }

    /* -----------------------------------------------------------------------
     * 1. Public method signatures (extracted for documentation)
     * --------------------------------------------------------------------- */
    // public Compressor(CompressionMode compressionMode)
    // public void compress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName)
    // public static String computeFileNameStrWithoutCompSuffix(String fileNamePatternStr,
    //                                                            CompressionMode compressionMode)
    // public Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile,
    //                                String innerEntryName) throws RolloverFailure
    // public String toString()

    /* -----------------------------------------------------------------------
     * 2. Basic functionality tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGzCompressBasic() throws Exception {
        Compressor comp = new Compressor(CompressionMode.GZ);
        targetFile = new File(sourceFile.getParentFile(),
                sourceFile.getName() + ".gz"); // expected .gz suffix added

        // ensure target does not exist before compression
        assertFalse(targetFile.exists());

        comp.compress(sourceFile.getAbsolutePath(),
                      targetFile.getAbsolutePath(),
                      null); // innerEntryName ignored for GZ

        // after compress, source should be deleted and target should exist
        assertFalse("source file must be deleted", sourceFile.exists());
        assertTrue("gz file must be created", targetFile.exists());

        // verify content by decompressing
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(targetFile))) {
            String decompressed = new String(gis.readAllBytes(), "UTF-8");
            assertEquals(SAMPLE_TEXT, decompressed);
        }
    }

    @Test
    public void testZipCompressBasic() throws Exception {
        Compressor comp = new Compressor(CompressionMode.ZIP);
        targetFile = new File(sourceFile.getParentFile(),
                sourceFile.getName() + ".zip"); // .zip suffix added automatically

        comp.compress(sourceFile.getAbsolutePath(),
                      targetFile.getAbsolutePath(),
                      "inner.txt");

        // source deleted, zip created
        assertFalse(sourceFile.exists());
        assertTrue(targetFile.exists());

        // verify zip entry name and content
        try (ZipFile zipFile = new ZipFile(targetFile)) {
            ZipEntry entry = zipFile.getEntry("inner.txt");
            assertNotNull("inner entry must exist", entry);
            String content = new String(zipFile.getInputStream(entry).readAllBytes(), "UTF-8");
            assertEquals(SAMPLE_TEXT, content);
        }
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ suffix removal
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        // no suffix – unchanged
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file", CompressionMode.GZ));

        // ZIP suffix removal
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        // no suffix – unchanged
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive", CompressionMode.ZIP));

        // NONE mode – always unchanged
        assertEquals("any.txt", Compressor.computeFileNameStrWithoutCompSuffix("any.txt", CompressionMode.NONE));
        assertEquals("any.txt.gz", Compressor.computeFileNameStrWithoutCompSuffix("any.txt.gz", CompressionMode.NONE));
    }

    @Test
    public void testToString() {
        Compressor comp = new Compressor(CompressionMode.NONE);
        assertThat(comp.toString(), containsString("Compressor"));
    }

    /* -----------------------------------------------------------------------
     * 3. Edge cases & exception handling
     * --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testCompressInNoneModeThrows() {
        Compressor comp = new Compressor(CompressionMode.NONE);
        comp.compress("doesNotMatter", "doesNotMatter", "inner");
    }

    @Test
    public void testCompressWhenSourceFileMissing() throws Exception {
        // delete source before calling compress
        sourceFile.delete();
        assertFalse(sourceFile.exists());

        Compressor comp = new Compressor(CompressionMode.GZ);
        targetFile = new File(sourceFile.getParentFile(), "missing.gz");

        // Should not throw, just issue a warning (no exception)
        comp.compress(sourceFile.getAbsolutePath(),
                      targetFile.getAbsolutePath(),
                      null);

        // No target should be created, source already missing
        assertFalse(targetFile.exists());
    }

    @Test
    public void testCompressWhenTargetAlreadyExists() throws Exception {
        // create a dummy target file beforehand
        Compressor comp = new Compressor(CompressionMode.GZ);
        targetFile = new File(sourceFile.getParentFile(), "alreadyExists.gz");
        targetFile.createNewFile(); // empty file

        // compress should detect existing target and abort (source stays)
        comp.compress(sourceFile.getAbsolutePath(),
                      targetFile.getAbsolutePath(),
                      null);

        assertTrue("source must remain because compression aborted", sourceFile.exists());
        assertTrue("target must remain unchanged", targetFile.exists());
        assertEquals(0, targetFile.length()); // unchanged empty file
    }

    @Test
    public void testZipCompressWithNullInnerEntryName() throws Exception {
        Compressor comp = new Compressor(CompressionMode.ZIP);
        targetFile = new File(sourceFile.getParentFile(),
                sourceFile.getName() + ".zip");

        // innerEntryName null -> should warn and do nothing
        comp.compress(sourceFile.getAbsolutePath(),
                      targetFile.getAbsolutePath(),
                      null);

        assertTrue("source must stay because innerEntryName is null", sourceFile.exists());
        assertFalse("no zip should be created", targetFile.exists());
    }

    @Test
    public void testAsyncCompressExecutes() throws Exception {
        Compressor comp = new Compressor(CompressionMode.GZ);
        comp.setContext(testContext); // needed for asyncCompress

        targetFile = new File(sourceFile.getParentFile(),
                sourceFile.getName() + ".gz");

        Future<?> f = comp.asyncCompress(sourceFile.getAbsolutePath(),
                                         targetFile.getAbsolutePath(),
                                         null);
        // wait for completion
        f.get(5, TimeUnit.SECONDS);

        // verify result as in synchronous case
        assertFalse(sourceFile.exists());
        assertTrue(targetFile.exists());

        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(targetFile))) {
            String decompressed = new String(gis.readAllBytes(), "UTF-8");
            assertEquals(SAMPLE_TEXT, decompressed);
        }
    }

    /* -----------------------------------------------------------------------
     * 4. Additional sanity checks for internal helpers (package‑private)
     * --------------------------------------------------------------------- */

    @Test
    public void testComputeZipEntryFromString() {
        Compressor comp = new Compressor(CompressionMode.ZIP);
        // filename with .zip suffix should be stripped for the entry name
        ZipEntry entry = comp.computeZipEntry("mylog-2023-01-01.zip");
        assertEquals("mylog-2023-01-01", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromFile() throws Exception {
        Compressor comp = new Compressor(CompressionMode.ZIP);
        File dummy = File.createTempFile("dummy-", ".zip");
        dummy.deleteOnExit();
        ZipEntry entry = comp.computeZipEntry(dummy);
        // the entry name should be the file name without .zip
        assertEquals(dummy.getName().substring(0, dummy.getName().length() - 4), entry.getName());
    }
}
