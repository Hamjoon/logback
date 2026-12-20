package ch.qos.logback.core.rolling.helper;

import org.junit.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeBasedArchiveRemover}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and correct detection of the {@code parentClean} flag.</li>
 *   <li>Basic behaviour of {@code cleanAsynchronously} (future completion).</li>
 *   <li>File deletion performed by {@code clean} respecting {@code maxHistory}.</li>
 *   <li>Deletion of a parent directory when the pattern creates sub‑folders.</li>
 *   <li>Effect of {@code setTotalSizeCap} together with {@code capTotalSize}.</li>
 *   <li>Utility methods such as {@code getPeriodOffsetForDeletionTarget} and {@code toString}.</li>
 *   <li>Edge‑case handling (no matching files, empty directories, etc.).</li>
 * </ul>
 *
 * The test uses a very small temporary directory hierarchy and a minimal
 * {@link Context} implementation ( {@code SimpleContext} ) that satisfies the
 * methods required by {@link TimeBasedArchiveRemover} without pulling in any
 * additional Logback classes.
 */
public class TimeBasedArchiveRemoverTest {

    private static final String SIMPLE_PATTERN = "test-%d{yyyy-MM-dd}.log";
    private static final String SUBFOLDER_PATTERN = "subdir/test-%d{yyyy-MM-dd}.log";

    private Path tempDir;
    private SimpleContext simpleContext;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("tbar-test-");
        simpleContext = new SimpleContext();
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary directory
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /**
     * Minimal {@link Context} implementation providing only the features used
     * by {@link TimeBasedArchiveRemover}. All other methods are no‑ops.
     */
    private static class SimpleContext implements Context {

        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public void setName(String name) {}
        @Override public String getName() { return "SimpleContext"; }

        @Override public void addStatus(Status status) {}
        @Override public StatusManager getStatusManager() { return null; }

        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public Object removeObject(String key) { return null; }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getProperty(String key) { return null; }
        @Override public boolean hasProperty(String key) { return false; }
        @Override public Map<String, String> getPropertyMap() { return Collections.emptyMap(); }

        @Override public List<ch.qos.logback.core.spi.TurboFilter> getTurboFilterList() { return Collections.emptyList(); }
        @Override public void registerTurboFilter(ch.qos.logback.core.spi.TurboFilter filter) {}

        @Override public Object getConfigurationLock() { return this; }

        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public ExecutorService getScheduledExecutorService() { return executor; }
        @Override public ExecutorService getAlternateExecutorService() { return executor; }

        // The remaining methods of Context are not required for the tests.
    }

    /**
     * Helper that creates a {@link FileNamePattern} bound to the temporary directory.
     */
    private FileNamePattern createPattern(String pattern) {
        // The pattern may contain relative path components; we prefix it with the temp dir.
        String fullPattern = tempDir.toAbsolutePath().toString() + File.separator + pattern;
        return new FileNamePattern(fullPattern, simpleContext);
    }

    /**
     * Helper that creates a {@link RollingCalendar} using a daily date pattern.
     */
    private RollingCalendar createCalendar() {
        return new RollingCalendar("yyyy-MM-dd");
    }

    /**
     * Creates an empty file that matches the supplied pattern for the given instant.
     */
    private File createFileForInstant(FileNamePattern fnp, Instant instant) throws IOException {
        String fileName = fnp.convert(instant);
        File file = new File(fileName);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        assertTrue("Unable to create test file " + file, file.createNewFile());
        return file;
    }

