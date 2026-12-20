package ch.qos.logback.core.rolling.helper;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.WarnStatus;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import java.util.zip.*;

import static org.junit.Assert.*;

public class CompressorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that only provides an
     * {@link ExecutorService} and a {@link StatusManager} that records the
     * statuses added by the {@link Compressor}.  All other methods throw
     * {@link UnsupportedOperationException} because they are not needed for
     * the tests.
     */
    private static class SimpleContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not required for the test suite.
        // -----------------------------------------------------------------
        @Override public void start() { throw new UnsupportedOperationException(); }
        @Override public void stop() { throw new UnsupportedOperationException(); }
        @Override public boolean isStarted() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void addStatus(Status status) { throw new UnsupportedOperationException(); }
        @Override public void addInfo(String msg) { throw new UnsupportedOperationException(); }
        @Override public void addInfo(String msg, Throwable ex) { throw new UnsupportedOperationException(); }
        @Override public void addWarn(String msg) { throw new UnsupportedOperationException(); }
        @Override public void addWarn(String msg, Throwable ex) { throw new UnsupportedOperationException(); }
        @Override public void addError(String msg) { throw new UnsupportedOperationException(); }
        @Override public void addError(String msg, Throwable ex) { throw new UnsupportedOperationException(); }
        @Override public void setContext(Context context) { throw new UnsupportedOperationException(); }
        @Override public Context getContext() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public URL getResource(String resourceName) { throw new UnsupportedOperationException(); }
        @Override public URL getResource(String resourceName, ClassLoader classLoader) { throw new UnsupportedOperationException(); }
        @Override public void reset() { throw new UnsupportedOperationException(); }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) { throw new UnsupportedOperationException(); }
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) { throw new UnsupportedOperationException(); }
        @Override public List<ch.qos.logback.core.spi.LifeCycle> getListenerList() { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple {@link StatusManager} that records every status added so that
     * the tests can verify warnings and errors produced by {@link Compressor}.
     */
    private static class RecordingStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override public void addInfo(String msg) { add(new ch.qos.logback.core.status.InfoStatus(msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new ch.qos.logback.core.status.InfoStatus(msg, this, ex)); }
        @Override public void addWarn(String msg) { add(new WarnStatus(msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new WarnStatus(msg, this, ex)); }
        @Override public void addError(String msg) { add(new ch.qos.logback.core.status.ErrorStatus(msg, this)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, this, ex)); }

        // The remaining methods are not needed for the tests.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void reset() { statuses.clear(); }
        @Override public boolean contains(Status status) { return statuses.contains(status); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) { }
        @Override public boolean isErrorFree() { return true; }
        @Override public void add(StatusListener listener) { }
        @Override public void remove(StatusListener listener) { }
        @Override public void addListener(StatusListener listener) { }
        @Override public void removeListener(StatusListener listener) { }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addInfo(Status status, Throwable ex) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addWarn(Status status, Throwable ex) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void addError(Status status, Throwable ex) { add(status); }
    }

    /* --------------------------------------------------------------------- */
    /* Test fixtures                                                         */
    /* --------------------------------------------------------------------- */

    private File tempDir;
    private SimpleContext context;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressorTest").toFile();
        context = new SimpleContext();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
        context.getExecutorService().shutdownNow();
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    private File createTempFile(String name, byte[] content) throws IOException {
        File f = new File(tempDir, name);
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content);
        }
        return f;
    }

    /* --------------------------------------------------------------------- */
    /* Public method list (for documentation)                               */
    /* --------------------------------------------------------------------- */
    // 1. Compressor(CompressionMode compressionMode)
    // 2. void compress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName)
    // 3. static String computeFileNameStrWithoutCompSuffix(String fileNamePatternStr, CompressionMode compressionMode)
    // 4. void createMissingTargetDirsIfNecessary(File file)
    // 5. String toString()
    // 6. Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) throws RolloverFailure

    /* --------------------------------------------------------------------- */
    /* Basic functional tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGzCompressionCreatesGzFileAndDeletesSource() throws Exception {
        byte[] data = "hello world".getBytes("UTF-8");
        File source = createTempFile("sample.txt", data);

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(context);
        compressor.compress(source.getAbsolutePath(),
                new File(tempDir, "sample.gz").getAbsolutePath(),
                null);

        // source file should be deleted
        assertFalse("source file must be deleted", source.exists());

        // .gz file must exist
        File gzFile = new File(tempDir, "sample.gz");
        assertTrue("gz file must exist", gzFile.exists());

        // decompress and verify content
        try (FileInputStream fis = new FileInputStream(gzFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             java.util.zip.GZIPInputStream gis = new java.util.zip.GZIPInputStream(bis)) {

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = gis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            assertArrayEquals("decompressed content must match original", data, baos.toByteArray());
        }
    }

    @Test
    public void testZipCompressionCreatesZipFileAndDeletesSource() throws Exception {
        byte[] data = "zip test content".getBytes("UTF-8");
        File source = createTempFile("zipSource.txt", data);
        String innerName = "inner.txt";

        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(context);
        compressor.compress(source.getAbsolutePath(),
                new File(tempDir, "archive.zip").getAbsolutePath(),
                innerName);

        // source file should be deleted
        assertFalse(source.exists());

        // zip file must exist
        File zipFile = new File(tempDir, "archive.zip");
        assertTrue(zipFile.exists());

        // read zip entry and verify content
        try (FileInputStream fis = new FileInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry = zis.getNextEntry();
            assertNotNull("zip must contain an entry", entry);
            assertEquals("entry name must be the inner name supplied", innerName, entry.getName());

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = zis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            assertArrayEquals("content inside zip must match original", data, baos.toByteArray());
        }
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testCompressInNoneModeThrows() {
        Compressor compressor = new Compressor(CompressionMode.NONE);
        compressor.setContext(context);
        compressor.compress("doesNotMatter.txt", "out.zip", "inner");
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ suffix removal
        assertEquals("file", Compressor.computeFileNameStrWithoutCompSuffix("file.gz", CompressionMode.GZ));
        // GZ suffix not present – unchanged
        assertEquals("file.txt", Compressor.computeFileNameStrWithoutCompSuffix("file.txt", CompressionMode.GZ));

        // ZIP suffix removal
        assertEquals("archive", Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP));
        // ZIP suffix not present – unchanged
        assertEquals("archive.tar", Compressor.computeFileNameStrWithoutCompSuffix("archive.tar", CompressionMode.ZIP));

        // NONE – unchanged
        assertEquals("plain", Compressor.computeFileNameStrWithoutCompSuffix("plain", CompressionMode.NONE));
    }

    @Test
    public void testAsyncCompressExecutesAndCompresses() throws Exception {
        byte[] data = "async test".getBytes("UTF-8");
        File source = createTempFile("async.txt", data);
        File target = new File(tempDir, "async.gz");

        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(context);

        Future<?> f = compressor.asyncCompress(source.getAbsolutePath(),
                target.getAbsolutePath(),
                null);

        // wait for completion
        f.get(5, TimeUnit.SECONDS);

        // source must be gone, target must exist and contain the original data
        assertFalse(source.exists());
        assertTrue(target.exists());

        try (FileInputStream fis = new FileInputStream(target);
             GZIPInputStream gis = new GZIPInputStream(fis)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = gis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            assertArrayEquals(data, baos.toByteArray());
        }
    }

    @Test
    public void testToStringReturnsClassName() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        assertEquals(Compressor.class.getName(), compressor.toString());
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / error handling tests                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testZipCompressWhenSourceDoesNotExistDoesNotCreateFile() {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(context);

        File nonExisting = new File(tempDir, "noSuchFile.txt");
        File target = new File(tempDir, "shouldNotBeCreated.zip");

        compressor.compress(nonExisting.getAbsolutePath(),
                target.getAbsolutePath(),
                "inner");

        assertFalse("target zip must not be created when source is missing", target.exists());

        // Verify a warning was recorded
        boolean warningFound = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("does not exist"));
        assertTrue("a warning about missing source file should be recorded", warningFound);
    }

    @Test
    public void testZipCompressWithNullInnerEntryNameDoesNotCreateFile() throws IOException {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(context);

        File source = createTempFile("src.txt", "data".getBytes("UTF-8"));
        File target = new File(tempDir, "out.zip");

        compressor.compress(source.getAbsolutePath(),
                target.getAbsolutePath(),
                null);

        assertFalse("zip should not be created when innerEntryName is null", target.exists());

        boolean warningFound = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("innerEntryName"));
        assertTrue("a warning about null innerEntryName should be recorded", warningFound);
    }

    @Test
    public void testZipCompressWhenTargetAlreadyExistsDoesNotOverwrite() throws IOException {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        compressor.setContext(context);

        // create a dummy target file beforehand
        File target = new File(tempDir, "alreadyThere.zip");
        assertTrue("pre‑create target file", target.createNewFile());

        File source = createTempFile("src.txt", "content".getBytes("UTF-8"));

        compressor.compress(source.getAbsolutePath(),
                target.getAbsolutePath(),
                "inner");

        // target must still be the empty file we created
        assertEquals("target file size must stay zero", 0, target.length());

        // source must not be deleted because compression never started
        assertTrue("source must still exist", source.exists());

        boolean warningFound = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("already"));
        assertTrue("a warning about existing target file should be recorded", warningFound);
    }

    @Test
    public void testGzCompressWhenTargetAlreadyExistsDoesNotOverwrite() throws IOException {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(context);

        File target = new File(tempDir, "already.gz");
        assertTrue(target.createNewFile()); // empty file

        File source = createTempFile("src.txt", "data".getBytes("UTF-8"));

        compressor.compress(source.getAbsolutePath(),
                target.getAbsolutePath(),
                null); // innerEntryName ignored for GZ

        // target must stay empty
        assertEquals(0, target.length());

        // source must still be present
        assertTrue(source.exists());

        // check that a warning was added (the implementation uses addWarn)
        boolean warningFound = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("already"));
        assertTrue("a warning about existing gz target should be recorded", warningFound);
    }

    @Test
    public void testGzCompressWhenSourceMissingAddsWarningAndDoesNothing() {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(context);

        File nonExisting = new File(tempDir, "nofile.txt");
        File target = new File(tempDir, "out.gz");

        compressor.compress(nonExisting.getAbsolutePath(),
                target.getAbsolutePath(),
                null);

        assertFalse("target must not be created when source is missing", target.exists());

        boolean warningFound = context.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("does not exist"));
        assertTrue("a warning about missing source file should be recorded", warningFound);
    }

    /* --------------------------------------------------------------------- */
    /* Additional helper tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeZipEntryUsesFileNameWithoutSuffix() {
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        ZipEntry entry = compressor.computeZipEntry("mylog.zip");
        assertEquals("mylog", entry.getName());
    }

    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParentDirectory() throws IOException {
        Compressor compressor = new Compressor(CompressionMode.GZ);
        compressor.setContext(context);

        File deepFile = new File(tempDir, "a/b/c/d.gz");
        // Ensure parent does not exist
        assertFalse(deepFile.getParentFile().exists());

        compressor.createMissingTargetDirsIfNecessary(deepFile);

        assertTrue("parent directories must be created", deepFile.getParentFile().exists());
    }
}
