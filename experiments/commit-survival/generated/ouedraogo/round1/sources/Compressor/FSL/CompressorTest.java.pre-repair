package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class CompressorTest {

    /* -------------------------------------------------------------
     * Helper classes – a very small Context implementation that
     * records added Status objects and provides an ExecutorService.
     * ------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods are not needed for the tests; they are
        // implemented as no‑ops or simple queries.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void onReset(StatusManager old) {}
        @Override public void clear() { statusList.clear(); }
    }

    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();
        private ExecutorService executorService = Executors.newSingleThreadExecutor();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public ExecutorService getExecutorService() { return executorService; }
        @Override public void setExecutorService(ExecutorService executorService) { this.executorService = executorService; }
    }

    private File tempDir;
    private TestContext testContext;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressorTest").toFile();
        testContext = new TestContext();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
        testContext.getExecutorService().shutdownNow();
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    private File createTempFile(String name, String content) throws IOException {
        File f = new File(tempDir, name);
        try (Writer w = new FileWriter(f)) {
            w.write(content);
        }
        return f;
    }

    /* -------------------------------------------------------------
     *  Tests for static helper computeFileNameStrWithoutCompSuffix
     * ------------------------------------------------------------- */
    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ));
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.zip", CompressionMode.ZIP));
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile", CompressionMode.NONE));

        // No suffix – should be unchanged
        assertEquals("logfile.txt", Compressor.computeFileNameStrWithoutCompSuffix("logfile.txt", CompressionMode.GZ));
        assertEquals("logfile.txt", Compressor.computeFileNameStrWithoutCompSuffix("logfile.txt", CompressionMode.ZIP));
    }

    /* -------------------------------------------------------------
     *  Tests for computeZipEntry (String & File overloads)
     * ------------------------------------------------------------- */
    @Test
    public void testComputeZipEntryString() {
        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        gzCompressor.setContext(testContext);
        ZipEntry entry = gzCompressor.computeZipEntry("mylog.gz");
        assertEquals("mylog", entry.getName());

        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        zipCompressor.setContext(testContext);
        ZipEntry zipEntry = zipCompressor.computeZipEntry("archive.zip");
        assertEquals("archive", zipEntry.getName());
    }

    @Test
    public void testComputeZipEntryFile() throws IOException {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(testContext);
        File dummy = new File(tempDir, "dummy.zip");
        dummy.createNewFile();
        ZipEntry entry = compressor.computeZipEntry(dummy);
        assertEquals("dummy", entry.getName());
    }

    /* -------------------------------------------------------------
     *  Test createMissingTargetDirsIfNecessary
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMissingTargetDirsIfNecessary() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(testContext);
        File deepFile = new File(tempDir, "a/b/c/d.txt");
        // parent directories do not exist yet
        assertFalse(deepFile.getParentFile().exists());

        compressor.createMissingTargetDirsIfNecessary(deepFile);
        assertTrue("Parent directories should have been created", deepFile.getParentFile().exists());
    }

    /* -------------------------------------------------------------
     *  GZ compression – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testGzCompressHappyPath() throws Exception {
        File source = createTempFile("msg.txt", "Hello GZ");
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(testContext);

        String targetName = new File(tempDir, "msg.gz").getAbsolutePath();
        compressor.compress(source.getAbsolutePath(), targetName, null);

        // source file must have been deleted
        assertFalse(source.exists());

        // target must exist
        File gzFile = new File(targetName);
        assertTrue(gzFile.exists());

        // verify content after decompression
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(gzFile));
             InputStreamReader isr = new InputStreamReader(gis);
             BufferedReader br = new BufferedReader(isr)) {
            String line = br.readLine();
            assertEquals("Hello GZ", line);
        }
    }

    /* -------------------------------------------------------------
     *  GZ compression – source does not exist → warning status
     * ------------------------------------------------------------- */
    @Test
    public void testGzCompressSourceMissing() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(testContext);
        String missingPath = new File(tempDir, "no-such-file.txt").getAbsolutePath();
        String targetPath = new File(tempDir, "out.gz").getAbsolutePath();

        compressor.compress(missingPath, targetPath, null);

        // No target should be created
        assertFalse(new File(targetPath).exists());

        // A WarnStatus must have been added
        boolean warnFound = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("does not exist"));
        assertTrue("Expected a WarnStatus for missing source file", warnFound);
    }

    /* -------------------------------------------------------------
     *  ZIP compression – happy path
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressHappyPath() throws Exception {
        File source = createTempFile("data.txt", "ZIP CONTENT");
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(testContext);

        String targetName = new File(tempDir, "archive.zip").getAbsolutePath();
        compressor.compress(source.getAbsolutePath(), targetName, "inner.txt");

        // source must be deleted
        assertFalse(source.exists());

        // target zip must exist
        File zipFile = new File(targetName);
        assertTrue(zipFile.exists());

        // Verify zip entry name and content
        try (ZipFile zf = new ZipFile(zipFile)) {
            ZipEntry entry = zf.entries().nextElement();
            assertEquals("data", entry.getName()); // because computeFileNameStrWithoutCompSuffix strips ".zip"
            try (InputStream is = zf.getInputStream(entry);
                 BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line = br.readLine();
                assertEquals("ZIP CONTENT", line);
            }
        }
    }

    /* -------------------------------------------------------------
     *  ZIP compression – null innerEntryName → warning status
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressNullInnerEntryName() throws IOException {
        File source = createTempFile("foo.txt", "content");
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(testContext);

        String target = new File(tempDir, "foo.zip").getAbsolutePath();
        compressor.compress(source.getAbsolutePath(), target, null);

        // No zip should be created because of early return
        assertFalse(new File(target).exists());

        boolean warnFound = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("innerEntryName"));
        assertTrue("Expected a WarnStatus for null innerEntryName", warnFound);
    }

    /* -------------------------------------------------------------
     *  ZIP compression – target already exists → warning status
     * ------------------------------------------------------------- */
    @Test
    public void testZipCompressTargetExists() throws IOException {
        File source = createTempFile("src.txt", "data");
        File existingTarget = new File(tempDir, "existing.zip");
        existingTarget.createNewFile(); // create empty target file

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(testContext);

        compressor.compress(source.getAbsolutePath(), existingTarget.getAbsolutePath(), "inner.txt");

        // source should NOT be deleted because compression aborted
        assertTrue(source.exists());

        boolean warnFound = testContext.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("exist already"));
        assertTrue("Expected a WarnStatus for existing target file", warnFound);
    }

    /* -------------------------------------------------------------
     *  Compression mode NONE – should throw UnsupportedOperationException
     * ------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testCompressNoneMode() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(testContext);
        compressor.compress("any", "any", "any");
    }

    /* -------------------------------------------------------------
     *  asyncCompress – runs compression in a separate thread
     * ------------------------------------------------------------- */
    @Test
    public void testAsyncCompress() throws Exception {
        // Prepare source file
        File source = createTempFile("async.txt", "async data");
        String target = new File(tempDir, "async.gz").getAbsolutePath();

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(testContext);

        Future<?> future = compressor.asyncCompress(source.getAbsolutePath(), target, null);
        // Wait for the async task to finish
        future.get(5, TimeUnit.SECONDS);

        // Verify result
        File gzFile = new File(target);
        assertTrue(gzFile.exists());
        assertFalse(source.exists());

        // Decompress to verify content
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(gzFile));
             InputStreamReader isr = new InputStreamReader(gis);
             BufferedReader br = new BufferedReader(isr)) {
            String line = br.readLine();
            assertEquals("async data", line);
        }
    }
}