    /**
     * Writes {@code size} bytes to the supplied file (overwrites any existing content).
     */
    private void writeBytes(File file, int size) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] data = new byte[size];
            Arrays.fill(data, (byte) 'a');
            fos.write(data);
        }
    }

    /**
     * Reflectively invoke a non‑public method on the supplied target.
     */
    private static Object invoke(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testConstructorParentCleanFlag() {
        // pattern without a sub‑folder → parentClean should be false
        FileNamePattern simple = createPattern(SIMPLE_PATTERN);
        TimeBasedArchiveRemover remover1 = new TimeBasedArchiveRemover(simple, createCalendar());
        assertFalse("parentClean must be false for simple pattern", getParentCleanFlag(remover1));

        // pattern with a sub‑folder → parentClean should be true
        FileNamePattern sub = createPattern(SUBFOLDER_PATTERN);
        TimeBasedArchiveRemover remover2 = new TimeBasedArchiveRemover(sub, createCalendar());
        assertTrue("parentClean must be true for pattern with '/'", getParentCleanFlag(remover2));
    }

    private boolean getParentCleanFlag(TimeBasedArchiveRemover remover) {
        // parentClean is final but package‑private; we can read it via reflection.
        try {
            java.lang.reflect.Field f = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
            f.setAccessible(true);
            return f.getBoolean(remover);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    @Test
    public void testCleanAsynchronouslyExecutesRunnable() throws Exception {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // inject our SimpleContext so that the alternate executor service is available
        java.lang.reflect.Field ctxField = TimeBasedArchiveRemover.class.getSuperclass()
                .getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(remover, simpleContext);

        Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Future<?> future = remover.cleanAsynchronously(now);
        // the future should complete quickly (no files to delete)
        future.get(5, TimeUnit.SECONDS);
        assertTrue("Future should be done after get()", future.isDone());
    }

    @Test
    public void testCleanRespectsMaxHistory() throws Exception {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(1); // keep only the most recent day

        // create two files: today and two days ago
        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant twoDaysAgo = today.minus(2, ChronoUnit.DAYS);

        File fileToday = createFileForInstant(fnp, today);
        File fileOld = createFileForInstant(fnp, twoDaysAgo);

        // sanity check that both files exist
        assertTrue(fileToday.exists());
        assertTrue(fileOld.exists());

        // invoke clean – it should delete the old file but keep today's file
        remover.clean(today);

        assertTrue("Today's file must stay", fileToday.exists());
        assertFalse("Old file must be deleted", fileOld.exists());
    }

    @Test
    public void testCleanPeriodDeletesFileAndParentWhenApplicable() throws Exception {
        FileNamePattern fnp = createPattern(SUBFOLDER_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // parentClean is true for this pattern (verified in earlier test)

        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        File file = createFileForInstant(fnp, today);
        File parentDir = file.getParentFile();

        assertTrue("File must exist before cleanPeriod", file.exists());
        assertTrue("Parent directory must exist before cleanPeriod", parentDir.isDirectory());

        // clean the period that contains the file
        remover.cleanPeriod(today);

        // file should be gone
        assertFalse("File must be deleted", file.exists());
        // because the parent directory is now empty, it should also be removed
        assertFalse("Parent directory should be removed when empty", parentDir.exists());
    }

    @Test
    public void testSetTotalSizeCapTriggersCapTotalSize() throws Exception {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(5);
        // Set a very small total size cap (10 bytes)
        remover.setTotalSizeCap(10L);

        // Create three files each 20 bytes (total 60 > 10)
        Instant today = Instant.now().truncatedTo(ChronoUnit.DAYS);
        List<File> files = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Instant instant = today.minus(i, ChronoUnit.DAYS);
            File f = createFileForInstant(fnp, instant);
            writeBytes(f, 20);
            files.add(f);
        }

        // Ensure files exist and have the expected size
        for (File f : files) {
            assertTrue(f.exists());
            assertEquals(20L, f.length());
        }

        // Invoke the private capTotalSize method via reflection
        invoke(remover, "capTotalSize", new Class<?>[]{Instant.class}, today);

        // All files should have been removed because the size cap was exceeded
        for (File f : files) {
            assertFalse("File " + f + " should be deleted by capTotalSize", f.exists());
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(3);
        int offset = remover.getPeriodOffsetForDeletionTarget();
        assertEquals(-4, offset); // -maxHistory - 1 = -3 - 1 = -4
    }

    @Test
    public void testToString() {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastClean_FirstCall() throws Exception {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // Inject a deterministic RollingCalendar that reports 2 periods crossed for the first call.
        // We achieve this by spying on the RollingCalendar via a subclass.
        RollingCalendar spyRc = new RollingCalendar("yyyy-MM-dd") {
            @Override
            public long periodBarriersCrossed(long start, long end) {
                // Simulate that exactly two period barriers have been crossed.
                return 2L;
            }
        };
        java.lang.reflect.Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(remover, spyRc);

        // Access the package‑private method via reflection
        int periods = (int) invoke(remover, "computeElapsedPeriodsSinceLastClean",
                new Class<?>[]{long.class}, Instant.now().toEpochMilli());

        assertEquals("First call should report 2 elapsed periods", 2, periods);
    }

    @Test
    public void testCleanWhenNoMatchingFilesDoesNothing() throws Exception {
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(1);

        // No files are created at all.
        Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        // Should not throw any exception.
        remover.clean(now);
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testRemoveFolderIfEmptyStopsAtDepthThree() throws Exception {
        // Build a three‑level directory hierarchy under tempDir.
        Path level1 = Files.createDirectory(tempDir.resolve("lvl1"));
        Path level2 = Files.createDirectory(level1.resolve("lvl2"));
        Path level3 = Files.createDirectory(level2.resolve("lvl3"));

        // Create a dummy file inside the deepest directory.
        Path dummy = Files.createFile(level3.resolve("dummy.txt"));

        // Ensure the structure exists.
        assertTrue(Files.isDirectory(level1));
        assertTrue(Files.isDirectory(level2));
        assertTrue(Files.isDirectory(level3));
        assertTrue(Files.isRegularFile(dummy));

        // Build a remover (the actual pattern is irrelevant for this test).
        FileNamePattern fnp = createPattern(SIMPLE_PATTERN);
        RollingCalendar rc = createCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);

        // Invoke the private removeFolderIfEmpty on the deepest directory.
        invoke(remover, "removeFolderIfEmpty",
                new Class<?>[]{File.class, int.class},
                level3.toFile(), 0);

        // The deepest directory should be removed because it becomes empty.
        assertFalse("Level 3 should be removed", Files.exists(level3));
        // Level 2 should also be removed (empty after level 3 removal).
        assertFalse("Level 2 should be removed", Files.exists(level2));
        // Level 1 should also be removed (empty after level 2 removal).
        assertFalse("Level 1 should be removed", Files.exists(level1));
        // The tempDir itself must still exist (depth limit prevents its removal).
        assertTrue("Root temp directory must remain", Files.isDirectory(tempDir));
    }
}
