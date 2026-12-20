package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = new File(System.getProperty("java.io.tmpdir"), "tbar-test-" + System.nanoTime());
        assertTrue("Unable to create temp directory", tempDir.mkdirs());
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

    /**
     * Helper that creates a file with the given size (in bytes) inside {@code dir}.
     */
    private File createFileWithSize(File dir, String name, int size) throws IOException {
        File f = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(f)) {
            for (int i = 0; i < size; i++) {
                out.write('a');
            }
        }
        return f;
    }

    /**
     * Returns the file name that a {@link FileNamePattern} would generate for the supplied {@code instant}.
     */
    private String fileNameForInstant(FileNamePattern fnp, Instant instant) {
        return fnp.convert(instant);
    }

    /**
     * Test that a pattern **without** any '/' character does *not* request parent cleaning.
     */
    @Test
    public void testComputeParentCleaningFlag_NoSlash() {
        // pattern has a date token but no '/' anywhere
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy-MM-dd"));
        assertFalse("Parent cleaning flag must be false when pattern has no '/'", remover.computeParentCleaningFlag(fnp));
    }

    /**
     * Test that a pattern where the **date pattern** itself contains a '/' forces parent cleaning.
     */
    @Test
    public void testComputeParentCleaningFlag_SlashInDatePattern() {
        // date pattern contains a slash => parent cleaning required
        FileNamePattern fnp = new FileNamePattern("%d{yyyy/MM/dd}.log", null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy/MM/dd"));
        assertTrue("Parent cleaning flag must be true when date pattern contains '/'", remover.computeParentCleaningFlag(fnp));
    }

    /**
     * Test that a pattern where a **literal** after the date token contains a '/' also forces parent cleaning.
     */
    @Test
    public void testComputeParentCleaningFlag_SlashInLiteral() {
        // literal part after date token contains a slash
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}/subdir.log", null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy-MM-dd"));
        assertTrue("Parent cleaning flag must be true when literal after date token contains '/'", remover.computeParentCleaningFlag(fnp));
    }

    /**
     * Verify that {@code getParentDir} returns the immediate parent directory of a file.
     */
    @Test
    public void testGetParentDir() {
        File parent = new File(tempDir, "parent");
        assertTrue(parent.mkdir());
        File child = new File(parent, "child.log");
        assertTrue(child.createNewFile());

        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy-MM-dd"));

        File computedParent = remover.getParentDir(child);
        assertEquals("Parent directory should be returned", parent.getAbsoluteFile(), computedParent.getAbsoluteFile());
    }

    /**
     * Verify that {@code removeFolderIfEmpty} removes an empty directory and, recursively,
     * up to three parent levels if they become empty as a consequence.
     */
    @Test
    public void testRemoveFolderIfEmpty_DeletesEmptyHierarchy() {
        // Build a three‑level empty directory tree: a/b/c
        File levelA = new File(tempDir, "a");
        File levelB = new File(levelA, "b");
        File levelC = new File(levelB, "c");
        assertTrue(levelC.mkdirs());

        // Sanity check – all three directories exist and are empty
        assertTrue(levelA.isDirectory() && levelA.list().length == 0);
        assertTrue(levelB.isDirectory() && levelB.list().length == 0);
        assertTrue(levelC.isDirectory() && levelC.list().length == 0);

        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", null);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp,
                new RollingCalendar("yyyy-MM-dd"));

        // Ask the remover to delete the deepest empty directory
        remover.removeFolderIfEmpty(levelC);

        // All three directories must have disappeared (depth limit is 3)
        assertFalse(levelC.exists());
        assertFalse(levelB.exists());
        assertFalse(levelA.exists());
    }

    /**
     * Test that {@code cleanPeriod} deletes a file that matches the period and, when
     * {@code parentClean} is true, also deletes the (now empty) parent directory.
     */
    @Test
    public void testCleanPeriod_DeletesFileAndParentWhenParentClean() throws IOException {
        // Pattern that creates a sub‑folder (parentClean must be true)
        String pattern = "%d{yyyy/MM/dd}/log.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy/MM/dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // sanity: the flag must indeed be true
        assertTrue("parentClean should be true for pattern with sub‑folder", remover.parentClean);

        // Choose an instant (now) and compute the file name for that instant
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String fileName = fnp.convert(now);
        File file = new File(tempDir, fileName);
        assertTrue("Unable to create parent directories", file.getParentFile().mkdirs());
        assertTrue("Unable to create test file", file.createNewFile());

        // Verify the file exists before cleaning
        assertTrue("Test file must exist before cleanPeriod", file.exists());

        // Invoke cleanPeriod – it should delete the file and the (empty) parent directory
        remover.cleanPeriod(now);

        // File must be gone
        assertFalse("File should have been deleted by cleanPeriod", file.exists());

        // Parent directory (the day folder) must also be gone because it became empty
        assertFalse("Parent directory should have been removed because it became empty",
                file.getParentFile().exists());
    }

    /**
     * Test that {@code capTotalSize} deletes files once the cumulative size exceeds the configured cap.
     * The test creates three files of 10 bytes each, sets a cap of 15 bytes and a {@code maxHistory}
     * of 3 periods. After invoking {@code capTotalSize} only the newest file (the one belonging to the
     * current period) must remain.
     */
    @Test
    public void testCapTotalSize_DeletesWhenSizeCapExceeded() throws IOException {
        // Use an hourly pattern so that each hour maps to a distinct file
        String pattern = "%d{yyyy-MM-dd-HH}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(3);               // look at three periods (now, -1h, -2h)
        remover.setTotalSizeCap(15L);          // 15 bytes total cap

        // Build three files, each 10 bytes, belonging to now, now‑1h and now‑2h
        Instant now = Instant.now().truncatedTo(ChronoUnit.HOURS);
        List<File> created = new ArrayList<>();

        for (int offset = 0; offset < 3; offset++) {
            Instant instant = now.minus(offset, ChronoUnit.HOURS);
            String fileName = fnp.convert(instant);
            File f = new File(tempDir, fileName);
            assertTrue("Unable to create parent dirs for " + f, f.getParentFile().mkdirs());
            createFileWithSize(tempDir, fileName, 10);
            created.add(f);
            assertTrue("File should exist after creation", f.exists());
        }

        // Sanity – three files exist
        assertEquals(3, created.stream().filter(File::exists).count());

        // Run the size‑capping logic
        remover.capTotalSize(now);

        // The newest file (offset 0) must still be present; older ones must have been deleted
        File newest = new File(tempDir, fnp.convert(now));
        assertTrue("Newest file must remain", newest.exists());

        File older1 = new File(tempDir, fnp.convert(now.minus(1, ChronoUnit.HOURS)));
        File older2 = new File(tempDir, fnp.convert(now.minus(2, ChronoUnit.HOURS)));
        assertFalse("First older file must have been deleted", older1.exists());
        assertFalse("Second older file must have been deleted", older2.exists());
    }

    /**
     * Verify that {@code computeElapsedPeriodsSinceLastClean} returns a positive number
     * when the last heartbeat is set to an earlier instant.
     */
    @Test
    public void testComputeElapsedPeriodsSinceLastClean_SubsequentCall() {
        // Daily pattern – easier to reason about elapsed days
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);

        // Simulate a previous heartbeat two days ago
        Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant twoDaysAgo = now.minus(2, ChronoUnit.DAYS);
        // Directly set the private field via reflection
        try {
            java.lang.reflect.Field hb = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
            hb.setAccessible(true);
            hb.setLong(remover, twoDaysAgo.toEpochMilli());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        int periods = remover.computeElapsedPeriodsSinceLastClean(now.toEpochMilli());
        // For a daily rolling calendar we expect exactly 2 periods (the two day boundaries)
        assertTrue("Elapsed periods should be at least 2", periods >= 2);
    }

    /**
     * Test that {@code clean} deletes the file belonging to the *previous* period when
     * {@code maxHistory} is zero (the default deletion offset is {@code -1}).
     */
    @Test
    public void testClean_DeletesFileFromPreviousPeriod() throws IOException {
        // Simple daily pattern – file name is e.g. 2023-01-01.log
        String pattern = "%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(0); // forces offset = -1

        // Build a file that belongs to yesterday
        Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        Instant yesterday = now.minus(1, ChronoUnit.DAYS);
        String yesterdayFileName = fnp.convert(yesterday);
        File file = new File(tempDir, yesterdayFileName);
        assertTrue("Unable to create parent directories", file.getParentFile().mkdirs());
        assertTrue("Unable to create test file", file.createNewFile());
        assertTrue("File must exist before clean()", file.exists());

        // Run the cleaning logic
        remover.clean(now);

        // The file for yesterday must have been removed
        assertFalse("File from previous period should have been deleted", file.exists());
    }

    /**
     * Verify that {@code getFilesInPeriod} returns an empty array when the generated
     * filename does not exist, and a single‑element array when it does.
     */
    @Test
    public void testGetFilesInPeriod_ExistingAndNonExisting() throws IOException {
        String pattern = "%d{yyyy-MM-dd}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);

        Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        // No file created for 'now' – should get an empty array
        File[] none = remover.getFilesInPeriod(now);
        assertNotNull(none);
        assertEquals(0, none.length);

        // Create a file for 'now' and test again
        String fileName = fnp.convert(now);
        File f = new File(tempDir, fileName);
        assertTrue(f.getParentFile().mkdirs());
        assertTrue(f.createNewFile());

        File[] one = remover.getFilesInPeriod(now);
        assertNotNull(one);
        assertEquals(1, one.length);
        assertEquals(f.getAbsolutePath(), one[0].getAbsolutePath());
    }

    /**
     * Simple sanity test for {@code toString()} – it must return the fully‑qualified class name.
     */
    @Test
    public void testToString() {
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        assertEquals("c.q.l.core.rolling.helper.TimeBasedArchiveRemover", remover.toString());
    }
}
