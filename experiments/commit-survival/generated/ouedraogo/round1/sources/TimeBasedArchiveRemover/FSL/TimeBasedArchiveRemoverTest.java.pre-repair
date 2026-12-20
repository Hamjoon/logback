package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.util.TimeZone;
import java.util.Locale;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemoverTest {

    /**
     * Helper that creates a temporary directory that is deleted after the test.
     */
    private File createTempDir() throws IOException {
        File temp = File.createTempFile("tbar", "dir");
        assertTrue(temp.delete());
        assertTrue(temp.mkdir());
        temp.deleteOnExit();
        return temp;
    }

    /**
     * Helper that writes a file with the given size (in bytes).
     */
    private File writeFile(File file, int size) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            for (int i = 0; i < size; i++) {
                fw.write('a');
            }
        }
        assertTrue(file.exists() && file.isFile());
        return file;
    }

    @Test
    public void testParentCleaningFlagTrueWhenPatternContainsSlash() {
        // pattern that contains a '/' after the date token
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        String pattern = tempDir.getAbsolutePath() + "/%d{yyyy/MM/dd}/log.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // The constructor computes the flag
        assertTrue(remover.parentClean);
    }

    @Test
    public void testParentCleaningFlagFalseWhenPatternHasNoSlash() {
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        String pattern = tempDir.getAbsolutePath() + "/log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        assertFalse(remover.parentClean);
    }

    @Test
    public void testCheckAndDeleteFileBehaviour() throws IOException {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd")
        );

        // null file
        assertFalse(remover.checkAndDeleteFile(null));

        // non‑existent file
        File nonExistent = new File("this_file_should_not_exist_12345.tmp");
        assertFalse(nonExistent.exists());
        assertFalse(remover.checkAndDeleteFile(nonExistent));

        // existent file – should be deleted successfully
        File temp = File.createTempFile("tbar", ".tmp");
        temp.deleteOnExit();
        assertTrue(temp.exists());
        assertTrue(remover.checkAndDeleteFile(temp));
        assertFalse(temp.exists());
    }

    @Test
    public void testGetFilesInPeriodReturnsExistingFile() throws IOException {
        File tempDir = createTempDir();
        String pattern = new File(tempDir, "%d{yyyy-MM-dd}.log").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);

        Instant now = Instant.now();
        String fileName = fnp.convert(now);
        File file = new File(fileName);
        writeFile(file, 10);

        File[] result = remover.getFilesInPeriod(now);
        assertEquals(1, result.length);
        assertEquals(file.getAbsolutePath(), result[0].getAbsolutePath());
    }

    @Test
    public void testGetFilesInPeriodReturnsEmptyWhenFileMissing() {
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        String pattern = new File(tempDir, "%d{yyyy-MM-dd}.log").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);

        Instant now = Instant.now(); // no file is created
        File[] result = remover.getFilesInPeriod(now);
        assertEquals(0, result.length);
    }

    @Test
    public void testCleanPeriodDeletesFileAndParentWhenParentCleanIsTrue() throws IOException {
        File tempRoot = createTempDir();
        // pattern creates a sub‑directory per day
        String pattern = new File(tempRoot, "%d{yyyy/MM/dd}/log.txt").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        assertTrue(remover.parentClean);

        Instant now = Instant.now();
        String filePath = fnp.convert(now);
        File logFile = new File(filePath);
        writeFile(logFile, 20);

        // Ensure parent directories exist
        File parentDir = logFile.getParentFile();
        assertTrue(parentDir.isDirectory());

        // Perform cleaning
        remover.cleanPeriod(now);

        // File must be gone
        assertFalse(logFile.exists());

        // Because the parent directory is now empty, it must be removed
        assertFalse(parentDir.exists());

        // The top‑level temporary directory must still exist (depth limit is 3)
        assertTrue(tempRoot.exists());
    }

    @Test
    public void testCleanPeriodDoesNotDeleteParentWhenParentCleanIsFalse() throws IOException {
        File tempRoot = createTempDir();
        // pattern without any '/' after the date token
        String pattern = new File(tempRoot, "log-%d{yyyy-MM-dd}.txt").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        assertFalse(remover.parentClean);

        Instant now = Instant.now();
        String filePath = fnp.convert(now);
        File logFile = new File(filePath);
        writeFile(logFile, 15);

        // Perform cleaning
        remover.cleanPeriod(now);

        // File must be gone
        assertFalse(logFile.exists());

        // No extra directory should have been removed (there is none)
        // Just verify that the root temporary directory still exists
        assertTrue(tempRoot.exists());
    }

    @Test
    public void testCapTotalSizeDeletesWhenSizeExceedsCap() throws IOException {
        File tempRoot = createTempDir();
        String pattern = new File(tempRoot, "%d{yyyy-MM-dd}/log.txt").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        // we want to look at two periods (current and previous)
        remover.setMaxHistory(2);
        // cap set to 30 bytes – the first file (current period) will be 40 bytes, the second 20 bytes
        remover.setTotalSizeCap(30L);

        Instant now = Instant.now();

        // current period file – 40 bytes (will cause deletion)
        File currentFile = new File(fnp.convert(now));
        writeFile(currentFile, 40);

        // previous period file – 20 bytes (should stay)
        Instant previous = rc.getEndOfNextNthPeriod(now, -1);
        File previousFile = new File(fnp.convert(previous));
        writeFile(previousFile, 20);

        // Run capTotalSize directly
        remover.capTotalSize(now);

        // Current file should be deleted, previous file should remain
        assertFalse("Current period file should have been deleted", currentFile.exists());
        assertTrue("Previous period file should remain", previousFile.exists());
    }

    @Test
    public void testDescendingSortDoesNotChangeArrayWhenNotOverridden() {
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd")
        );

        File f1 = new File("a");
        File f2 = new File("b");
        File[] arr = new File[]{f1, f2};

        // Capture original order
        File firstBefore = arr[0];
        remover.descendingSort(arr, Instant.now());
        // Order must be unchanged
        assertSame(firstBefore, arr[0]);
    }

    @Test
    public void testGetParentDirReturnsCorrectParent() throws IOException {
        File tempDir = createTempDir();
        File child = new File(tempDir, "sub/file.txt");
        assertTrue(child.getParentFile().mkdirs());
        writeFile(child, 5);

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                new RollingCalendar("yyyy-MM-dd")
        );

        File parent = remover.getParentDir(child);
        assertEquals(child.getParentFile().getAbsolutePath(), parent.getAbsolutePath());
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanFirstInvocation() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                rc
        );

        // First call – lastHeartBeat is UNINITIALIZED
        Instant now = Instant.now();
        int periods = remover.computeElapsedPeriodsSinceLastClean(now.toEpochMilli());

        // With a daily pattern and no previous heartbeat, the method should return at most
        // MAX_VALUE_FOR_INACTIVITY_PERIODS (14*24). In practice it will be 1 for a fresh start.
        assertTrue("Periods elapsed should be >= 1", periods >= 1);
    }

    @Test
    public void testComputeElapsedPeriodsSinceLastCleanSubsequentInvocation() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(
                new FileNamePattern("dummy", null),
                rc
        );

        // Simulate a previous clean 1 day ago
        Instant previous = Instant.now().minusSeconds(24 * 60 * 60);
        remover.lastHeartBeat = previous.toEpochMilli();

        // Now ask for periods elapsed after another day
        Instant now = previous.plusSeconds(24 * 60 * 60);
        int periods = remover.computeElapsedPeriodsSinceLastClean(now.toEpochMilli());

        assertEquals(1, periods);
    }

    @Test
    public void testCleanInvokesCleanPeriodForEachElapsedPeriod() throws IOException {
        File tempRoot = createTempDir();
        String pattern = new File(tempRoot, "%d{yyyy-MM-dd}/log.txt").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(0); // offset = -1, so only the period just before the elapsed one is targeted

        // Simulate a previous heartbeat 2 days ago
        Instant twoDaysAgo = Instant.now().minusSeconds(2 * 24 * 60 * 60);
        remover.lastHeartBeat = twoDaysAgo.toEpochMilli();

        // Create a file that belongs to the period that should be cleaned (the day after twoDaysAgo)
        Instant targetPeriod = rc.getEndOfNextNthPeriod(Instant.now(), remover.getPeriodOffsetForDeletionTarget());
        File targetFile = new File(fnp.convert(targetPeriod));
        writeFile(targetFile, 10);
        assertTrue(targetFile.exists());

        // Run clean – it should delete the target file
        remover.clean(Instant.now());

        assertFalse("Target file should have been deleted by clean()", targetFile.exists());
    }

    @Test
    public void testArhiveRemoverRunnableRunsCleanAndCapWhenCapIsSet() throws IOException {
        File tempRoot = createTempDir();
        String pattern = new File(tempRoot, "%d{yyyy-MM-dd}/log.txt").getAbsolutePath();
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fnp, rc);
        remover.setMaxHistory(1);
        remover.setTotalSizeCap(5L); // tiny cap to force a deletion

        // Create a file that will be considered for size‑capping
        Instant now = Instant.now();
        File file = new File(fnp.convert(now));
        writeFile(file, 10);
        assertTrue(file.exists());

        // Run the runnable directly (no executor needed)
        TimeBasedArchiveRemover.ArhiveRemoverRunnable runnable = remover.new ArhiveRemoverRunnable(now);
        runnable.run();

        // After execution the file should be gone because the cap forced its deletion
        assertFalse(file.exists());
    }
}
