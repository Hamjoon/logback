package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link TimeBasedArchiveRemover#cleanPeriod(java.time.Instant)} method.
 * The test uses a concrete subclass that overrides the file‑system related
 * operations so that no real files are deleted and the behaviour can be
 * observed via side‑effects.
 */
public class TimeBasedArchiveRemover_cleanPeriod_4_SBTest {

    /**
     * A testable subclass that records calls to the protected helper methods.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {

        /** Files that will be returned by {@code getFilesInPeriod(...)} */
        File[] filesToReturn = new File[0];

        /** When {@code true} {@code getFilesInPeriod} returns an empty array. */
        boolean returnEmpty = false;

        /** Records which files were “deleted”. */
        final List<File> deletedFiles = new ArrayList<>();

        /** Records whether the parent directory removal was attempted. */
        boolean parentRemoved = false;

        /** Constructor that satisfies the superclass contract (null arguments are acceptable). */
        TestableRemover() {
            super(null, null);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) throws IOException {
            return returnEmpty ? new File[0] : filesToReturn;
        }

        @Override
        protected void checkAndDeleteFile(File f) throws IOException {
            deletedFiles.add(f);
        }

        @Override
        protected File getParentDir(File f) {
            return f.getParentFile();
        }

        @Override
        protected void removeFolderIfEmpty(File dir) throws IOException {
            parentRemoved = true;
        }
    }

    @Test
    public void testCleanPeriod() throws Exception {
        // ------------------------------------------------------------
        // Setup a temporary directory with two temporary files
        // ------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar_test");
        File file1 = Files.createTempFile(tempDir, "log1", ".txt").toFile();
        File file2 = Files.createTempFile(tempDir, "log2", ".txt").toFile();

        // ------------------------------------------------------------
        // Create the testable remover and configure it
        // ------------------------------------------------------------
        TestableRemover remover = new TestableRemover();
        remover.filesToReturn = new File[]{file1, file2};

        // Force parentClean = true via reflection (the field is package‑private)
        Field parentCleanField = TimeBasedArchiveRemover.class.getDeclaredField("parentClean");
        parentCleanField.setAccessible(true);
        parentCleanField.setBoolean(remover, true);

        // ------------------------------------------------------------
        // Invoke cleanPeriod – expect both files to be "deleted"
        // and the parent directory removal to be attempted
        // ------------------------------------------------------------
        remover.cleanPeriod(Instant.now());

        assertEquals("Both files should have been processed by checkAndDeleteFile",
                2, remover.deletedFiles.size());
        assertTrue("Deleted files should contain file1", remover.deletedFiles.contains(file1));
        assertTrue("Deleted files should contain file2", remover.deletedFiles.contains(file2));
        assertTrue("Parent directory should have been removed because files existed",
                remover.parentRemoved);

        // ------------------------------------------------------------
        // Reset state and test the case where no files match the period
        // ------------------------------------------------------------
        remover.deletedFiles.clear();
        remover.parentRemoved = false;
        remover.returnEmpty = true; // make getFilesInPeriod return an empty array

        remover.cleanPeriod(Instant.now());

        assertEquals("No files should have been processed when the period is empty",
                0, remover.deletedFiles.size());
        assertFalse("Parent directory removal must NOT be attempted when no files were found",
                remover.parentRemoved);

        // Cleanup temporary files/directories
        file1.delete();
        file2.delete();
        tempDir.toFile().delete();
    }
}
