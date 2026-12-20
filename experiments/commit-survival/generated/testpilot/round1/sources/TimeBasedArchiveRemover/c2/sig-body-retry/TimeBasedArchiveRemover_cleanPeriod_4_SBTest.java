package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanPeriod_4_SBTest {

    /**
     * Tests that {@link TimeBasedArchiveRemover#cleanPeriod(java.time.Instant)}:
     * <ul>
     *   <li>invokes {@code checkAndDeleteFile} for every file returned by {@code getFilesInPeriod}</li>
     *   <li>invokes {@code removeFolderIfEmpty} with the correct parent directory when {@code parentClean}
     *       is {@code true} and at least one file is found</li>
     *   <li>does NOT invoke {@code removeFolderIfEmpty} when no files are found</li>
     * </ul>
     */
    @Test
    public void testCleanPeriod() {
        // ---------- scenario 1 : non‑empty file list, parentClean = true ----------
        TestableRemover remover = new TestableRemover(true);
        File fileA = new File("logA.txt");
        File fileB = new File("logB.txt");
        remover.setFiles(new File[]{fileA, fileB});

        File expectedParent = new File("parentDir");
        remover.setParentDir(expectedParent);

        remover.cleanPeriod(Instant.now());

        // verify that each file was passed to checkAndDeleteFile
        List<File> deleted = remover.getDeletedFiles();
        assertEquals("Both files must be processed", Arrays.asList(fileA, fileB), deleted);

        // verify that the parent directory removal was attempted
        assertTrue("Parent directory should be removed when files exist and parentClean is true",
                remover.isParentRemovedCalled());
        assertEquals("removeFolderIfEmpty must receive the correct parent directory",
                expectedParent, remover.getRemovedParent());

        // ---------- scenario 2 : empty file list, parentClean = true ----------
        remover = new TestableRemover(true);
        remover.setFiles(new File[0]);               // no files
        remover.setParentDir(expectedParent);        // parent dir is irrelevant here

        remover.cleanPeriod(Instant.now());

        // no files processed
        assertTrue("No files should be processed when the array is empty",
                remover.getDeletedFiles().isEmpty());

        // parent removal must NOT be attempted
        assertFalse("Parent directory must NOT be removed when there are no files",
                remover.isParentRemovedCalled());
    }

    /**
     * A concrete subclass that overrides the protected hooks of {@link TimeBasedArchiveRemover}
     * so that the test can observe their invocations without touching the file system.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {

        private File[] files = new File[0];
        private final List<File> deletedFiles = new ArrayList<>();
        private File parentDir = null;
        private boolean parentRemovedCalled = false;
        private File removedParent = null;

        /** Constructor that forwards the required arguments to the superclass. */
        TestableRemover(boolean parentClean) {
            super(new DummyFileNamePattern(), new DummyRollingCalendar(), parentClean);
        }

        /** Allows the test to control the return value of {@code getFilesInPeriod}. */
        void setFiles(File[] files) {
            this.files = files != null ? files : new File[0];
        }

        /** Allows the test to control the parent directory returned by {@code getParentDir}. */
        void setParentDir(File parentDir) {
            this.parentDir = parentDir;
        }

        /** Exposes the list of files that were handed to {@code checkAndDeleteFile}. */
        List<File> getDeletedFiles() {
            return Collections.unmodifiableList(deletedFiles);
        }

        /** Indicates whether {@code removeFolderIfEmpty} was invoked. */
        boolean isParentRemovedCalled() {
            return parentRemovedCalled;
        }

        /** Returns the argument with which {@code removeFolderIfEmpty} was called. */
        File getRemovedParent() {
            return removedParent;
        }

        // ---------------------------------------------------------------------
        // Overridden hook methods
        // ---------------------------------------------------------------------

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // The instant is irrelevant for this test – we simply return the preset array.
            return files;
        }

        @Override
        protected void checkAndDeleteFile(File file) {
            // Record the call instead of performing any I/O.
            deletedFiles.add(file);
        }

        @Override
        protected File getParentDir(File file) {
            // Return the preset parent directory (could be null – the test does not rely on it).
            return parentDir;
        }

        @Override
        protected void removeFolderIfEmpty(File dir) {
            // Record that the method was invoked and with which argument.
            parentRemovedCalled = true;
            removedParent = dir;
        }
    }

    /** Minimal stub for {@link FileNamePattern}. */
    private static class DummyFileNamePattern extends FileNamePattern {
        DummyFileNamePattern() {
            super("dummy", new ContextBase());
        }
    }

    /** Minimal stub for {@link RollingCalendar}. */
    private static class DummyRollingCalendar extends RollingCalendar {
        @Override
        public Date getNextTriggeringDate(Date now) {
            // Not used by the test – return null.
            return null;
        }
    }
}
