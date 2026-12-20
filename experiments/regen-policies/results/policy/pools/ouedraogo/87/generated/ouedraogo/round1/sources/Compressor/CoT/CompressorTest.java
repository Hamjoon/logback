package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class CompressorTest {

    /*** -----------------------------------------------------------------------
     *  Helper classes
     *  ----------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation that supplies an {@link ExecutorService}
     * and a simple {@link StatusManager} that records added {@link Status} objects.
     * This implementation satisfies the needs of the tests without pulling in the
     * full Logback context hierarchy.
     */
    private static class SimpleContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        @Override
        public void setName(String name) {
        }

        @Override
        public String getName() {
            return "simple";
        }

        @Override
        public void addInstanceListener(Object listener) {
        }

        @Override
        public void removeInstanceListener(Object listener) {
        }

        @Override
        public void addTurboFilter(Object turboFilter) {
        }

        @Override
        public void addListener(Object listener) {
        }

        @Override
        public void removeListener(Object listener) {
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        // The remaining methods of Context are not used by the Compressor tests.
        // They are provided as no‑op implementations to keep the compiler happy.
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    }

    /**
     * Very small {@link StatusManager} that simply records the statuses that are
     * added. Test code can query this manager to assert that warnings or errors
     * were emitted.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        // Unused methods – provide no‑op implementations
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, boolean b) {}
        @Override public void addInfo(String msg, int i, Throwable t) {}
        @Override public void addInfo(String msg, int i, Throwable t, boolean b) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, boolean b) {}
        @Override public void addWarn(String msg, int i, Throwable t) {}
        @Override public void addWarn(String msg, int i, Throwable t, boolean b) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addError(String msg, int i, boolean b) {}
        @Override public void addError(String msg, int i, Throwable t) {}
        @Override public void addError(String msg, int i, Throwable t, boolean b) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addInfo(String msg, Throwable t, boolean b) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public void addWarn(String msg, Throwable t, boolean b) {}
        @Override public void addError(String msg, Throwable t) {}
        @Override public void addError(String msg, Throwable t, boolean b) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i) {}
        @Override public boolean contains(Status status) { return false; }
        @Override public void clear() { statuses.clear(); }
    }

    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("compressorTest");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete temporary directory
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /*** -----------------------------------------------------------------------
     *  1. List of public methods (extracted from Compressor)
     *  ----------------------------------------------------------------------- */
    // public Compressor(CompressionMode compressionMode)
    // public void compress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName)
    // public static String computeFileNameStrWithoutCompSuffix(String fileNamePatternStr, CompressionMode compressionMode)
    // public Future<?> asyncCompress(String nameOfFile2Compress, String nameOfCompressedFile, String innerEntryName) throws RolloverFailure
    // public String toString()

    /*** -----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     *  ----------------------------------------------------------------------- */

    @Test
    public void testConstructorAndToString() {
        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        assertEquals("ch.qos.logback.core.rolling.helper.Compressor", gzCompressor.toString());

        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        assertEquals("ch.qos.logback.core.rolling.helper.Compressor", zipCompressor.toString());
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_GZ() {
        String result = Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ);
        assertEquals("logfile", result);
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_ZIP() {
        String result = Compressor.computeFileNameStrWithoutCompSuffix("archive.zip", CompressionMode.ZIP);
        assertEquals("archive", result);
    }

    @Test
    public void testComputeFileNameStrWithoutCompSuffix_None() {
        String result = Compressor.computeFileNameStrWithoutCompSuffix("plain.txt", CompressionMode.NONE);
        assertEquals("plain.txt", result);
    }

    /*** -----------------------------------------------------------------------
     *  3. Edge‑case & exception tests
     *  ----------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testCompressWhenModeIsNone() {
        Compressor noneCompressor = new Compressor(CompressionMode.NONE);
        noneCompressor.compress("dummy", "dummy.gz", null);
    }

    @Test
    public void testCompressGZCreatesFileAndDeletesSource() throws IOException {
        // Arrange
        Path source = Files.createFile(tempDir.resolve("sample.txt"));
        Files.write(source, "hello world".getBytes());

        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        gzCompressor.setContext(new SimpleContext());

        // Act
        gzCompressor.compress(source.toString(),
                tempDir.resolve("sampleCompressed").toString(),
                null);

        // Assert
        Path gzFile = tempDir.resolve("sampleCompressed.gz");
        assertTrue("Compressed .gz file should exist", Files.exists(gzFile));
        assertFalse("Original source file should be deleted", Files.exists(source));
    }

    @Test
    public void testCompressZIPCreatesZipAndDeletesSource() throws IOException {
        // Arrange
        Path source = Files.createFile(tempDir.resolve("data.txt"));
        Files.write(source, "zip content".getBytes());

        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        zipCompressor.setContext(new SimpleContext());

        // Act
        zipCompressor.compress(source.toString(),
                tempDir.resolve("archive").toString(),
                "inner.txt");

        // Assert
        Path zipFile = tempDir.resolve("archive.zip");
        assertTrue("Compressed .zip file should exist", Files.exists(zipFile));
        assertFalse("Original source file should be deleted", Files.exists(source));

        // Verify that the zip entry name is exactly the inner name supplied
        try (FileInputStream fis = new FileInputStream(zipFile.toFile());
             java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(fis)) {
            java.util.zip.ZipEntry entry = zis.getNextEntry();
            assertNotNull("Zip entry should be present", entry);
            assertEquals("inner.txt", entry.getName());
        }
    }

    @Test
    public void testCompressZIPWithNullInnerEntryNameDoesNotCreateZip() throws IOException {
        // Arrange
        Path source = Files.createFile(tempDir.resolve("orphan.txt"));
        Files.write(source, "data".getBytes());

        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        SimpleContext ctx = new SimpleContext();
        zipCompressor.setContext(ctx);

        // Act
        zipCompressor.compress(source.toString(),
                tempDir.resolve("shouldNotExist").toString(),
                null);

        // Assert
        Path expectedZip = tempDir.resolve("shouldNotExist.zip");
        assertFalse("Zip file must not be created when innerEntryName is null", Files.exists(expectedZip));
        assertTrue("Source file must remain because compression was aborted", Files.exists(source));

        // Verify that a warning status was added
        boolean warningFound = ctx.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("innerEntryName"));
        assertTrue("A WarnStatus about null innerEntryName should be recorded", warningFound);
    }

    @Test
    public void testCompressWhenSourceFileDoesNotExist() {
        // Arrange
        Path nonExisting = tempDir.resolve("noSuchFile.txt");
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        SimpleContext ctx = new SimpleContext();
        zipCompressor.setContext(ctx);

        // Act
        zipCompressor.compress(nonExisting.toString(),
                tempDir.resolve("target.zip").toString(),
                "inner.txt");

        // Assert
        Path target = tempDir.resolve("target.zip");
        assertFalse("Target zip must not be created when source does not exist", Files.exists(target));

        boolean warningFound = ctx.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("does not exist"));
        assertTrue("A WarnStatus about missing source file should be recorded", warningFound);
    }

    @Test
    public void testCompressWhenTargetAlreadyExists() throws IOException {
        // Arrange
        Path source = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(source, "content".getBytes());

        Path existingTarget = Files.createFile(tempDir.resolve("already.zip"));
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        SimpleContext ctx = new SimpleContext();
        zipCompressor.setContext(ctx);

        // Act
        zipCompressor.compress(source.toString(),
                existingTarget.toString(),
                "inner.txt");

        // Assert
        // The existing zip must stay untouched and source must still exist
        assertTrue("Existing target file must still exist", Files.exists(existingTarget));
        assertTrue("Source file must not be deleted because compression was aborted", Files.exists(source));

        boolean warningFound = ctx.getStatusManager().getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("exist already"));
        assertTrue("A WarnStatus about existing target should be recorded", warningFound);
    }

    @Test
    public void testAsyncCompressExecutesInBackground() throws Exception {
        // Arrange
        Path source = Files.createFile(tempDir.resolve("async.txt"));
        Files.write(source, "async data".getBytes());

        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        SimpleContext ctx = new SimpleContext();
        gzCompressor.setContext(ctx);

        // Act
        Future<?> future = gzCompressor.asyncCompress(
                source.toString(),
                tempDir.resolve("asyncCompressed").toString(),
                null);

        // Wait for the background task to finish
        future.get(5, TimeUnit.SECONDS);

        // Assert
        Path gzFile = tempDir.resolve("asyncCompressed.gz");
        assertTrue("Compressed file should be created by asyncCompress", Files.exists(gzFile));
        assertFalse("Original file should be deleted by asyncCompress", Files.exists(source));
    }

    /*** -----------------------------------------------------------------------
     *  4. Additional tests for computeZipEntry helpers
     *  ----------------------------------------------------------------------- */

    @Test
    public void testComputeZipEntryFromFile() {
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        File dummyZip = new File("myArchive.zip");
        ZipEntry entry = zipCompressor.computeZipEntry(dummyZip);
        assertEquals("myArchive", entry.getName());
    }

    @Test
    public void testComputeZipEntryFromString() {
        Compressor zipCompressor = new Compressor(CompressionMode.ZIP);
        ZipEntry entry = zipCompressor.computeZipEntry("sample.zip");
        assertEquals("sample", entry.getName());
    }
}
